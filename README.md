# 个性化推荐系统

基于 `Java 8 + Spring Boot + MySQL + Redis + Gorse + Vue 3` 的外卖/电商推荐示例项目。

项目已经实现：

- 商品、商户、订单、用户、行为等基础业务模块
- 基于 Gorse 的推荐服务
- 用户推荐、相似商品推荐
- Redis 推荐缓存
- 历史数据同步到 Gorse
- `classic` / `llm` 双策略推荐
- Vue3 + Element Plus 前端页面

---

## 项目介绍

这个项目模拟了一个类似美团外卖的推荐系统，后端负责业务数据管理、行为采集和推荐接口，Gorse 负责推荐召回与排序，前端负责商品展示、商户页、用户中心和推荐结果可视化。

当前支持两种推荐策略：

- `classic`
  基于 Gorse 的传统推荐逻辑，适合做基础推荐和召回

- `llm`
  在传统召回结果基础上，使用 LLM 做重排序，适合做更强的语义理解和个性化排序

---

## 技术栈

### 后端

- Java 8
- Spring Boot 2.7.18
- MyBatis-Plus 3.5.5
- MySQL 8
- Redis
- RestTemplate
- RedisTemplate

### 推荐系统

- Gorse
- Redis Stack
- Jina AI Reranker（LLM 重排序）

### 前端

- Vue 3
- Vite
- Element Plus
- Pinia
- Axios
- Vue Router

---

## 系统架构

整体架构分成 4 层：

### 1. 业务层

Spring Boot 提供：

- 用户登录
- 商品管理
- 商户管理
- 订单管理
- 用户行为采集
- 推荐接口

### 2. 数据层

MySQL 保存：

- 用户
- 商户
- 商品
- 订单
- 用户行为

Redis 保存：

- 登录态
- 推荐结果缓存

### 3. 推荐层

Gorse 分两套运行：

- `gorse classic`
  负责传统推荐

- `gorse llm`
  负责传统召回 + LLM 重排序

### 4. 前端层

Vue3 前端提供：

- 首页推荐商品
- 商品详情页
- 商户页
- 用户中心
- classic / llm 策略切换

---

## 目录结构

```text
demo
├── .env.example
├── docker-compose.yml
├── Dockerfile
├── config.toml
├── config-llm.example.toml
├── pom.xml
├── README.md
├── docker
│   ├── gorse
│   └── mysql
├── sql
│   ├── mock_takeout_data.sql
│   └── schema.sql
├── scripts
│   ├── start-gorse-llm.ps1
│   └── sync-gorse.ps1
├── src
│   └── main
│       ├── java
│       └── resources
└── frontend
    ├── Dockerfile
    ├── nginx.conf
    ├── package.json
    ├── vite.config.js
    └── src
```

---

## Docker 一键运行

如果你希望在“只有 Docker / Docker Compose”的环境里直接跑通项目，现在可以直接使用仓库中的容器编排文件。

### 经典推荐模式

首次启动：

```powershell
docker compose up -d --build
```

访问地址：

- 前端：`http://localhost:5173`
- 后端：`http://localhost:8080`
- Gorse Classic：`http://localhost:8088`

这个流程会自动完成：

- MySQL 初始化导表和模拟数据
- Redis / Redis Stack 启动
- Gorse Classic 启动
- Spring Boot 后端构建并启动
- Vue 前端构建并启动
- 历史数据自动同步到 Gorse Classic

### 启用 LLM 重排（可选）

1. 复制环境变量模板：

```powershell
Copy-Item .env.example .env
```

2. 编辑 `.env`，至少填入你自己的 `JINA_API_KEY`
3. 启动 LLM profile：

```powershell
docker compose --profile llm up -d --build
```

启用后会额外启动：

- `gorse-llm`
- `gorse-sync-llm`

同时前端会自动显示 `LLM 重排` 策略切换。

### 常用命令

查看日志：

```powershell
docker compose logs -f backend
docker compose logs -f gorse
docker compose logs -f frontend
```

