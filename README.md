# BestMSC

个人业务后台 **CobWeb**：Spring Boot 多模块单体应用，覆盖系统管理、小说与网页采集、视频信息管理。

当前版本：`0.0.0.1-alpha`

## 技术栈

| 类别     | 选型                                               |
|----------|----------------------------------------------------|
| 运行时   | JDK `21`、Spring Boot `4.1.2`                      |
| 持久层   | MyBatis-Plus `3.5.18.1`、Druid `1.2.28`、MySQL     |
| 缓存     | Redis（Spring Data Redis）                         |
| JSON     | Fastjson2 `2.0.66`                                 |
| 接口文档 | Knife4j OpenAPI3 `5.8.2`                           |
| 其它     | WebSocket、EasyExcel、Hutool、HttpClient 5、BCrypt |

鉴权为自研 Redis Token（`Authorization` / `Bearer`），非 JWT / Sa-Token。

## 模块结构

```text
best-msc
├── best-msc-common
│   ├── best-msc-core    # 统一响应 R、异常、JsonConfig、MyBatis/Redis 等公共能力
│   └── best-msc-log     # @WebLog 请求日志切面
└── best-msc-cobweb      # 主业务与启动入口（端口 8135）
```

## 功能概览

| 领域     | 说明                                             | 主要路径                                           |
|----------|--------------------------------------------------|----------------------------------------------------|
| 认证     | 登录 / 登出 / 刷新、单点踢旧 Token、失败锁定     | `POST /login`、`POST /logout`、`GET /auth/refresh` |
| 系统管理 | 用户、部门、角色、菜单、字典                     | `/sys/*`、`/dict/*`                                |
| 小说     | 小说与章节管理                                   | `/novel/*`                                         |
| 网页采集 | 分析目录、启停任务、查状态与正文（南向采集服务） | `/crawl/webpage/*`                                 |
| 视频信息 | Taste 片单、演员、预览                           | `/video/taste`、`/video/performer`                 |
| 工作台   | 仪表盘分析                                       | `/analysis`、`/workplace`                          |
| 实时     | WebSocket                                        | `/ws/cobweb/{account}`                             |

可选南向依赖（`application.yml`）：

- `best_msc_collect.url`：采集服务（默认 `http://192.168.0.191:8000`）

## 工程亮点（JDK 21 / Boot 4）

- **虚拟线程**：`spring.threads.virtual.enabled=true`；采集并行与南向 HttpClient 使用 VT executor
- **RestClient**：采集、WhatsLink 等南向 HTTP 统一走 RestClient
- **Fastjson2**：`ServerHttpMessageConvertersCustomizer` + 全局 `JsonConfig`（含枚举 `WriteEnumsUsingName` 等）
- **Java 现代语法**：record DTO、switch 表达式等
- **菜单**：i18n 批量查询，避免路由树 N+1

## 快速开始

### 环境要求

- JDK 21+
- Maven 3.9+（Windows 可用仓库根目录 `mvn21.ps1` 临时切 JDK 21）
- MySQL 8.x
- Redis

### 本地配置（推荐）

密钥不要写进已提交的 `application.yml`。复制模板后填写：

```bash
cp best-msc-cobweb/src/main/resources/application-local.yml.example \
   best-msc-cobweb/src/main/resources/application-local.yml
```

`application-local.yml` 已加入 `.gitignore`，由 `spring.config.import: optional:classpath:application-local.yml` 可选加载。

也可用环境变量覆盖：

| 变量                                           | 含义                       |
|------------------------------------------------|----------------------------|
| `DB_URL` / `DB_USERNAME` / `DB_PASSWORD`       | 数据源                     |
| `REDIS_HOST` / `REDIS_PORT` / `REDIS_PASSWORD` | Redis                      |
| `CORS_ORIGINS`                                 | 跨域允许源（多个逗号分隔） |

默认数据源指向 `localhost:3308/cobweb_dev`，Redis `127.0.0.1:6379`。

### 启动

```bash
# 根目录编译
mvn clean install -DskipTests

# 启动 cobweb
mvn -pl best-msc-cobweb spring-boot:run
```

或直接运行：`com.jing.msc.cobweb.CobwebApp8135`

服务端口：`8135`

### 接口文档

- Knife4j：http://localhost:8135/doc.html
- Swagger UI：http://localhost:8135/swagger-ui.html
- OpenAPI：http://localhost:8135/v3/api-docs

### 认证说明

| 项           | 说明                                             |
|--------------|--------------------------------------------------|
| 登录         | `POST /login`，body：`{ "account", "password" }` |
| Token Header | `Authorization`（支持 `Bearer <token>`）         |
| 有效期       | 默认 7200 秒，滑动续期；同账号新登录踢旧 Token   |
| 密码         | BCrypt；失败次数过多会临时锁定                   |

本地库中的账号口令以实际数据为准（非仓库种子）。

## Git 提交规范

Conventional Commits， **描述使用中文**，例如：

```text
feat(cobweb): 完善系统字典管理功能
fix(auth): 修复 Token 过期后未正确返回的问题
refactor(crawl): 重构爬虫任务流程
```

| 类型       | 说明                   |
|------------|------------------------|
| `feat`     | 新功能                 |
| `fix`      | 缺陷修复               |
| `docs`     | 文档                   |
| `style`    | 格式调整（不影响逻辑） |
| `refactor` | 重构                   |
| `perf`     | 性能优化               |
| `test`     | 测试                   |
| `build`    | 构建 / 依赖            |
| `ci`       | 持续集成               |
| `chore`    | 杂项维护               |
| `revert`   | 回滚                   |
