#!/usr/bin/env python3
"""对运行中的服务做冒烟检查：python3 scripts/smoke.py [地址，默认 http://127.0.0.1:8080]

验证码不关闭，答案从 Redis 读取，所以只能在运行 docker compose 的机器上执行。
会新增并删除一台编号为 SMOKE-… 的售货柜，不改动其他数据，也不输出密码。
接口文档的核对见 check_docs.py。
"""
import json
import os
import subprocess
import sys
import time
import urllib.error
import urllib.parse
import urllib.request

from check_docs import GROUPS, check_docs

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
BASE = (sys.argv[1] if len(sys.argv) > 1 else "http://127.0.0.1:8080").rstrip("/")
ENV = dict(
    line.strip().split("=", 1)
    for line in open(os.path.join(ROOT, ".env"), encoding="utf-8")
    if "=" in line and not line.startswith("#")
)
failures = []


def request(method, path, token=None, body=None):
    headers = {"Content-Type": "application/json"}
    if token:
        headers["Authorization"] = "Bearer " + token
    data = None if body is None else json.dumps(body).encode()
    try:
        with urllib.request.urlopen(urllib.request.Request(BASE + path, data, headers, method=method), timeout=20) as r:
            return r.status, r.read()
    except urllib.error.HTTPError as e:
        return e.code, e.read()


def call(method, path, token=None, body=None):
    raw = request(method, path, token, body)[1]
    try:
        return json.loads(raw)
    except ValueError:
        return {"code": None, "msg": raw[:120].decode(errors="replace")}


def check(name, ok, detail=""):
    print(("ok    " if ok else "FAIL  ") + name + ("" if ok else f"  {detail}"))
    if not ok:
        failures.append(name)


def login(user, password):
    captcha = call("GET", "/captchaImage")
    if not captcha.get("captchaEnabled"):
        return {"msg": "验证码没有开启"}
    answer = subprocess.run(
        ["docker", "compose", "exec", "-T", "redis", "redis-cli", "get", "captcha_codes:" + captcha["uuid"]],
        cwd=ROOT, stdin=subprocess.DEVNULL, capture_output=True, text=True, check=True,
    ).stdout.strip().strip('"')
    return call("POST", "/login", body={"username": user, "password": password, "code": answer, "uuid": captcha["uuid"]})


def listed(path, token, **query):
    return call("GET", f"{path}/list?" + urllib.parse.urlencode({"pageNum": 1, "pageSize": 5, **query}), token)


check("公开的默认密码不能登录", "token" not in login("admin", "admin123"))
admin = login("admin", ENV["VENDING_ADMIN_PASSWORD"])
check("admin 登录", "token" in admin, admin.get("msg"))
admin = admin.get("token")
routers = json.dumps(call("GET", "/getRouters", admin), ensure_ascii=False)
check("菜单下发，中文正常", all(name in routers for name in ("运营管理", "陈列照片审核", "用户管理")), routers[:200])

for path, total in (("cabinet", 48), ("photo", 120), ("recognition", 3), ("inspector", 24)):
    page = listed(f"/vending/{path}", admin)
    check(f"{path} 列表", page.get("code") == 200 and page.get("total", 0) >= total, str(page)[:200])
page = listed("/vending/photo", admin, **{"params[beginFillRate]": 40, "params[endFillRate]": 60})
rates = [row["fillRate"] for row in page.get("rows", [])]
check("按数值范围筛选", rates and all(40 <= rate <= 60 for rate in rates), rates)
page = listed("/vending/cabinet", admin, orderByColumn="slotCount", isAsc="descending")
slots = [row["slotCount"] for row in page.get("rows", [])]
check("按列排序", slots and slots == sorted(slots, reverse=True), slots)

