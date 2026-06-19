# 本地启动（无 Docker）

如果当前机器没有 Docker，可以按本文一步步装好 JDK / Node / PostgreSQL，本地起整套环境。
启动后访问地址、测试账号与 README 一致。

---

## 1. 装运行时

| 工具 | 版本 | 下载 |
|---|---|---|
| JDK | 17+ | https://adoptium.net/ （选 Temurin 17 LTS） |
| Maven | 3.8+ | https://maven.apache.org/download.cgi |
| Node.js | 20 LTS | https://nodejs.org/ |
| PostgreSQL | 16 | https://www.postgresql.org/download/windows/ |

安装完成后，确认命令可用：

```bash
java -version       # openjdk version "17..."
mvn -version
node -v             # v20.x
psql --version      # psql (PostgreSQL) 16.x
```

> JDK / Maven / Node 安装完后，Windows 通常需要重开终端，让 PATH 生效。

---

## 2. 准备数据库

打开 `psql`（或 pgAdmin）以超级用户执行：

```sql
CREATE USER ai_platform WITH PASSWORD 'ai_platform_123';
CREATE DATABASE ai_dev_platform OWNER ai_platform;
GRANT ALL PRIVILEGES ON DATABASE ai_dev_platform TO ai_platform;
```

之后 Flyway 会在后端启动时自动建表，并由 `DataInitializer` 写入演示账号 + 工程师档案 + 服务包 + 需求。

---

## 3. 启动后端

```bash
cd D:/dev/orders/ai_order/backend
mvn spring-boot:run
```

首次会拉依赖，约 2~5 分钟。看到下面这一行即为就绪：

```
Tomcat started on port(s): 8080 (http)
```

验证：

```bash
curl http://localhost:8080/api/health
# {"code":0,"message":"ok","data":{"status":"UP",...}}
```

> 如果数据库不在 localhost:5432，或用户名/密码不同，修改
> `backend/src/main/resources/application.yml` 里的 datasource 部分。

---

## 4. 启动前端

新开一个终端：

```bash
cd D:/dev/orders/ai_order/frontend
npm install
npm run dev
```

看到 `Local: http://localhost:3000/` 即可。前端 dev server 已配好 `/api`
代理到 `http://localhost:8080`，跨域无需额外配置。

---

## 5. 验证

打开浏览器：

- 前端：http://localhost:3000
- 登录账号：
  - 管理员 `admin` / `admin123456`
  - 工程师 `dev_demo` / `dev123456`
  - 需求方 `client_demo` / `client123456`

可以直接看到首页有"RAG 知识库系统开发"服务、需求大厅有"企业知识库问答系统开发"需求。

按 README 中的 17 步验收链路或 `docs/api-smoke-test.http` 走完完整流程。

---

## 6. 常见问题

**Q: 启动后端时 `Connection refused` / `password authentication failed`**
检查 PostgreSQL 是否启动；确认 `ai_platform` 用户、`ai_dev_platform` 库已建好；
确认密码与 `application.yml` 一致；
PostgreSQL 默认 `pg_hba.conf` 可能要求 `md5` / `scram-sha-256`，新装库时 `psql` 改密码即可。

**Q: `mvn spring-boot:run` 长期卡在依赖下载**
切换 Maven 镜像，在 `~/.m2/settings.xml` 加阿里云源：

```xml
<mirrors>
  <mirror>
    <id>aliyun</id>
    <mirrorOf>central</mirrorOf>
    <url>https://maven.aliyun.com/repository/public</url>
  </mirror>
</mirrors>
```

**Q: `npm install` 慢**
临时换源：

```bash
npm config set registry https://registry.npmmirror.com
```

**Q: 端口被占用**
- 后端改端口：`backend/src/main/resources/application.yml` 里 `server.port`
- 前端改端口：`frontend/vite.config.ts` 里 `server.port`，并同步改 `proxy.target`

**Q: Flyway 报 `Migration checksum mismatch`**
说明你手动改过 `V1__init_schema.sql`。开发期可以清库重来：

```sql
DROP SCHEMA public CASCADE;
CREATE SCHEMA public;
GRANT ALL ON SCHEMA public TO ai_platform;
```

然后重启后端。

---

## 7. 想用 IDEA 跑

- 用 IDEA 打开 `backend` 目录，等依赖下完，
  右键 `AiDevPlatformApplication` → Run。
- 前端在 IDEA 终端里 `npm install && npm run dev` 即可。
- IDEA 自带的 HTTP Client 可以直接打开 `docs/api-smoke-test.http`，
  逐步 Send Request 跑完整业务链路。
