# 药急送 · 社区药房 O2O

> 微信小程序 + 管理端 + Spring Boot 后端，覆盖「浏览 → 下单 → 处方审核 → 履约 → 评价」完整链路。

## 项目定位

不是外卖换皮：在交易链之上补了**处方药合规审核**、**门店级库存**、**配送/自取双履约**三条药店特有流程。

## 技术栈

| 层 | 技术 |
|---|---|
| 后端 | Spring Boot 2.7 / MyBatis / MySQL 8 / Redis 5 / JWT |
| 小程序 | 原生 WXML/WXSS/JS，10 个页面 |
| 管理端 | Vue 3 + Vite + Element Plus，7 个页面 |
| 测试 | 自研 Python 压测脚本（Redis Lua 秒杀） |

## 功能清单

**用户端（小程序）**

- 药品浏览：分类、搜索（药名/功效）、详情、处方药标识
- 购物车：加购、改数量、库存上限拦截
- 下单：配送/自取、优惠券抵扣、模拟支付
- 处方：拍照上传 → 药师审核 → 通过后才能下单
- 优惠券：领券中心（普通券/秒杀券）、我的券（未使用/已使用/已过期）
- 订单：列表、详情、取药码、取消
- AI 客服：FAQ + 药品用法检索 + 订单查询 + 转人工

**管理端**

- 药品/分类管理（含处方属性、上下架）
- 订单管理（接单、派送、完成、取药码核销）
- 处方审核（图片预览、通过/驳回）
- 优惠券上下架、门店与库存、AI FAQ 维护

## 几个关键实现

### 1. 秒杀券：Redis + Lua + 唯一索引三层防线

```lua
-- 判断库存 → 判断重复 → 扣减 → 记账，四步在一个脚本里原子完成
if tonumber(stock) <= 0 then return 3 end
if redis.call('sismember', KEYS[2], ARGV[1]) == 1 then return 2 end
redis.call('decr', KEYS[1])
redis.call('sadd', KEYS[2], ARGV[1])
```

- **Redis 判重**：挡住绝大多数重复请求，库存实时准确
- **数据库唯一索引**：`uk_user_voucher` 兜底，Redis 失效也不会真的重复
- **key 带 hash tag**（`seckill:{3}:stock`）：多 key 同槽，未来上集群不会 CROSSSLOT

压测结果（500 用户抢 100 张券）：

| 并发 | 成功 | 超卖 | 重复 | QPS | P99 |
|---|---|---|---|---|---|
| 50 | 100 | 0 | 0 | 679 | 159ms |
| 100 | 100 | 0 | 0 | 995 | 108ms |

详见 [压测报告](docs/压测报告-秒杀.md)。

### 2. 库存与一致性

下单扣库存用**条件更新**，不是「先查后减」：

```sql
update store_stock set stock = stock - #{n}
where store_id = ? and medicine_id = ? and stock >= #{n}
```

影响行数为 0 即库存不足，抛异常回滚整单。订单取消/超时会回滚库存**和**优惠券，回滚 SQL 都带条件（`and status = 1`）保证幂等。

### 3. 处方合规

- 下单时校验：含 `rx_flag=1` 的药品，必须传处方 id，且 `status=1`（药师已通过）
- 管理端审核：驳回必填理由，已审核不可重复审
- 订单落库记录 `prescription_id`，可追溯

### 4. AI 客服：七条路径，只有一条真用模型

| 类型 | 路径 |
|---|---|
| 问候 | 固定话术（不消耗调用） |
| 配送/退换/支付/门店 | FAQ 库（0 成本、答案确定） |
| 药品用法 | 药品库检索（有数据不编造） |
| 处方药用法 | 直接转药师（合规红线） |
| 高危/特殊人群 | 就医指引（不交给概率） |
| 查订单 | 真实查库（工具调用） |
| 其余 | 大模型 + 资料约束 |

模型可通过 `sky.ai.enabled` 一键关闭，关掉后系统仍完整可用（走 FAQ + 兜底）。

## 本地启动

**前置**：JDK 17+、MySQL 8、Redis 5、Node 18+

```bash
# 1. 建库并导入结构与数据
mysql -uroot -p < sql/01-schema.sql

# 2. 后端（8088）
cd backend && mvn spring-boot:run

# 3. 管理端（5173）
cd admin-web && npm install && npm run dev
```

小程序：用微信开发者工具导入 `miniapp/`，勾选「不校验合法域名」。

**演示账号**

| 端 | 账号 |
|---|---|
| 管理端 | admin / 123456 |
| 小程序 | 自动演示登录（调用 `/user/user/testLogin`） |

## 目录结构

```
backend/    Spring Boot（sky-common / sky-pojo / sky-server）
admin-web/  Vue3 管理端
miniapp/    微信小程序
sql/        建表与种子数据
docs/       压测报告、演示脚本
```

## 已知限制

- 支付为模拟（无商户资质），未接真实微信支付
- 图片存本地 `uploads/`，未接 OSS（代码已隔离成一个方法）
- 地址簿、评价内容模块未实现
- AI 客服未做多轮上下文（消息已落库，扩展成本低）

## 配置说明

敏感配置全部走环境变量，仓库内不含任何密钥：

```bash
ALIYUN_OSS_AK=xxx
ALIYUN_OSS_SK=xxx
WECHAT_APPID=xxx
WECHAT_SECRET=xxx
DEEPSEEK_API_KEY=sk-xxx
```
