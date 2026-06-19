# AI 研发者接单平台 — 第二阶段试运营版

类似 BOSS 直聘 + 技术服务接单平台的 Web 产品，专门服务于 AI 工程师接 AI 开发、RAG、Agent、ComfyUI、CV/OCR 等需求。

第二阶段目标：从 Demo MVP 升级为可真实试运营的交易平台。
核心闭环：
**注册登录 → 工程师主页/服务包 → 需求发布 → 报价 → 订单 → 担保支付 → 里程碑交付/验收 → 评价信用 → 运营/财务后台**

---

## 技术栈

| 层 | 技术 |
|---|---|
| 前端 | Vue3 + Vite + TypeScript + Vue Router + Pinia + Element Plus + Axios + STOMP WebSocket |
| 后端 | Spring Boot 3 + Java 17 + MyBatis-Plus + Spring Security + JWT + Spring WebSocket/STOMP |
| 数据库 | PostgreSQL 16（Flyway 管理迁移，使用 PostgreSQL Full Text Search） |
| 部署 | Docker Compose |

---

## 快速启动

### 一键启动（推荐）

```bash
docker compose up -d --build
```

启动后访问：

| 服务 | 地址 |
|---|---|
| 前端 | http://localhost:3000 |
| 后端 | http://localhost:8080 |
| 后端健康 | http://localhost:8080/api/health |
| PostgreSQL | localhost:5432 (db: `ai_dev_platform`, user: `ai_platform`, pass: `ai_platform_123`) |

### 本地开发

需要本机或 Docker 跑一份 PostgreSQL（监听 5432，数据库 `ai_dev_platform`，用户名/密码 `ai_platform` / `ai_platform_123`）。

> **没装 Docker** 也能跑：看 `docs/local-setup.md` 里的完整本地启动手册（含 JDK / Node / PostgreSQL 装好后的逐步命令）。

后端：

```bash
cd backend
mvn spring-boot:run
```

前端：

```bash
cd frontend
npm install
npm run dev              # 监听 3000，自动代理 /api -> http://localhost:8080
```

---

## 测试账号

首次启动时后端 `DataInitializer` 会自动写入以下账号（密码使用 BCrypt 加密存储）：

| 角色 | 账号 | 密码 |
|---|---|---|
| 管理员 | admin | admin123456 |
| AI 工程师 | dev_demo | dev123456 |
| AI 工程师 | dev_cv | dev123456 |
| 需求方 | client_demo | client123456 |
| 需求方 | client_ops | client123456 |

首次启动还会自动预置：

- `dev_demo` 的一份已审核通过的工程师档案（"LLM 应用工程师 · RAG / Agent / 私有化部署"）
- `dev_demo` 的一个已上架已审核的服务包（"RAG 知识库系统开发（标准版）"）
- `client_demo` 的一条已发布已审核的需求（"企业内部知识库问答系统开发"）

打开 `/developers`、`/services`、`/demands` 立即可见。

---

## 项目结构

```
ai_order/
├── backend/                      Spring Boot 后端
│   ├── src/main/java/com/aiplatform/
│   │   ├── common/               ApiResponse, BizException, JwtUtils, PageResult
│   │   ├── config/               SecurityConfig, JwtFilter, MybatisPlusConfig, DataInitializer
│   │   ├── auth/                 注册/登录/JWT
│   │   ├── user/                 用户
│   │   ├── developer/            工程师资料
│   │   ├── servicepackage/       服务包
│   │   ├── demand/               需求
│   │   ├── quote/                报价（接受时自动生成订单）
│   │   ├── order/                订单状态机
│   │   ├── payment/              支付单、支付流水、钱包、佣金、提现
│   │   ├── milestone/            里程碑交付与验收
│   │   ├── review/               评价与信用统计
│   │   ├── ops/                  审计日志与事件埋点
│   │   ├── message/              HTTP 历史消息 + STOMP 实时消息
│   │   ├── admin/                管理后台、运营看板、财务管理
│   │   └── health/               健康检查
│   ├── src/main/resources/
│   │   ├── application.yml
│   │   └── db/migration/         Flyway SQL
│   └── Dockerfile
├── frontend/                     Vue3 前端
│   ├── src/{api,components,layouts,router,stores,utils,types,views}
│   ├── nginx.conf
│   └── Dockerfile
└── docker-compose.yml
```

---

## API 速查

| 模块 | 主要接口 |
|---|---|
| 认证 | `POST /api/auth/register`, `POST /api/auth/login`, `GET /api/auth/me`, `POST /api/auth/logout` |
| 工程师 | `GET /api/developers`, `GET /api/developers/{userId}`, `GET/POST/PUT /api/developer/profile` |
| 服务包 | `GET /api/services`, `GET/POST/PUT/DELETE /api/developer/services`, `PUT /api/developer/services/{id}/publish\|offline` |
| 需求 | `GET /api/demands`, `GET/POST/PUT/DELETE /api/client/demands`, `PUT /api/client/demands/{id}/publish\|close` |
| 报价 | `POST/GET /api/dev/quotes`, `GET /api/client/quotes`, `PUT /api/client/quotes/{id}/accept\|reject`, `PUT /api/dev/quotes/{id}/withdraw` |
| 订单 | `GET /api/client/orders`, `GET /api/dev/orders`, `GET /api/orders/{id}`, `PUT /api/orders/{id}/mock-pay\|cancel` |
| 支付 | `POST /api/payments/orders`, `POST /api/payments/callback`, `GET /api/payments/orders/{id}` |
| 里程碑 | `GET /api/orders/{id}/milestones`, `PUT /api/client/orders/{id}/milestones`, `PUT /api/dev/milestones/{id}/submit`, `PUT /api/client/milestones/{id}/accept\|reject` |
| 评价 | `POST/GET /api/orders/{id}/reviews`, `GET /api/admin/reviews`, `PUT /api/admin/reviews/{id}/hide\|show` |
| 消息 | `GET /api/conversations`, `POST /api/conversations`, `GET/POST /api/conversations/{id}/messages`, `PUT /api/conversations/{id}/read`, STOMP `/ws`, 发布 `/app/chat.send` |
| 推荐/搜索 | `GET /api/demands/{id}/recommended-developers`, `GET /api/developer/recommended-demands` |
| 管理 | `GET /api/admin/dashboard`, `GET /api/admin/users\|developers\|services\|demands\|orders`, `GET /api/admin/finance/payment-orders\|transactions\|commissions\|withdraws` |