停止服务：

```powershell
docker compose down
```

如果你想连数据库和缓存数据一起清空后重来：

```powershell
docker compose down -v
```

说明：

- MySQL 初始化脚本只会在数据卷第一次创建时自动执行
- `classic` 模式开箱即用
- `llm` 模式依赖外部 Jina API Key

---

## 启动步骤

建议按下面顺序启动：

1. 初始化数据库
2. 启动 Redis
3. 启动 Redis Stack
4. 启动 Gorse Classic
5. 启动 Gorse LLM（可选）
6. 启动 Spring Boot
7. 同步历史数据到 Gorse
8. 启动前端

---

## 1. 初始化数据库

进入 MySQL：

```bash
mysql --default-character-set=utf8mb4 -u root -p
```

执行建表和模拟数据脚本：

```sql
source D:/DS/demo/sql/schema.sql;
source D:/DS/demo/sql/mock_takeout_data.sql;
```

模拟数据包含：

- 100 个用户
- 50 个商户
- 500 个商品
- 5000 条行为数据

说明：

- `mock_takeout_data.sql` 会清空原有业务数据后重新导入

---

## 2. 启动 Redis

项目业务 Redis 默认配置：

- Host: `localhost`
- Port: `6379`
- Password: `123`

请确保 Redis 已启动。

---

## 3. 启动 Redis Stack

Gorse 依赖 Redis Stack：

```powershell
docker run -d --name redis-stack -p 6380:6379 redis/redis-stack-server:latest
```

---

## 4. 启动 Gorse Classic

Classic 版使用根目录的 [config.toml](config.toml)。

```powershell
docker run -d --name gorse `
  -p 8086:8086 `
  -p 8088:8088 `
  -v D:/DS/demo/config.toml:/etc/gorse/config.toml `
  zhenghaoz/gorse-in-one `
  -c /etc/gorse/config.toml
```

健康检查：

```powershell
Invoke-RestMethod http://localhost:8088/api/health/ready | ConvertTo-Json -Depth 10
```

返回 `Ready: true` 即可。

---

## 5. 启动 Gorse LLM

LLM 版请先复制 [config-llm.example.toml](config-llm.example.toml) 为本地 `config-llm.toml`，再填入你自己的 Jina Key。

默认脚本：

```powershell
.\scripts\start-gorse-llm.ps1 -RerankerAuthToken "<YOUR_JINA_API_KEY>"
```

说明：

- 脚本默认启动：
  - RPC 端口 `8096`
  - HTTP 端口 `8089`
- 默认使用：
  - `https://api.jina.ai/v1/rerank`
  - `jina-reranker-v3`

健康检查：

```powershell
Invoke-RestMethod http://localhost:8089/api/health/ready | ConvertTo-Json -Depth 10
```

---

## 6. 启动 Spring Boot 后端

后端主要配置文件：

- [src/main/resources/application.yml](src/main/resources/application.yml)
- [src/main/resources/application-dev.yml](src/main/resources/application-dev.yml)

当前默认推荐配置：

- `classic` -> `http://localhost:8088`
- `llm` -> `http://localhost:8089`

启动命令：

```powershell
mvn spring-boot:run
```

默认端口：

- `8080`

---

## 7. 同步历史数据到 Gorse

MySQL 数据不会自动进入 Gorse，必须手动同步。

### 同步到 classic + llm

```powershell
Invoke-RestMethod -Method Post "http://localhost:8080/recommend/sync/gorse?strategy=all" | ConvertTo-Json -Depth 10
```

### 只同步到 classic

```powershell
Invoke-RestMethod -Method Post "http://localhost:8080/recommend/sync/gorse?strategy=classic" | ConvertTo-Json -Depth 10
```

### 只同步到 llm

```powershell
Invoke-RestMethod -Method Post "http://localhost:8080/recommend/sync/gorse?strategy=llm" | ConvertTo-Json -Depth 10
```

