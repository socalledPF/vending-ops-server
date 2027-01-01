"""用真实请求核对接口文档，由 smoke.py 调用。只发查询请求，不改动数据。

- 每个接口都有标题，每个参数都有说明；
- 返回的字段、类型与文档一致；
- 文档列出的每个查询条件都会影响结果；
- 文档标为不需要登录的接口可以匿名访问，其余的返回 401。
"""
import re
import urllib.parse

GROUPS = ("common", "vending", "system")
PAGING = {"pageNum", "pageSize", "orderByColumn", "isAsc"}
TYPES = {"string": str, "integer": int, "number": (int, float), "boolean": bool, "array": list, "object": dict}
# 路径参数与必填参数的取值，来自初始化脚本里的数据；没有列出的取对应列表的第一条
SAMPLES = {
    "userId": 2, "roleId": 2, "postId": 1, "deptId": 100, "menuId": 2000, "dictId": 100, "dictCode": 100,
    "dictType": "vd_review_status", "configKey": "sys.index.skinName",
}


def undocumented(docs):
    """没有标题的接口、没有说明的参数。"""
    for path, operations in docs["paths"].items():
        for method, operation in operations.items():
            where = f"{method.upper()} {path}"
            if not operation.get("summary"):
                yield where
            for parameter in operation.get("parameters", []):
                if not parameter.get("description"):
                    yield f"{where} {parameter['name']}"
            for content in operation.get("requestBody", {}).get("content", {}).values():
                for name, schema in content["schema"].get("properties", {}).items():
                    if not schema.get("description"):
                        yield f"{where} {name}"


def differences(value, schema, schemas, where):
    """返回内容与文档不一致的地方。"""
    if "$ref" in schema:
        schema = schemas[schema["$ref"].rsplit("/", 1)[-1]]
    if value is None:
        return
    expected = TYPES.get(schema.get("type"))
    if expected and (not isinstance(value, expected) or isinstance(value, bool) != (expected is bool)):
        yield f"{where} 应为 {schema['type']}，实际是 {type(value).__name__}"
    elif isinstance(value, list):
        for item in value:
            yield from differences(item, schema["items"], schemas, where + "[]")
    elif isinstance(value, dict) and "properties" in schema:
        for name in sorted(set(schema.get("required", [])) - set(value)):
            yield f"{where} 缺少 {name}"
        for name, item in value.items():
            if name in schema["properties"]:
                yield from differences(item, schema["properties"][name], schemas, f"{where} .{name}")
            else:
                yield f"{where} 多出 {name}"


def check_docs(docs, call, token):
    """docs 是 {分组: 接口文档}，返回全部问题。"""
    problems = [problem for group in docs.values() for problem in undocumented(group)]
    for group in docs.values():
        schemas = group["components"]["schemas"]
        for path, operations in group["paths"].items():
            operation = operations.get("get", {})
            content = operation.get("responses", {}).get("200", {}).get("content", {}).get("application/json")
            if not content:
                continue

            def get(extra=None, token=token):
                query = {p["name"]: SAMPLES[p["name"]] for p in operation.get("parameters", []) if p["in"] == "query" and p["required"]}
                return call("GET", url + "?" + urllib.parse.urlencode({**query, **(extra or {})}), token)

            url = path
            for name in re.findall(r"{(\w+)}", path):
                if name not in SAMPLES:
                    rows = call("GET", path.replace("{%s}" % name, "list") + "?pageSize=1", token).get("rows") or [{}]
                    SAMPLES[name] = rows[0].get(name, 0)
                url = path.replace("{%s}" % name, str(SAMPLES[name]))
            body = get()
            where = f"GET {path}"
            if body.get("code") != 200:
                problems.append(f"{where} 返回 {body.get('code')} {body.get('msg')}")
                continue
            problems += differences(body, content["schema"], schemas, where)

            anonymous = get(token=None).get("code")
            if anonymous != (200 if operation.get("security") == [] else 401):
                problems.append(f"{where} 未登录时返回 {anonymous}")

            for parameter in operation.get("parameters", []):
                name = parameter["name"]
                if parameter["in"] != "query" or parameter["required"] or name in PAGING or name.startswith("params[end"):
                    continue
                # 给一个不可能匹配的值，结果应为空
                schema = parameter["schema"]
                never = "1990-01-01" if "example" in schema else 99999999 if schema["type"] in ("integer", "number") else "no-such-value"
                found = get({name: never, name.replace("[begin", "[end"): never})
                count = found.get("total", len(found.get("data") or []))
                if found.get("code") != 200 or count:
                    problems.append(f"{where} 的条件 {name} 没有生效：{found.get('code')}，{count} 条")
    return list(dict.fromkeys(problems))
