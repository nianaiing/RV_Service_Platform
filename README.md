# 房车服务平台（RV Service Platform）

**说明**：本 README 由 Codex辅助生成。  

一个面向房车租赁场景的前后端分离 Web 平台，提供**房车发布与租赁、在线下单、扫码支付（模拟）、租户与车主即时沟通、停车场推荐与评价、平台运营管理**等完整业务闭环。

系统包含三端角色，均通过同一套 Web 入口登录：

- 🚐 **租户端（Tenant）**：浏览/筛选房车、下单租赁、扫码支付、管理订单、与车主沟通、查看停车场推荐与评价
- 🚙 **车主端（Owner）**：发布与管理房车、处理租赁订单、与租户沟通、发布停车场信息
- 🛠️ **管理端（Admin）**：车辆审核与管理、租户/车主账号管理、订单管理、停车场审核、聊天会话监管、数据概览

## 技术栈

| 端 | 技术 |
| --- | --- |
| 前端 | Vue 2、Vue Router、Vuex、Element UI、Axios、qrcodejs2（Vue CLI 4） |
| 后端 | Java 17、Spring Boot 2.6.3、MyBatis、Lombok |
| 数据库 | MySQL 8.x |
| 构建 | Maven（含 mvnw wrapper）、npm |

## 项目结构

```text
RV_Service_Platform
├── assets/                          # 静态资源（样式等）
├── mysql/
│   └── RV_Service_Platform.sql      # 数据库建表脚本 + 演示数据
├── RV_Service_Platform_client/      # 前端（Vue 2）
│   └── src/
│       ├── views/                   # 页面：Tenant / Owner / Admin / login / register
│       ├── components/              # 公共组件（支付弹窗、日期选择等）
│       ├── router/                  # 路由与登录守卫、角色鉴权
│       ├── store/                   # Vuex
│       └── plugins/                 # axios / element-ui 插件
└── RV_Service_Platform_server/      # 后端（Spring Boot）
    └── src/main/
        ├── java/com/auggie/rv_platform/
        │   ├── controller/          # 接口层
        │   ├── service/             # 业务层
        │   ├── mapper/              # MyBatis 接口
        │   ├── entity/              # 实体类
        │   └── config/              # 跨域、静态资源配置
        └── resources/
            ├── application.yml      # 端口 / 数据源 / 上传配置
            └── mapper/              # MyBatis XML
```

## 功能模块

### 租户端
- 注册 / 登录（按角色区分入口）
- 房车浏览与多条件筛选（品牌、车型、价格等）
- 在线租赁下单（选择租期、取还车地点），生成订单号与金额
- 扫码支付（二维码模拟）与订单状态流转
- 与车主在线会话沟通（售前咨询 / 订单沟通）
- 停车场推荐浏览与评价

### 车主端
- 发布房车，提交平台审核
- 车辆管理（编辑、上下架、图片上传）
- 订单管理（确认、完成、退款等）
- 与租户在线沟通
- 发布停车场信息（待平台审核）

### 管理端
- 首页数据概览（车辆、租户、车主、订单等统计）
- 车辆审核与车辆管理
- 租户 / 车主账号管理
- 订单全流程管理
- 停车场审核与管理
- 聊天会话管理

## 快速开始

### 环境要求
- JDK 17+
- Maven 3.x（或使用项目自带的 `mvnw`）
- Node.js（建议 12+）
- MySQL 8.x

### 1. 初始化数据库

```sql
CREATE DATABASE rv_service_platform DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

导入建表脚本：

```text
mysql -uroot -p rv_service_platform < mysql/RV_Service_Platform.sql
```

也可以在 Navicat 等客户端中直接执行 `mysql/RV_Service_Platform.sql`，脚本包含表结构与演示数据。

### 2. 启动后端

修改 `RV_Service_Platform_server/src/main/resources/application.yml` 中的数据库账号密码与文件上传目录（`file.upload-dir`）。

```bash
cd RV_Service_Platform_server
mvn spring-boot:run
# 或 ./mvnw spring-boot:run
```

后端默认运行在 `http://localhost:10086`。

### 3. 启动前端

```bash
cd RV_Service_Platform_client
npm install
npm run serve
```

前端默认运行在 `http://localhost:8080`，开发服务器已配置代理，将 `/api` 与 `/uploads` 转发到后端 10086 端口。

生产构建：

```bash
npm run build
```

## 默认账号（来自演示数据）

| 角色 | 账号 | 密码 |
| --- | --- | --- |
| 管理员 | admin | admin123 |
| 车主 | chezhu | 123456 |
| 租户 | testzuhu | 123456 |
| 车主 | testchezhu | 123456 |

## 数据库表

- `users`：用户（租户 / 车主 / 管理员）
- `vehicles`、`vehicle_images`：房车信息与图片
- `orders`：租赁订单
- `payments`：支付记录
- `chat_sessions`、`messages`：会话与聊天消息
- `parking_lots`、`parking_images`、`parking_reviews`：停车场信息、图片与评价

## 注意事项

- **支付为模拟实现**：前端通过 qrcodejs2 生成收款二维码，点击“已支付”完成流程，未对接真实支付网关。
- **登录状态**基于 `sessionStorage` 保存，刷新或关闭标签页后需重新登录。
- **上传目录**默认硬编码在 `application.yml`（`file.upload-dir`），部署到其他机器时请修改为本地实际路径。
- 演示数据中的密码为明文存储，仅用于本地开发与演示，生产环境请接入加密与更完善的认证方案。

## 测试文件

| 文件 | 工具 | 说明 |
| --- | --- | --- |
| `RV_管理系统.jmx` | JMeter | 系统主要业务流程的自动化测试脚本 |
| `login_flow.py` | Selenium | 登录流程的自动化测试脚本 |