也可以使用脚本：

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\sync-gorse.ps1 -Strategy all
```

---

## 8. 启动前端

进入前端目录：

```bash
cd frontend
npm install
npm run dev
```

默认访问地址：

- `http://localhost:5173`

Vite 已代理：

- `/api`
- `/recommend`

---

## 前端登录说明

前端已接入登录页，登录后推荐、订单、浏览记录自动绑定当前账号。

模拟数据默认账号：

- 用户名：`user001` ~ `user100`
- 密码：`123456`

说明：

- 这个密码不是前端写死的业务规则
- 是模拟数据 SQL 中导入的固定密码

---

## API 说明

### 推荐接口

#### 1. 用户推荐

```http
GET /recommend/user/{userId}?n=10&strategy=classic
GET /recommend/user/{userId}?n=10&strategy=llm
```

参数：

- `userId`：用户 ID
- `n`：返回数量，默认 10
- `strategy`：推荐策略，`classic` 或 `llm`

#### 2. 相似商品推荐

```http
GET /recommend/item/{itemId}?n=10&strategy=classic
GET /recommend/item/{itemId}?n=10&strategy=llm
```

参数：

- `itemId`：商品 ID
- `n`：返回数量
- `strategy`：推荐策略

#### 3. 历史数据同步到 Gorse

```http
POST /recommend/sync/gorse?strategy=all
```

参数：

- `strategy=classic|llm|all`

---

### 行为接口

#### 浏览

```http
POST /api/behaviors/click?userId=1&itemId=1
```

#### 加购

```http
POST /api/behaviors/cart?userId=1&itemId=1
```

#### 下单

```http
POST /api/behaviors/buy?userId=1&itemId=1
```

#### 点赞

```http
POST /api/behaviors/like?userId=1&itemId=1
```

#### 查询用户行为

```http
GET /api/behaviors/user/{userId}
```

---

### 商品接口

#### 商品列表

```http
GET /api/products
GET /api/products?merchantId=1
```

#### 商品详情

```http
GET /api/products/{id}
```

---

### 商户接口

#### 商户列表

```http
GET /api/merchants
```

#### 商户详情

```http
GET /api/merchants/{id}
```

---

### 订单接口

#### 用户订单列表

```http
GET /api/orders/user/{userId}
```

#### 创建订单

```http
POST /api/orders
```

#### 订单详情

```http
GET /api/orders/{id}
```

---

### 用户接口

#### 登录

```http
POST /api/users/login
```

请求体：

```json
{
  "username": "user001",
  "password": "123456"
}
```

#### 注册

```http
POST /api/users/register
```

#### 用户列表

```http
GET /api/users
```

---

## 验证方式

### 验证 classic 推荐

```powershell
Invoke-RestMethod "http://localhost:8080/recommend/user/1?strategy=classic&n=10" | ConvertTo-Json -Depth 10
```

### 验证 llm 推荐

```powershell
Invoke-RestMethod "http://localhost:8080/recommend/user/1?strategy=llm&n=10" | ConvertTo-Json -Depth 10
```

### 验证 gorse classic

```powershell
Invoke-RestMethod -Headers @{ 'X-API-Key'='gorse-demo-api-key' } "http://localhost:8088/api/recommend/u1?n=10" | ConvertTo-Json -Depth 10
```

### 验证 gorse llm

```powershell
Invoke-RestMethod -Headers @{ 'X-API-Key'='gorse-demo-api-key' } "http://localhost:8089/api/recommend/u1?n=10" | ConvertTo-Json -Depth 10
```

---

## 离线评测脚本

项目提供了一个近线离线评测脚本，用于基于当前数据库中的用户行为数据，直接评测 `classic` 和 `llm` 两种推荐策略。

脚本位置：

- [scripts/offline-eval.ps1](scripts/offline-eval.ps1)

### 当前支持的指标

- `Precision@K`
- `Recall@K`
- `HitRate@K`
- `NDCG@K`
- `MRR@K`
- `Coverage@K`

