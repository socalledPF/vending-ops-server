# 接口使用说明

给接入这套接口的前端项目看：怎样连接、登录，返回什么，有哪些业务规则。任何前端都可以用，不依赖某个组件库。

每个接口的参数、字段与所需权限以 OpenAPI 文档为准，这里只写文档里放不下的内容。

- [连接](#连接)
- [OpenAPI 文档](#openapi-文档)
- [登录](#登录)
- [通用约定](#通用约定)
- [业务接口](#业务接口)
- [系统管理接口](#系统管理接口)
- [文件与表格](#文件与表格)
- [可以验证的场景](#可以验证的场景)
- [共用一套数据时](#共用一套数据时)

## 连接

| 后端 | 接口地址 | 何时使用 |
| --- | --- | --- |
| 本机或 CI | `http://localhost:8080` | 按 [README](../README.md#部署) 用 Docker Compose 启动，数据独立，可以随意改动 |
| 云端 | `https://<SITE_ADDRESS>/api` | 多个项目共用，只对 `ALLOWED_IPS` 里的来源开放 |

云端地址和密码只写进不提交的 `.env.local`，不要写进代码、文档或 CI 配置。

开发时建议用 Vite 代理：

```ts
// vite.config.ts
import { Agent as HttpAgent } from 'node:http'
import { Agent as HttpsAgent } from 'node:https'
import { defineConfig, loadEnv } from 'vite'

export default defineConfig(({ mode }) => {
  const { API_TARGET = 'http://localhost:8080' } = loadEnv(mode, process.cwd(), 'API_')
  const Agent = API_TARGET.startsWith('https:') ? HttpsAgent : HttpAgent
  return {
    server: {
      proxy: {
        '/dev-api': {
          target: API_TARGET,
          changeOrigin: true,
          // 复用连接：离服务器远时，每次重新连接要多花几秒
          agent: new Agent({ keepAlive: true, timeout: 60_000 }),
          rewrite: (path) => path.replace(/^\/dev-api/, '')
        }
      }
    }
  }
})
```

后端允许跨域，也可以不经代理直接请求。

云端用域名访问，证书受信任，不需要额外设置。自己部署并用 IP 访问时是自签名证书：代理要加 `secure: false`，直接请求则要先在浏览器里打开一次接口地址并信任。

CI 里启动一套独立的后端：

```yaml
- uses: actions/checkout@v4
  with:
    repository: socalledPF/vending-ops-server
    path: server
- run: scripts/init-env.sh && docker compose up -d --build --wait --wait-timeout 300
  working-directory: server
```

## OpenAPI 文档

格式为 OpenAPI 3.1，获取时不需要登录：

| 地址 | 内容 |
| --- | --- |
| `/v3/api-docs/common` | 登录、验证码、当前用户、菜单、上传与下载 |
| `/v3/api-docs/vending` | 售货柜、陈列照片、识别参数、巡检员 |
| `/v3/api-docs/system` | 用户、角色、菜单、部门、岗位、字典、参数、公告 |

- 生成类型：`npx openapi-typescript http://localhost:8080/v3/api-docs/vending -o vending.d.ts`。
- 浏览与调试：把地址或保存下来的 JSON 导入 Apifox、Postman 等工具。
- 权限标识在每个接口的 `x-permission` 字段里，可以用来核对前端的按钮权限。
- CI 会用真实请求核对文档：返回的字段与类型、每个查询条件是否生效、哪些接口需要登录。

有两处与标准写法不同：

- 日期字段标的是 `date-time`，实际格式见各字段的 `example`：`yyyy-MM-dd` 或 `yyyy-MM-dd HH:mm:ss`。
- `id` 类字段标的是 `int64`，返回的是普通数字，不会超出 JavaScript 的安全整数范围。

## 登录

验证码始终开启：

1. `GET /captchaImage` 返回 `uuid` 与 `img`。图片是一道算术题，显示时补上前缀：`data:image/jpeg;base64,` + `img`。
2. `POST /login` 提交 JSON `{ username, password, code, uuid }`，返回 `token`。验证码 2 分钟内有效，只能用一次，登录失败后要重新获取。
3. 之后每个请求带上请求头 `Authorization: Bearer <token>`。
4. `GET /getInfo` 取用户、角色与权限，`GET /getRouters` 取菜单。

令牌 30 分钟有效，使用中自动延长；`POST /logout` 让它立即失效。同一账号可以同时在多处登录。连续输错 5 次密码会锁定 10 分钟。

| 账号 | 权限 |
| --- | --- |
| `admin` | 全部，`permissions` 为 `["*:*:*"]` |
| `ry` | 只能查看与导出售货柜、查看陈列照片；其他菜单都没有，接口返回 403。`/system/dict/data/type/{dictType}` 等登录后就能用的接口不受影响 |

密码在后端的 `.env` 里：`VENDING_ADMIN_PASSWORD` 与 `VENDING_USER_PASSWORD`。

自动化测试可以从 Redis 读取验证码的答案，在运行后端的机器上执行：

```sh
docker compose exec -T redis redis-cli get captcha_codes:<uuid>   # 结果带一对双引号
```

## 通用约定

### 返回内容

HTTP 状态码总是 200，结果看 `code`：

| `code` | 含义 | 前端处理 |
| --- | --- | --- |
| 200 | 成功 | |
| 401 | 没有登录，或登录已过期 | 回到登录页 |
| 403 | 没有权限 | 显示 `msg` |
| 500 | 校验失败、业务错误、地址或参数错误 | 显示 `msg`；校验失败时是其中一条提示 |
| 601 | 警告，操作没有执行 | 显示 `msg` |

数据的位置有三种：

```jsonc
{ "code": 200, "msg": "查询成功", "total": 48, "rows": [] }     // 列表
{ "code": 200, "msg": "操作成功", "data": {} }                 // 单条记录；记录不存在时没有 data，code 仍是 200
{ "code": 200, "msg": "操作成功", "token": "…" }               // 少数接口的字段与 code 同级，如登录、上传、用户详情
```

服务器中断、网关出错或地址里有非法字符时，HTTP 状态码不是 200，也没有上面的结构。

### 列表

| 参数 | 说明 |
| --- | --- |
| `pageNum`、`pageSize` | 默认 1 与 10。页码超过最后一页时返回最后一页，而不是空数组 |
| `orderByColumn`、`isAsc` | 字段名（如 `slotCount`）与 `asc` 或 `desc`；也接受 Element Plus 的 `ascending`、`descending` |
| `params[beginX]`、`params[endX]` | 范围，包含两端。如 `params[beginValidUntil]=2026-01-01&params[endValidUntil]=2026-12-31` |

- 业务接口的范围要两端都传才生效，只传一端会被忽略；系统管理接口按创建时间筛选时用 `params[beginTime]`、`params[endTime]`，可以只传一端。
- 字段含时间时，结束值也要写到秒：`2026-12-31` 等于 `2026-12-31 00:00:00`，会漏掉当天。
- 方括号必须编码成 `%5B` 与 `%5D`，否则服务器直接返回 HTTP 400。`URLSearchParams` 会自动编码，用其他方式拼接时要检查实际发出的地址。
- 部门与菜单列表不分页，数据在 `data` 里，用 `parentId` 关联上级。

### 保存

- 新增用 `POST`，修改用 `PUT`，都提交 JSON；修改时带上主键。只返回是否成功，不返回新记录。
- 修改时，值为 `null` 或没有传的字段保持原样。可以为空的文本传空字符串清空，日期与数字不能清空。
- `createBy`、`createTime`、`updateBy`、`updateTime` 由后端填写，不用提交。
- 删除用 `DELETE /…/1,2,3`，多个主键用逗号分隔。

### 字典

`GET /system/dict/data/type/{dictType}` 返回选项：`dictLabel` 显示、`dictValue` 保存、`listClass` 是标签颜色（`primary`、`success`、`info`、`warning`、`danger`）。值都是字符串。

| `dictType` | 选项 |
| --- | --- |
| `vd_cabinet_type` | `1` 常温柜、`2` 冷藏柜、`3` 冷冻柜 |
| `vd_review_status` | `0` 待审核、`1` 已通过、`2` 已驳回 |
| `sys_normal_disable` | `0` 正常、`1` 停用 |
| `sys_user_sex` | `0` 男、`1` 女、`2` 未知 |

片区没有字典，演示数据里有东区、南区、西区、北区。

## 业务接口

### 售货柜 `/vending/cabinet`

标准的增删改查，加上导入与导出。演示数据 48 台，编号 `VC0001` 到 `VC0048`。

- `cabinetCode`、`cabinetName`、`cabinetType`、`areaName`、`slotCount` 必填，编号不能重复。
- `slotCount` 为 1 到 200；`contactPhone` 可以为空，否则须是 11 位手机号码。
- 合同日期不检查先后，由前端校验。

### 陈列照片 `/vending/photo`

只有查询、审核与导出。演示数据 120 张，其中 80 张待审核；图片是 `/profile/demo/` 下的 SVG。

- 审核：`PUT /vending/photo/review`，提交 `{ photoIds, reviewStatus, rejectReason }`。`reviewStatus` 为 `1` 通过或 `2` 驳回，驳回必须写原因，不超过 200 字。
- 可以一次审核多张，但只要有一张已被审核，就全部不保存，提示刷新后重试。适合验证多人同时操作的处理。
- 审核不能撤回。待审核的照片用完后，只能[重置数据](../README.md#重置数据)。

### 识别参数 `/vending/recognition`

每种柜机类型一条，共 3 条，只有查询与修改。

- 有 15 个数值字段，适合验证分组的大表单。
- 后端不校验数值，也不检查“亮度上限大于下限”这类关系，需要由前端完成。

### 巡检员 `/vending/inspector`

标准的增删改查，加上照片、导入与导出。演示数据 24 人，工号 `XJ001` 到 `XJ024`。

- `inspectorCode`、`inspectorName`、`phone`、`areaName` 必填，工号不能重复。
- `photoImage` 保存上传接口返回的 `fileName`，传空字符串删除照片。

## 系统管理接口

来自 RuoYi，行为与上游一致。下面几处容易出错：

- **修改用户** `PUT /system/user`：`postIds` 与 `roleIds` 会整体替换，不传等于清空，应先取详情再提交。不要提交 `password`，它会不经加密直接保存，改密码用 `PUT /system/user/resetPwd`。
- **修改角色** `PUT /system/role`：`menuIds` 必须传，同样整体替换；`menuCheckStrictly` 与 `deptCheckStrictly` 不传等于 `false`，要把详情里的值一起提交。
- **角色的菜单** `GET /system/menu/roleMenuTreeselect/{roleId}`：父子联动时 `checkedKeys` 不含上级菜单；提交时要把半选的上级也放进 `menuIds`。
- **用户详情** `GET /system/user/{userId}`：岗位与角色在 `postIds`、`roleIds` 里，与 `data` 同级。新增时请求 `GET /system/user/`，取可选的岗位与角色。
- **按键名取参数** `GET /system/config/configKey/{configKey}`：参数值在 `msg` 里。
- 除公告外，`/system` 下的接口会去掉提交内容里的 HTML 标签；`/vending` 下的原样保存，显示时由前端转义。

## 文件与表格

### 上传

`POST /common/upload`，`multipart/form-data`，字段名 `file`。单个文件不超过 10 MB，支持常见的图片、Office 文档、`txt`、`html`、压缩包、`mp4`、`avi`、`rmvb` 与 `pdf`。

- 业务字段保存返回的 `fileName`（以 `/profile/` 开头），显示时在前面拼上接口地址，如 `/dev-api` + `fileName`。访问文件不需要登录。
- 返回的 `url` 是后端按收到的请求拼出来的，经过代理时通常打不开，不要使用。
- 没有删除文件的接口，上传后没有保存的文件也会留下。

### 导出与模板

`POST /…/export` 与 `POST /…/importTemplate` 返回 xlsx。

- 导出的条件与列表相同，用 `application/x-www-form-urlencoded` 提交，不是 JSON；不受分页影响。
- 响应里没有文件名，由前端命名。
- 出错时返回的是 JSON，HTTP 状态码仍是 200。下载前要检查 `Content-Type`，否则会把错误信息存成一个打不开的表格。

### 导入

`POST /…/importData`，`multipart/form-data`，字段 `file` 与 `updateSupport`（`true` 时更新已有的记录）。

- 合格的行会保存，不会因为别的行出错而撤销；只要有一行失败，`code` 就是 500。所以失败后也要刷新列表。
- `msg` 是含 `<br/>` 的明细，列出每一行的结果。其中有表格里的内容，不要直接当作 HTML 显示。

## 可以验证的场景

| 组件或能力 | 接口 | 看什么 |
| --- | --- | --- |
| 查询表格 | `/vending/cabinet/list` | 包含匹配、字典、日期范围、排序、翻页，删除最后一页的全部记录 |
| 增删改查表单 | `/vending/cabinet` | 必填与格式校验、编号重复时后端的提示、清空字段 |
| 分组的大表单 | `/vending/recognition` | 15 个数值字段、字段之间的校验、未保存时离开 |
| 图片列表与批量操作 | `/vending/photo` | 数值范围、批量审核、驳回原因、多人同时审核的冲突 |
| 上传 | `/common/upload`、`/vending/inspector` | 进度、大小与类型限制、替换与删除、回显 |
| 导入与导出 | `/vending/cabinet`、`/vending/inspector` | 部分成功、更新已有记录、明细里的换行 |
| 字典标签与下拉 | `/system/dict/data/type/{dictType}` | 颜色、缓存、停用的选项 |
| 树与多选 | `/system/role`、`/system/user` | 父子联动、半选、整体替换 |
| 权限 | `/getInfo`，用 `ry` 登录 | 按钮隐藏、接口返回 403、菜单不同 |
| 登录状态 | `/login`、`/logout` | 验证码错误、令牌过期后回到原页面 |
| 远距离的网络 | 云端后端 | 加载状态、重复点击、慢请求晚于新请求返回 |

## 共用一套数据时

云端后端由多个项目共用。会改动数据的自动化测试应在 CI 里启动独立的后端；手动测试时：

- 新增的记录用项目自己的前缀，例如 `HS-`、`VK-`，测试完删除；不要修改或删除演示数据。
- 照片审核不能撤回，每次只审核一两张。
- 不要修改 `admin` 与 `ry` 的密码、角色和菜单，也不要改动已有的字典与参数。
- 不要上传真实的照片或个人信息：知道地址的人不用登录就能打开，而且无法通过接口删除。
