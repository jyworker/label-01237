# Sentinel 限流/熔断 验证文档

## 1. 环境说明

- Sentinel Dashboard: http://localhost:8858 (默认账号密码: sentinel/sentinel)
- material-service 端口: 8719
- material-borrow-service 端口: 8729

## 2. 配置说明

两个微服务均已在 `application.yml` 中配置 Sentinel：

```yaml
spring:
  cloud:
    sentinel:
      transport:
        dashboard: ${SENTINEL_HOST:localhost}:8858
        port: 8719  # 或 8729
```

借阅服务的 OpenFeign 已开启 Sentinel 支持：

```yaml
spring:
  cloud:
    openfeign:
      sentinel:
        enabled: true
```

## 3. 限流规则示例

参见 `sentinel-rules.json`，包含以下规则：

| 资源 | 限流阈值(QPS) | 说明 |
|------|-------------|------|
| GET /material/list | 50 | 资料列表 |
| GET /material/get/{id} | 100 | 资料详情 |
| POST /material/add | 10 | 新增资料 |
| PUT /material/deductStock/{id} | 30 | 库存扣减 |
| POST /borrow/create | 20 | 创建借阅 |

## 4. 熔断规则示例

参见 `sentinel-degrade-rules.json`，包含以下规则：

| 资源 | 熔断策略 | 阈值 | 熔断时长 |
|------|---------|------|---------|
| GET /material/list | 慢调用比例 | 500ms, 50% | 10s |
| POST /borrow/create | 异常比例 | 50% | 15s |

## 5. 服务降级（Fallback）

借阅服务通过 `MaterialFeignFallbackFactory` 实现 Feign 降级：

- `getMaterialById` → 返回 "获取资料信息失败（服务降级）"
- `deductStock` → 返回 "库存扣减失败（服务降级）"
- `rollbackStock` → 返回 "库存回滚失败（服务降级）"

## 6. 验证步骤

### 6.1 验证限流

```powershell
# 快速发送请求触发限流
1..100 | ForEach-Object { Invoke-WebRequest -Uri "http://localhost:9090/material/list" -UseBasicParsing | Select-Object StatusCode }
```

在 Sentinel Dashboard 中可观察到流量曲线和限流拦截数。

### 6.2 验证熔断

1. 停止 material-service 容器
2. 调用借阅接口，观察 Fallback 降级响应
3. 在 Sentinel Dashboard 查看熔断状态

```powershell
# 停止资料服务
docker stop material-service

# 调用借阅详情，应返回降级响应
Invoke-WebRequest -Uri "http://localhost:9090/borrow/detail/1" -UseBasicParsing

# 恢复服务
docker start material-service
```

### 6.3 在 Dashboard 中手动配置规则

1. 访问 http://localhost:8858
2. 登录 sentinel/sentinel
3. 左侧选择 material-service 或 material-borrow-service
4. 点击"流控规则" → "新增流控规则"
5. 填入资源名、阈值等参数
6. 点击"新增"保存

## 7. 补偿机制验证

借阅创建流程包含分布式事务补偿：

1. 调用 material-service 扣减库存
2. 插入借阅记录
3. 若步骤2失败，自动调用 rollbackStock 回滚库存

日志中可观察到补偿流程：
```
库存补偿回滚成功: materialId=xxx
```