### 评测逻辑

当前版本属于“近线离线评测”：

- 从 `user_behavior` 表读取用户行为
- 将 `buy`、`cart`、`like` 作为正反馈
- 调用当前系统的推荐接口获取 TopK 结果
- 将推荐结果与正反馈集合做匹配，计算指标

### 运行方式

评测 classic：

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\offline-eval.ps1 -Strategy classic -TopK 10 -Mode all_positive
```

评测 llm：

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\offline-eval.ps1 -Strategy llm -TopK 10 -Mode all_positive
```

同时评测两种策略：

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\offline-eval.ps1 -Strategy all -TopK 10 -Mode all_positive
```

### 参数说明

- `Strategy`
  - `classic`
  - `llm`
  - `all`

- `TopK`
  - 推荐前 K 个商品进行评测，例如 `10`

- `Mode`
  - `all_positive`
    使用用户全部正反馈商品作为真实集合
  - `latest_positive`
    只使用用户最近一次正反馈商品作为真实集合

例如：

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\offline-eval.ps1 -Strategy llm -TopK 10 -Mode latest_positive
```

### 输出结果

脚本会：

1. 在控制台打印 JSON 结果
2. 自动把结果保存到 `target` 目录

例如：

- `target/offline-eval-classic-k10-all_positive.json`
- `target/offline-eval-llm-k10-latest_positive.json`

### 结果字段说明

- `totalUsers`
  数据集中用户总数
- `evaluatedUsers`
  实际参与评测的用户数
- `precisionAtK`
  前 K 个推荐里命中的比例
- `recallAtK`
  真实正样本被召回的比例
- `hitRateAtK`
  前 K 个推荐中至少命中 1 个正样本的比例
- `ndcgAtK`
  排序质量指标，命中位置越靠前越高
- `mrrAtK`
  第一个命中结果越靠前越高
- `coverageAtK`
  推荐结果覆盖商品的比例
- `samples`
  部分示例用户的真实商品与推荐商品对比

### 使用建议

如果你用于论文实验，建议至少跑两组：

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\offline-eval.ps1 -Strategy classic -TopK 10 -Mode latest_positive
powershell -ExecutionPolicy Bypass -File .\scripts\offline-eval.ps1 -Strategy llm -TopK 10 -Mode latest_positive
```

然后对比：

- `HitRate@10`
- `NDCG@10`
- `MRR@10`
- `Coverage@10`

这样可以比较直观地说明 classic 与 llm 两种策略的差异。

---

## 默认端口

- Spring Boot：`8080`
- Gorse Classic HTTP：`8088`
- Gorse LLM HTTP：`8089`
- Gorse Classic RPC：`8086`
- Gorse LLM RPC：`8096`
- Redis：`6379`
- Redis Stack：`6380`
- Frontend：`5173`

---

## 当前支持的推荐模式

### 1. Classic

- Gorse 传统推荐
- 速度快
- 易于稳定运行

### 2. LLM

- Gorse 传统召回
- Jina AI 做最终重排序
- 更适合语义理解和细粒度偏好建模

---

## 注意事项

- 修改了 `config.toml` 或 `config-llm.toml` 后，需要重启对应 Gorse 容器
- MySQL 数据导入后，不会自动进入 Gorse，必须执行同步接口
- `gorse-llm` 和 `classic` 是两套独立推荐实例，都需要各自同步数据
- 如果你要验证 LLM 是否真的生效，除了看推荐结果，还应查看：
  - `gorse-llm` 日志
  - Jina 控制台调用次数

---

## 一键跑通最短路径

1. 导入数据库脚本
2. 启动 Redis
3. 启动 Redis Stack
4. 启动 `gorse`
5. 启动 `gorse-llm`
6. 启动 Spring Boot
7. 调用 `/recommend/sync/gorse?strategy=all`
8. 启动前端
9. 登录前端并切换 `经典推荐 / LLM 重排`

这样即可完整跑通项目。
