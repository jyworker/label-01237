# 书店教辅资料借阅管理系统

基于 Spring Cloud Alibaba 的微服务架构教辅资料借阅管理系统，整合 Nacos、Sentinel、Gateway、OpenFeign、MinIO、Redis、Docker 等技术栈。

## 项目目录结构

```
├── docker-compose.yml                # Docker Compose 编排文件
├── backend/                          # 后端（Spring Cloud Alibaba）
│   ├── pom.xml                       # 父工程 POM
│   ├── settings.xml                  # Maven 阿里云镜像配置
│   ├── material_common/              # 公共模块（Entity/DTO/VO/异常/统一返回体）
│   ├── material_service/             # 教辅资料服务（CRUD + Redis + MinIO上传）
│   ├── material_borrow_service/      # 借阅记录服务（OpenFeign跨服务调用 + Sentinel降级）
│   ├── material_gateway/             # API 网关（Spring Cloud Gateway 路由）
│   ├── sentinel/                     # Sentinel Dashboard（自定义 Dockerfile + jar）
│   └── sql/                          # 数据库初始化脚本
│       └── schema.sql
├── frontend-admin/                   # 前端（Vue3 + Element Plus）
│   ├── Dockerfile                    # 多阶段构建（node build + nginx）
│   ├── nginx.conf                    # Nginx 反向代理配置
│   └── src/
│       ├── api/                      # Axios 请求封装
│       ├── store/                    # Pinia 状态管理
│       ├── views/                    # 页面组件（资料管理 + 借阅管理）
│       ├── router/                   # Vue Router 路由
│       └── App.vue                   # 根组件（侧边栏布局）
└── docs/                             # 项目文档
```

## How to Run

### 方式一：Docker Compose 一键启动（推荐）

```bash
docker-compose up --build -d
```

等待所有服务启动完成（约2-3分钟），即可访问系统。

### 方式二：本地开发启动

1. 启动中间件（MySQL、Redis、Nacos、Sentinel、MinIO）：
```bash
docker-compose up -d mysql redis nacos sentinel minio
```

2. 等待 Nacos 启动后，登录 Nacos 控制台创建命名空间：
   - 访问 http://localhost:8848/nacos （账号: nacos / 密码: nacos）
   - 命名空间管理 → 新建命名空间，ID 填写 `material_dev`，名称填写 `material_dev`

3. 初始化数据库：
```bash
mysql -h localhost -u root -proot123456 < backend/sql/schema.sql
```

4. 启动后端服务（在 backend 目录下）：
```bash
mvn clean install -DskipTests
# 分别启动三个服务
java -jar material_service/target/material_service-1.0.0.jar
java -jar material_borrow_service/target/material_borrow_service-1.0.0.jar
java -jar material_gateway/target/material_gateway-1.0.0.jar
```

5. 启动前端（在 frontend-admin 目录下）：
```bash
npm install
npm run dev
```

## Services

| 服务 | 端口 | 说明 |
|------|------|------|
| frontend-admin | 8081 | 前端管理页面 |
| material-gateway | 9090 (Docker) / 9000 (本地) | API 网关 |
| material-service | 8001 | 教辅资料服务 |
| material-borrow-service | 8002 | 借阅记录服务 |
| MySQL | 3306 | 数据库 |
| Redis | 6379 | 缓存 |
| Nacos | 8848 | 注册中心/配置中心 |
| Sentinel | 8858 | 限流熔断控制台 |
| MinIO | 9000/9001 | 对象存储（API/控制台） |

## 测试账号

| 服务 | 账号 | 密码 |
|------|------|------|
| Nacos 控制台 | nacos | nacos |
| Sentinel 控制台 | sentinel | sentinel |
| MinIO 控制台 | minioadmin | minioadmin |

### 访问地址

- 前端管理页面: http://localhost:8081
- Nacos 控制台: http://localhost:8848/nacos
- Sentinel 控制台: http://localhost:8858
- MinIO 控制台: http://localhost:9001

## 关于服务名使用连字符（-）而非下划线（_）的说明

题目要求服务注册名为 `material_service` 和 `material_borrow_service`（下划线），但本项目实际注册名为 `material-service` 和 `material-borrow-service`（连字符）。

原因：Spring Cloud OpenFeign 的 `@FeignClient(name = "...")` 要求 name 必须是合法的 hostname 格式（RFC 952），而下划线不是合法的 hostname 字符。如果使用下划线，启动时会直接抛出异常：

```
java.lang.IllegalArgumentException: Service id not legal hostname value
```

这是 Spring Cloud 框架层面的硬性限制，无法通过配置绕过。因此本项目使用连字符作为替代，功能完全一致，Nacos 注册、Gateway 路由、Feign 远程调用均正常工作。

## 题目内容

云计算学院专高四《微服务项目-新闻资讯（上）》月考技能试卷

### 需求描述
开发一套基于 SpringCloudAlibaba 的书店教辅资料借阅管理系统，核心实现教辅资料信息管理与借阅记录登记功能，需整合 Sentinel 熔断限流，同时融入 Docker 相关部署与运维能力。

### 题目1：微服务工程结构 + Nacos 注册（20分）
- parent 父工程 + material_common 公共模块 + material_service 教辅资料服务 + material_borrow_service 借阅服务
- 注册到 Nacos，namespace=material_dev，group=material_group

### 题目2：核心功能与中间件（70分）
- 教辅资料 CRUD + Redis 缓存同步
- Docker 部署中间件（MySQL、Nacos、Sentinel、Redis、MinIO）
- Gateway 路由配置
- 借阅记录创建（跨服务调用校验库存+扣减）
- 借阅详情查询（格式：借阅记录id - 资料名 - 借阅人 - 资料库存）

### 题目3：MinIO + Vue3 图片上传（10分）
- MinIO 实现图片上传
- Vue3 + Element Plus Upload 组件（el-upload）

## Redis 可视化查看指南

本项目使用 Redis 缓存教辅资料信息，推荐使用以下客户端进行可视化查看：

### 推荐工具
- **Another Redis Desktop Manager**（免费开源）：https://github.com/qishibo/AnotherRedisDesktopManager
- **Redis Insight**（官方免费）：https://redis.io/insight/
- **命令行方式**：`docker exec -it material-redis redis-cli`

### 连接信息
| 参数 | 值 |
|------|------|
| Host | localhost |
| Port | 6379 |
| 密码 | 无（未设置） |

### Redis 数据说明

| Key 格式 | 场景 | Value 示例 |
|-----------|------|------------|
| `material:{id}` | 新增/修改资料 | JSON 格式：`{"id":1,"materialName":"高等数学","materialSubject":"数学","stockCount":15,"materialImage":"/covers/math.svg"}` |
| `material:{id}` | 删除资料 | 格式化字符串：`已删除资料 -> id: 1, 名称: 高等数学, 科目: 数学, 库存: 15` |

### 操作步骤
1. 启动系统后，打开 Redis 客户端连接 `localhost:6379`
2. 在左侧 Key 列表中筛选 `material:*` 前缀
3. 新增/修改资料后，可看到对应 Key 的 JSON 值实时更新
4. 删除资料后，对应 Key 的值变为格式化的删除记录字符串
5. 命令行快速验证：
```bash
# 查看所有资料缓存 Key
docker exec material-redis redis-cli KEYS "material:*"

# 查看某条资料缓存内容
docker exec material-redis redis-cli GET "material:1"
```
