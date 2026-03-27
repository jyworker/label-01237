# 书店教辅资料借阅管理系统 - 项目设计文档

## 1. 系统架构

```mermaid
flowchart TD
    Client[Vue3 前端] -->|HTTP| Gateway[Spring Cloud Gateway :9000]
    Gateway -->|路由转发| MS[material_service :8001]
    Gateway -->|路由转发| MBS[material_borrow_service :8002]
    MBS -->|OpenFeign| MS
    MS -->|读写| MySQL[(MySQL 8.0)]
    MBS -->|读写| MySQL
    MS -->|缓存| Redis[(Redis)]
    MS -->|文件存储| MinIO[(MinIO)]
    MS -->|注册/配置| Nacos[Nacos Server]
    MBS -->|注册/配置| Nacos
    Gateway -->|注册/配置| Nacos
    MS -->|限流熔断| Sentinel[Sentinel Dashboard]
    MBS -->|限流熔断| Sentinel
```

## 2. ER 图

```mermaid
erDiagram
    tb_teaching_material {
        int id PK "主键自增"
        varchar material_name "资料名称"
        varchar material_subject "资料科目"
        int stock_count "库存数量"
        varchar material_image "资料图片"
    }
    tb_material_borrow {
        int id PK "主键自增"
        int material_id FK "资料id"
        varchar borrower "借阅人姓名"
        date borrow_date "借阅日期"
    }
    tb_teaching_material ||--o{ tb_material_borrow : "被借阅"
```

## 3. 接口清单

### MaterialController (material_service :8001)
| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /material/add | 新增教辅资料 |
| DELETE | /material/delete/{id} | 删除教辅资料 |
| PUT | /material/update | 修改教辅资料 |
| GET | /material/get/{id} | 根据ID查询资料 |
| GET | /material/list | 查询所有资料 |

### UploadController (material_service :8001)
| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /upload/image | 上传图片到MinIO |

### BorrowController (material_borrow_service :8002)
| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /borrow/create | 创建借阅记录 |
| GET | /borrow/detail/{id} | 查询借阅详情 |
| GET | /borrow/list | 查询所有借阅记录 |

## 4. UI/UX 规范
- 主色调: #409EFF (Element Plus Blue)
- UI 框架: Element Plus + @element-plus/icons-vue
- 字体: -apple-system, BlinkMacSystemFont, 'Segoe UI'
- 卡片圆角: 8px
- 间距基准: 8px / 16px / 24px
- 背景色: #f0f2f5
