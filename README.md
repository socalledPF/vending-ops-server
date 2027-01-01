# 智能售货柜运营 · 后端

基于 [RuoYi-Vue 3.9.1](https://gitee.com/y_project/RuoYi-Vue)（提交 `58bc7043`，MIT）的示例后端，用来在真实的 RuoYi 接口上验证 [hotshoe](https://github.com/socalledPF/frontend-bizkit) 组件库。业务、名称与数据均为虚构。

## 相对上游的改动

| 位置 | 内容 |
| --- | --- |
| `ruoyi-vending/` | 售货柜、陈列照片、识别参数、巡检员四组接口，以及启动时替换默认密码的 `InitialPasswordGuard` |
| `sql/vending.sql` | 业务表、字典、菜单、普通角色的权限与演示数据 |
| `application-prod.yml` | 部署配置：密码只从环境变量读取，关闭 Druid 控制台与 Swagger 页面，接口文档分为三组 |
| `SwaggerConfig`、`ApiDocCustomizer` | 接口文档的标题与登录方式，以及查询条件、返回内容、所需权限 |
| `DruidStatController` | 数据监控页面的接口，受 `monitor:druid:list` 权限控制，代替关闭的 Druid 控制台 |
| `ruoyi-admin` 的其他控制器 | 只补充或更正了 Java 注释，供接口文档读取 |
| `pom.xml`、`ruoyi-admin/pom.xml` | 加入 `ruoyi-vending` 模块 |
| 移除 | `ruoyi-ui`、`doc`、`bin` 与启动脚本 |

业务接口由 RuoYi 代码生成器的模板生成，之后手写了校验、编号唯一、导入与照片审核，并删去用不到的接口：照片只能由设备产生，识别参数固定为每种柜机一套。

## 部署

需要 Docker 与 Compose 插件，建议 2 GB 以上内存。

```sh
scripts/init-env.sh              # 生成 .env，所有密码都是随机值
docker compose up -d --build --wait
python3 scripts/smoke.py         # 登录、权限、增删改查、导出等检查
```

此时应用只监听本机的 8080 端口，MySQL 与 Redis 不对外。需要从外部访问时，在 `.env` 里填写 `SITE_ADDRESS`、`SITE_TLS` 与 `ALLOWED_IPS`（含义见 `deploy/Caddyfile`），再执行：

```sh
docker compose --profile https up -d
```

接口地址为 `https://<SITE_ADDRESS>/api/`，不在 `ALLOWED_IPS` 里的来源会被直接断开。

`admin` 与 `ry` 的密码在 `.env` 里。数据库仍是公开的默认密码、又没有配置新密码时，应用拒绝启动。

### 重置数据

初始化脚本只在数据卷为空时执行。下面的命令会**删除全部数据**后重建：

```sh
docker compose down -v && docker compose up -d --build --wait
```

## 接口文档

**[接口使用说明](docs/api.md)**：怎样连接与登录、返回格式、业务规则、可以验证的场景，以及多个项目共用时的约定。

OpenAPI 文档供代码生成与调试工具读取：`/v3/api-docs/common`（登录与文件）、`/v3/api-docs/vending`（业务）、`/v3/api-docs/system`（系统管理）。

修改接口时：

- 标题与说明写在控制器和实体类的 Java 注释里（therapi-runtime-javadoc 读取），`<p>` 之前是标题，之后是补充说明。不用另写 `@Operation` 或 `@Schema`。
- 查询条件与返回的字段写在 `ApiDocCustomizer` 的表里。`scripts/check_docs.py` 会用真实请求核对，漏写或写错时 CI 失败。

## 开发

需要 JDK 17 与 Maven 3.6.3 以上：`mvn package`。CI 会构建镜像、启动整套服务并运行 `scripts/smoke.py`。