code = f"SMOKE-{int(time.time())}"
cabinet = {"cabinetCode": code, "cabinetName": "冒烟检查", "cabinetType": "1", "areaName": "东区", "slotCount": 40, "status": "0"}
check("新增售货柜", call("POST", "/vending/cabinet", admin, cabinet).get("code") == 200)
again = call("POST", "/vending/cabinet", admin, cabinet)
check("编号重复时给出提示", "柜机编号已存在" in str(again.get("msg")), again)
bad = call("POST", "/vending/cabinet", admin, {**cabinet, "cabinetCode": code + "-2", "contactPhone": "123"})
check("校验手机号码", "手机号码格式不正确" in str(bad.get("msg")), bad)
rows = listed("/vending/cabinet", admin, cabinetCode=code).get("rows", [])
check("删除售货柜", len(rows) == 1 and call("DELETE", f"/vending/cabinet/{rows[0]['cabinetId']}", admin).get("code") == 200, rows)
gone = call("PUT", "/vending/photo/review", admin, {"photoIds": [1], "reviewStatus": "1"})
check("不能审核不存在的照片", "请刷新后重试" in str(gone.get("msg")), gone)
bare = call("PUT", "/vending/photo/review", admin, {"photoIds": [1], "reviewStatus": "2"})
check("驳回必须填写原因", "请填写驳回原因" in str(bare.get("msg")), bare)
check("导出 Excel", request("POST", "/vending/cabinet/export", admin)[1][:2] == b"PK")
check("下载导入模板", request("POST", "/vending/inspector/importTemplate", admin)[1][:2] == b"PK")
for name, field in (("datasource", "MaxActive"), ("sql", "ExecuteCount"), ("uri", "RequestCount")):
    rows = call("GET", f"/monitor/druid/{name}", admin).get("data") or [{}]
    check(f"数据监控 {name}", (rows[0].get(field) or 0) > 0, str(rows)[:200])
check("演示照片可访问", b"<svg" in request("GET", "/profile/demo/shelf-1.svg")[1][:10])

member = login("ry", ENV["VENDING_USER_PASSWORD"])
check("ry 登录", "token" in member, member.get("msg"))
member = member.get("token")
menus = {group["meta"]["title"]: sorted(page["meta"]["title"] for page in group.get("children", []))
         for group in call("GET", "/getRouters", member).get("data") or []}
check("ry 只有售货柜与照片两个菜单", menus == {"运营管理": sorted(["售货柜管理", "陈列照片审核"])}, menus)
granted = sorted(call("GET", "/getInfo", member).get("permissions") or [])
check("ry 只有查看与导出的权限", granted == [
    "vending:cabinet:export", "vending:cabinet:list", "vending:cabinet:query", "vending:photo:list", "vending:photo:query",
], granted)
for path in ("cabinet", "photo"):
    check(f"ry 可以查看 {path}", listed(f"/vending/{path}", member).get("code") == 200)
check("ry 可以读取字典", call("GET", "/system/dict/data/type/vd_cabinet_type", member).get("code") == 200)
check("ry 不能新增售货柜", call("POST", "/vending/cabinet", member, cabinet).get("code") == 403)
for path in ("/vending/inspector/list", "/system/user/list", "/system/role/list", "/monitor/operlog/list",
             "/monitor/druid/datasource", "/monitor/druid/sql", "/monitor/druid/uri"):
    denied = call("GET", path, member).get("code")
    check(f"ry 不能访问 {path}", denied == 403, denied)

check("未登录不能读取列表", listed("/vending/cabinet", None).get("code") == 401)
docs = {group: call("GET", f"/v3/api-docs/{group}") for group in GROUPS}
missing = [group for group in GROUPS if not docs[group].get("paths")]
check("接口文档", not missing, missing)
problems = ["没有取到文档"] if missing else check_docs(docs, call, admin)
check("接口文档与实际返回一致", not problems, "".join("\n      " + problem for problem in problems))
fields = docs["vending"].get("components", {}).get("schemas", {}).get("Cabinet", {}).get("properties", {})
labels = [fields.get(name, {}).get("description") for name in ("cabinetName", "createTime")]
check("接口文档带有 Java 注释", labels == ["柜机名称", "创建时间"], labels)
for path in ("/druid/login.html", "/druid/index.html", "/swagger-ui/index.html"):
    status, raw = request("GET", path)
    check(f"{path} 已关闭", status == 404 or b'"code":4' in raw or b'"code":5' in raw, f"{status} {raw[:80]}")

print(f"\n{len(failures)} 项失败" if failures else "\n全部通过")
sys.exit(bool(failures))
