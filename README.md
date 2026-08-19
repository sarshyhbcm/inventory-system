# 进销存管理系统

> 基于 Vue3 + Spring Boot3 的进销存管理系统（通用权限系统学习版），覆盖权限管理、采购、销售、库存、客户、公告、数据看板与支付宝沙箱支付。

## 技术栈

| 端 | 技术 |
| --- | --- |
| 前端 | Vue 3 / TypeScript / Vite / Element Plus / Pinia / Vue Router / ECharts / Axios |
| 后端 | Spring Boot 3.2 / Java 17 / MyBatis-Plus / Spring Security + JWT / MySQL 8 / Druid |
| 支付 | 支付宝沙箱（电脑网站支付 + 异步通知） |

## 功能模块

- **系统管理**：用户、角色、菜单管理，按钮级权限（后端 `@PreAuthorize` + 前端 `v-permission`）
- **基础资料**：供应商管理、商品管理（图片上传）、客户管理
- **采购闭环**：采购申请 → 审批 → 采购订单 → 验货入库 → 采购退货（数量/金额双重校验）
- **销售闭环**：销售订单（原价/实际金额、支持折扣）→ 确认订单（库存校验）→ 支付宝沙箱收款 → 销售退货（审核 + 可退数量/金额校验）
- **公告管理**：公告增删改查、关键字搜索，首页展示最新公告
- **首页看板**：统计卡片、月度销售柱状图、热门商品、供应商销售额占比
- **安全机制**：Token 必用 + 方法级权限校验 + 全局异常处理

## 界面预览

> 📸 将截图放入 `docs/images/` 目录，按下面的文件名命名即可自动显示（建议宽度 1280px，PNG/JPG）。

![登录页](docs/images/login.png)

![首页看板](docs/images/dashboard.png)

![商品管理](docs/images/goods.png)

![销售订单](docs/images/sale-order.png)

![采购管理](docs/images/purchase.png)

![销售退货](docs/images/sale-return.png)

## 目录结构

```text
sys
├── sys-practice                 # 前端（Vue3 + Vite + Element Plus）
│   └── src
│       ├── views                # 页面（system/supplier/goods/purchase/sale/...）
│       ├── api                  # 接口封装
│       ├── stores               # Pinia 状态管理
│       ├── router               # 路由（登录守卫 + 动态菜单）
│       ├── components           # 通用组件（SysDialog、UploadImage 等）
│       └── http                 # Axios 封装（token 注入、统一错误处理）
├── sys-springboot               # 后端（Spring Boot 3）
│   ├── base-common              # 公共模块（统一返回、状态码）
│   └── base-web                 # 业务模块
│       └── src/main/java/cn/edu/nuc/web
│           ├── sys_user / sys_role / sys_menu   # 系统管理
│           ├── supplier / goods / consumer      # 基础资料
│           ├── purchase_apply / purchase_order / purchase_returning  # 采购
│           ├── sale_order / sale_return         # 销售
│           ├── sys_notice                       # 公告
│           ├── dashboard                        # 首页统计
│           └── pay                              # 支付宝沙箱支付
├── sql
│   └── inventory-system.sql     # 建库脚本（基础表 + 业务表 + 菜单数据一键导入）
└── docs/images                  # 界面截图目录（README 引用）
```

## 快速开始

### 环境要求

- JDK 17
- Maven 3.8+
- Node.js 18+（推荐 22）
- MySQL 8.0

### 1. 导入数据库

使用 Navicat / SQLark 等工具执行 [`sql/inventory-system.sql`](sql/inventory-system.sql)：

- 自动创建数据库 `inventory-system`（含基础权限表、9 张业务表、菜单数据、测试账号）
- 默认连接账号 `root/123456`，如需修改请编辑 `sys-springboot/base-web/src/main/resources/application-test.yml`

### 2. 启动后端

```bash
cd sys-springboot
mvn install -DskipTests
cd base-web
mvn spring-boot:run
```

后端启动在 `http://localhost:8089`。

### 3. 启动前端

```bash
cd sys-practice
npm install
npm run dev
```

前端访问 `http://localhost:8081`。

### 默认账号

| 账号 | 密码 | 说明 |
| --- | --- | --- |
| admin | 123456 | 超级管理员（拥有全部权限） |
| ls / ww / system | 123456 | 普通测试账号 |

## 支付宝沙箱支付说明

- 支付流程：录入销售订单 → 确认订单 → 点「收款」→ 跳转支付宝沙箱支付 → 异步通知更新订单支付状态
- **密钥不入仓库**：真实密钥保存在本地 `sys-springboot/base-web/src/main/resources/application-alipay-local.yml`（已加入 `.gitignore`），仓库中的 `application-test.yml` 仅保留占位符，通过 `spring.config.import` 加载本地文件
- **异步通知**：支付宝回调需要公网可访问地址，本地开发使用内网穿透（natapp），回调地址在 `application-test.yml` 的 `alipay.notifyUrl` 中配置

## 说明

本项目为学习项目，代码结构参考通用权限系统脚手架，业务模块按进销存场景完整实现，可作为前后端分离项目的入门与面试作品参考。