所有接口统一返回：

```json
{ "code": 0, "message": "ok", "data": ... }
```

`code = 0` 为成功；非 0 为业务错误，前端拦截器统一弹 toast。

JWT 通过请求头 `Authorization: Bearer <token>` 传递。

---

## 角色权限

| 路径前缀 | 角色 |
|---|---|
| `/api/auth/*`, 公开列表 | 公开 |
| `/api/admin/**` | ADMIN |
| `/api/developer/**`, `/api/dev/**` | DEVELOPER |
| `/api/client/**` | CLIENT |
| `/api/orders/*`, `/api/conversations/*`, `/api/payments/orders/*` | 已登录（业务层再校验所有权） |
| `/api/payments/callback`, `/ws` | 公开入口（回调/握手后业务层校验） |

---

## 订单状态流转

```
[报价被接受] → WAIT_PAY
   ↓ POST /api/payments/orders 或 PUT /api/orders/{id}/mock-pay
PAID_ESCROW
   ↓ 工程师提交第一个里程碑
IN_PROGRESS
   ↓ 里程碑提交
WAIT_ACCEPTANCE（里程碑级）
   ↓ 需求方逐个确认
COMPLETED（所有里程碑 ACCEPTED 后自动完成）
```

接受报价时（事务）：

- 当前 quote → ACCEPTED
- 同一需求的其它 PENDING/VIEWED 报价 → REJECTED
- 需求 → SELECTED
- 自动生成订单（status=WAIT_PAY）
- 自动生成默认里程碑（可在支付前由需求方拆分为多个里程碑）

模拟支付：创建/复用 payment_order，写 payment_transaction，计算 platform_commission，工程师钱包 pending_settlement 增加，订单 → PAID_ESCROW。
里程碑全验收：需求 → COMPLETED；订单 → COMPLETED；佣金 SETTLED；工程师钱包余额入账。

---

## 核心业务链路（演示用）

1. 工程师注册登录（`/register` 选择"我是 AI 工程师"）
2. 在 `/dev/profile` 编辑工程师主页并保存（进入 PENDING）
3. 在 `/dev/services/create` 发布"RAG 知识库开发"服务包
4. 管理员 `admin` 在 `/admin/developers` 与 `/admin/services` 审核通过
5. 需求方注册登录（`/register` 选择"我是需求方"）
6. 在 `/client/demands/create` 发布"企业知识库问答系统开发"需求并发布
7. 管理员在 `/admin/demands` 审核通过
8. 工程师在 `/dev/demands` 看到需求 → 进入详情 → 提交报价
9. 需求方在 `/client/quotes` 查看报价 → 接受
10. 系统生成订单（`/client/orders`）
11. 需求方可在 `/client/orders` 支付前配置里程碑，然后点击"模拟支付"
12. 工程师在 `/dev/orders` 按里程碑提交交付
13. 需求方逐个确认或驳回里程碑；全部确认后订单自动 COMPLETED
14. 双方在订单详情中提交评价
15. 管理员可以在 `/admin/dashboard`、`/admin/finance`、`/admin/reviews` 查看 GMV、支付流水、佣金和评价

---

## 数据库迁移

`backend/src/main/resources/db/migration/` 下的 Flyway SQL 会自动执行。

- `V1__init_schema.sql`：第一阶段基础表。
- `V2__phase2_trading_platform.sql`：审计/事件、支付、钱包、佣金、提现、里程碑、评价信用、全文搜索索引。

默认账号由 `DataInitializer` 在启动时插入（找不到 username 才创建）。

---

## 接口 Smoke Test

`docs/api-smoke-test.http` 收录了完整的 17 步验收链路（健康检查 → 三个角色登录 → 工程师档案/服务 → 管理员审核 → 需求 → 报价 → 订单四态流转 → 后台收尾查看）。

在 IntelliJ IDEA 直接打开即可逐条 Send；在 VS Code 安装 "REST Client" 扩展同样支持。变量（token、id）会在前一步响应后自动注入到后续请求里。

---

## 第二阶段边界

- 保留 `mock-pay` 用于开发环境演示；真实支付只预留支付单与回调接口。
- 不做 App，不拆微服务，不引入 Elasticsearch。
- 搜索使用 PostgreSQL Full Text Search；`embedding` 字段已预留，暂不强制接大模型或 pgvector。
- 纠纷只预留订单状态 `DISPUTING` 和后台入口基础能力，复杂仲裁流程后续阶段实现。
