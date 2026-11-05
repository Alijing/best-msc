# BestMSC

个人业务后台服务（CobWeb），基于 Spring Boot 的多模块 Maven 项目。当前以单体应用为主，提供系统管理、小说爬取、视频资料、加班任务等能力。

## 技术栈

| 类别 | 选型 |
|------|------|
| 基础框架 | Spring Boot `2.5.0`、Java `8` |
| 持久层 | MyBatis-Plus、Druid、MySQL |
| 缓存 | Redis |
| 接口文档 | Knife4j / OpenAPI 3 |
| 其他 | JWT、WebSocket、Jsoup、EasyExcel、Hutool |

## 模块结构

```text
best-msc
├── best-msc-common          # 公共能力
│   ├── best-msc-core        # 统一响应 R、业务异常、通用工具
│   └── best-msc-log         # 日志相关
└── best-msc-cobweb          # 主业务服务（端口 8135）
```

## 功能概览

- **认证授权**：登录 / 登出、Token、菜单与角色权限
- **系统管理**：部门、字典、菜单、角色、爬虫配置账号
- **小说爬取**：分析目录、提取正文、创建与查询爬取任务
- **视频资料**：演员、片单/口味相关管理
- **工作台**：仪表盘、加班与任务信息
- **实时能力**：WebSocket 推送

## 快速开始

### 环境要求

- JDK 8+
- Maven 3.6+
- MySQL 8.x
- Redis

### 配置

编辑 `best-msc-cobweb/src/main/resources/application.yml`：

- `spring.datasource.*`：数据库连接
- `spring.redis.*`：Redis 连接
- `best-msc-py.url`：可选，Python 辅助服务地址
- `best_msc_collect.url`：可选，采集服务地址

### 启动

```bash
# 根目录编译
mvn clean install -DskipTests

# 启动 cobweb
mvn -pl best-msc-cobweb spring-boot:run
```

或直接运行启动类：

`com.jing.msc.cobweb.CobwebApp8135`

服务默认端口：`8135`

### 接口文档

启动后访问：

- Knife4j：`http://localhost:8135/doc.html`
- Swagger UI：`http://localhost:8135/swagger-ui.html`

## Git 提交规范

提交信息使用 Conventional Commits，**描述部分使用中文**，例如：

```text
feat(cobweb): 完善系统字典管理功能
fix(auth): 修复 Token 过期后未正确返回的问题
refactor(crawl): 重构爬虫任务流程
```

常用类型：

| 类型 | 说明 |
|------|------|
| `feat` | 新功能 |
| `fix` | 缺陷修复 |
| `docs` | 文档 |
| `style` | 格式调整（不影响逻辑） |
| `refactor` | 重构 |
| `perf` | 性能优化 |
| `test` | 测试 |
| `build` | 构建 / 依赖 |
| `ci` | 持续集成 |
| `chore` | 杂项维护 |
| `revert` | 回滚 |

## 版本

当前版本：`0.0.0.1-alpha`
