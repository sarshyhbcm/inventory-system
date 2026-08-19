/*
 * 进销存管理系统 - 建库脚本
 * 数据库名：inventory-system（与后端 application-test.yml 保持一致）
 * 内容：基础权限表 + 9 张业务表 + 承运商表 + 基础用户/角色 + 全部菜单
 * 用法：mysql -uroot -p --default-character-set=utf8mb4 < jxc-system.sql
 */

CREATE DATABASE IF NOT EXISTS `inventory-system` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE `inventory-system`;

SET FOREIGN_KEY_CHECKS=0;

/* =========================================================
   一、系统基础表
   ========================================================= */

DROP TABLE IF EXISTS `sys_menu`;
CREATE TABLE `sys_menu` (
  `menu_id` int NOT NULL AUTO_INCREMENT COMMENT '菜单id',
  `parent_id` int DEFAULT NULL COMMENT '上级id',
  `title` varchar(36) COMMENT '菜单名称',
  `code` varchar(36) COMMENT '权限字段',
  `name` varchar(36) COMMENT '路由名称',
  `path` varchar(36) COMMENT '路由地址',
  `url` varchar(128) COMMENT '组件路径',
  `type` varchar(2) COMMENT '菜单类型 0:目录 1：菜单 2：按钮',
  `icon` varchar(36) COMMENT '菜单图标',
  `parent_name` varchar(36) COMMENT '上级菜单名称',
  `order_num` int DEFAULT NULL COMMENT '序号',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`menu_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='菜单表';

DROP TABLE IF EXISTS `sys_role`;
CREATE TABLE `sys_role` (
  `role_id` int NOT NULL AUTO_INCREMENT COMMENT '角色id',
  `role_name` varchar(36) COMMENT '角色名称',
  `type` varchar(4) COMMENT '类型',
  `remark` varchar(64) COMMENT '描述',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`role_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

DROP TABLE IF EXISTS `sys_role_menu`;
CREATE TABLE `sys_role_menu` (
  `role_menu_id` int NOT NULL AUTO_INCREMENT COMMENT '主键',
  `role_id` int DEFAULT NULL COMMENT '角色id',
  `menu_id` int DEFAULT NULL COMMENT '菜单id',
  PRIMARY KEY (`role_menu_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='角色菜单关联表';

DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user` (
  `user_id` int NOT NULL AUTO_INCREMENT COMMENT '用户id',
  `username` varchar(36) COMMENT '登录账户',
  `password` varchar(128) COMMENT '登录密码',
  `phone` varchar(18) COMMENT '电话',
  `email` varchar(36) COMMENT '邮箱',
  `sex` varchar(4) COMMENT '性别',
  `is_admin` varchar(2) COMMENT '是否是超级管理员 1：是 0：否',
  `is_account_non_expired` tinyint DEFAULT NULL COMMENT '账户是否过期 1未过期 0已过期',
  `is_account_non_locked` tinyint DEFAULT NULL COMMENT '帐户是否被锁定(1 未锁定，0已锁定)',
  `is_credentials_non_expired` tinyint DEFAULT NULL COMMENT '密码是否过期(1 未过期，0已过期)',
  `is_enabled` tinyint DEFAULT NULL COMMENT '帐户是否可用(1 可用，0 删除用户)',
  `nick_name` varchar(36) COMMENT '姓名',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

DROP TABLE IF EXISTS `sys_user_role`;
CREATE TABLE `sys_user_role` (
  `user_role_id` int NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id` int DEFAULT NULL COMMENT '用户id',
  `role_id` int DEFAULT NULL COMMENT '角色id',
  PRIMARY KEY (`user_role_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

/* =========================================================
   二、业务表
   ========================================================= */

DROP TABLE IF EXISTS `supplier`;
CREATE TABLE `supplier` (
  `supplier_id` int NOT NULL AUTO_INCREMENT COMMENT '供应商id',
  `supplier_name` varchar(128) COMMENT '供应商名称',
  `address` varchar(255) COMMENT '供应商地址',
  `link_user` varchar(36) COMMENT '联系人',
  `link_phone` varchar(18) COMMENT '联系电话',
  `email` varchar(36) COMMENT '邮箱',
  `postal_code` varchar(36) COMMENT '邮编',
  `status` varchar(2) DEFAULT '0' COMMENT '状态：0 启用 1 停用',
  `create_time` datetime COMMENT '创建时间',
  PRIMARY KEY (`supplier_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='供应商表';

DROP TABLE IF EXISTS `goods`;
CREATE TABLE `goods` (
  `goods_id` int NOT NULL AUTO_INCREMENT COMMENT '商品id',
  `goods_name` varchar(255) COMMENT '商品名称',
  `supplier_id` int COMMENT '供应商id',
  `place` varchar(255) COMMENT '产地',
  `goods_desc` varchar(255) COMMENT '商品描述',
  `sale_price` decimal(10,2) COMMENT '销售价格',
  `stock` int COMMENT '库存',
  `stock_warn` int COMMENT '库存预警值',
  `image` varchar(255) COMMENT '图片',
  `speci` varchar(255) COMMENT '规格',
  `status` varchar(2) COMMENT '0:在售 1:停售',
  `order_num` int COMMENT '序号',
  `goods_code` varchar(255) COMMENT '商品编码',
  PRIMARY KEY (`goods_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='商品表';

DROP TABLE IF EXISTS `purchase_apply`;
CREATE TABLE `purchase_apply` (
  `apply_id` int NOT NULL AUTO_INCREMENT COMMENT '主键',
  `supplier_id` int COMMENT '供应商id',
  `goods_id` int COMMENT '商品id',
  `purchase_price` decimal(10,2) COMMENT '采购价格',
  `purchase_count` int COMMENT '采购数量',
  `status` varchar(2) COMMENT '状态：0待审批 1已审批 2拒绝',
  `apply_desc` varchar(255) COMMENT '审批备注',
  `apply_time` datetime COMMENT '申请时间',
  `approve_time` datetime COMMENT '审批时间',
  `apply_user` varchar(36) COMMENT '申请人',
  `approve_user` varchar(36) COMMENT '审批人',
  PRIMARY KEY (`apply_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='采购申请表';

DROP TABLE IF EXISTS `purchase_order`;
CREATE TABLE `purchase_order` (
  `order_id` int NOT NULL AUTO_INCREMENT COMMENT '主键',
  `apply_id` int COMMENT '采购申请id',
  `supplier_id` int COMMENT '供应商id',
  `goods_id` int COMMENT '商品id',
  `purchase_price` decimal(10,2) COMMENT '采购价格',
  `purchase_count` int COMMENT '采购数量',
  `create_time` datetime COMMENT '生成时间',
  `status` varchar(2) DEFAULT '0' COMMENT '状态 0未入库 1已入库',
  `batch_num` varchar(64) COMMENT '批号',
  `purchase_user` varchar(36) COMMENT '入库验货人',
  PRIMARY KEY (`order_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='采购订单表';

DROP TABLE IF EXISTS `purchase_returning`;
CREATE TABLE `purchase_returning` (
  `return_id` int NOT NULL AUTO_INCREMENT COMMENT '主键',
  `supplier_id` int COMMENT '供应商id',
  `goods_id` int COMMENT '商品id',
  `return_price` decimal(10,2) COMMENT '退货金额',
  `return_count` int COMMENT '退货数量',
  `batch_num` varchar(64) COMMENT '产品批号',
  `create_time` datetime COMMENT '创建时间',
  `create_user` varchar(36) COMMENT '操作人',
  PRIMARY KEY (`return_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='采购退货信息表';

DROP TABLE IF EXISTS `sale_order`;
CREATE TABLE `sale_order` (
  `order_id` varchar(128) NOT NULL COMMENT '主键（雪花ID字符串）',
  `goods_id` int COMMENT '商品id',
  `sale_price` decimal(10,2) COMMENT '实际销售金额',
  `sale_count` int COMMENT '实际销售数量',
  `original_count` int COMMENT '原销售数量',
  `original_price` decimal(10,2) COMMENT '原销售金额',
  `discount` decimal(5,2) NOT NULL DEFAULT 1.00 COMMENT '折扣率(1=无折扣)',
  `create_time` datetime COMMENT '创建时间',
  `status` varchar(2) COMMENT '0待确定 1已确定',
  `pay_status` varchar(2) DEFAULT '0' COMMENT '支付状态 0未支付 1已支付 2已退款',
  `pay_trade_no` varchar(128) COMMENT '支付宝交易号',
  `pay_time` varchar(32) COMMENT '支付时间',
  `sale_user` int COMMENT '销售人',
  `supplier_id` int COMMENT '供应商id',
  PRIMARY KEY (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='销售订单';

DROP TABLE IF EXISTS `sale_return`;
CREATE TABLE `sale_return` (
  `return_id` varchar(128) NOT NULL COMMENT '主键（雪花ID字符串）',
  `goods_id` int COMMENT '商品id',
  `return_price` decimal(10,2) COMMENT '退货金额',
  `return_count` int COMMENT '退货数量',
  `create_time` datetime COMMENT '创建时间',
  `create_user` int COMMENT '退货人id',
  `description` varchar(255) COMMENT '退货备注',
  `status` varchar(2) COMMENT '审核状态 0待审核 1已审核 2拒绝',
  `apply_desc` varchar(255) COMMENT '审批备注',
  `apply_user` varchar(255) COMMENT '审批人',
  `order_id` varchar(128) COMMENT '关联销售订单id',
  PRIMARY KEY (`return_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='销售退货表';

DROP TABLE IF EXISTS `consumer`;
CREATE TABLE `consumer` (
  `consumer_id` int NOT NULL AUTO_INCREMENT COMMENT '客户id',
  `consumer_name` varchar(255) COMMENT '客户名称',
  `address` varchar(255) COMMENT '地址',
  `link_user` varchar(36) COMMENT '联系人',
  `link_phone` varchar(18) COMMENT '联系电话',
  `email` varchar(36) COMMENT '邮箱',
  `postal_code` varchar(36) COMMENT '邮编',
  `status` varchar(2) COMMENT '状态：0合作 1停止合作',
  `create_time` datetime COMMENT '创建时间',
  PRIMARY KEY (`consumer_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='客户表';

DROP TABLE IF EXISTS `sys_notice`;
CREATE TABLE `sys_notice` (
  `notice_id` int NOT NULL AUTO_INCREMENT COMMENT '主键',
  `title` varchar(255) COMMENT '标题',
  `notice_text` varchar(500) COMMENT '内容',
  `create_time` datetime COMMENT '创建时间',
  PRIMARY KEY (`notice_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='公告表';

DROP TABLE IF EXISTS `transportation`;
CREATE TABLE `transportation` (
  `transportation_id` int NOT NULL AUTO_INCREMENT COMMENT '承运商id',
  `name` varchar(128) COMMENT '承运商名称',
  `link_user` varchar(36) COMMENT '负责人',
  `link_phone` varchar(18) COMMENT '负责人电话',
  `address` varchar(255) COMMENT '地址',
  `status` varchar(2) COMMENT '状态：0合作 1停止',
  `create_time` datetime COMMENT '创建时间',
  PRIMARY KEY (`transportation_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='承运商表';

/* =========================================================
   三、基础数据：角色 / 用户 / 用户角色
   ========================================================= */

INSERT INTO `sys_role`(`role_id`,`role_name`,`type`,`remark`,`create_time`,`update_time`) VALUES
(11,'部门管理人员',null,'部门管理人员','2023-09-10 08:00:00','2023-09-11 15:55:15'),
(13,'系统管理员',null,'系统管理员','2023-09-10 08:00:00','2023-09-11 15:54:48');

INSERT INTO `sys_user`(`user_id`,`username`,`password`,`phone`,`email`,`sex`,`is_admin`,
  `is_account_non_expired`,`is_account_non_locked`,`is_credentials_non_expired`,`is_enabled`,`nick_name`,`create_time`,`update_time`) VALUES
(1,'admin','$2a$10$Pt7YBeFKdhsrhRfhGsvbfObXs.z5bD9bsnAuopRZXsLevt7DWlFhC','*************','*************','0','1',1,1,1,1,'张三266','2023-09-11 18:26:20','2023-09-12 21:31:31'),
(2,'ls','$2a$10$lOAe6oprp4CEL7FgPkEl7OFp0IEYJsl8lychh.QWNLKREzJMoIkly','*************','*************','0',null,1,1,1,1,'李四','2023-09-11 18:28:28','2023-09-27 19:21:22'),
(3,'ww','$2a$10$lOAe6oprp4CEL7FgPkEl7OFp0IEYJsl8lychh.QWNLKREzJMoIkly','*************','*************','0',null,1,1,1,1,'王五','2023-09-11 18:30:46',null),
(4,'system','$2a$10$lOAe6oprp4CEL7FgPkEl7OFp0IEYJsl8lychh.QWNLKREzJMoIkly','*************','*************','1',null,1,1,1,1,'张三1','2023-09-12 15:09:23','2023-09-12 21:24:47');

INSERT INTO `sys_user_role`(`user_id`,`role_id`) VALUES
(1,13),
(2,11),
(3,11),
(4,13),
(4,11);

/* =========================================================
   四、菜单数据
   基础菜单 1~20（系统管理）+ 业务菜单 21~57/381/451
   报表菜单 452~458 未实现页面，注释保留，需要时再放开
   ========================================================= */

INSERT INTO `sys_menu`(`menu_id`,`parent_id`,`title`,`code`,`name`,`path`,`url`,`type`,`icon`,`parent_name`,`order_num`,`create_time`,`update_time`) VALUES
(1,0,'系统管理','sys:manage','system','/system','','0','Setting','顶级菜单',1,'2023-09-14 09:46:23',null),
(2,1,'用户管理','sys:user:index','userList','/userList','views/system/User/UserList.vue','1','UserFilled','顶级菜单',2,'2023-09-14 09:48:59','2024-10-11 10:01:29'),
(3,1,'角色管理','sys:role:index','roleList','/roleList','views/system/Role/RoleList.vue','1','Wallet','系统管理',3,'2023-09-14 09:52:40',null),
(4,1,'菜单管理','sys:menu:index','menuList','/menuList','views/system/Menu/MenuList.vue','1','Menu','系统管理',4,'2023-09-14 09:53:55',null),
(8,2,'新增','sys:user:add','','','','2','','用户管理',21,'2023-09-14 09:58:43',null),
(11,2,'编辑','sys:user:edit','','','','2','','用户管理',22,'2023-09-15 16:42:54','2023-09-27 19:19:22'),
(12,2,'删除','sys:user:delete','','','','2','','用户管理',23,'2023-09-15 16:43:17',null),
(13,3,'新增','sys:role:add','','','','2','','角色管理',31,'2023-09-15 16:44:34',null),
(14,3,'编辑','sys:role:edit','','','','2','','角色管理',32,'2023-09-15 16:44:56',null),
(15,3,'删除','sys:role:delete','','','','2','','角色管理',33,'2023-09-15 16:45:17',null),
(16,4,'新增','sys:menu:add','','','','2','','菜单管理',41,'2023-09-15 16:45:46',null),
(17,4,'编辑','sys:menu:edit','','','','2','','菜单管理',42,'2023-09-15 16:46:08',null),
(18,4,'删除','sys:menu:delete','','','','2','','菜单管理',43,'2023-09-15 16:46:28',null),
(19,3,'分配权限','sys:role:assign','','','','2','','角色管理',34,'2023-09-27 19:17:40',null),
(20,2,'重置密码','sys:user:reset','','','','2','','用户管理',24,'2023-09-27 19:20:06',null),

-- 供应商管理
(21,0,'供应商管理','sys:supplierRoot','supplierRoot','/supplierRoot','','0','Aim','顶级菜单',3,'2025-04-12 17:22:31',null),
(22,21,'供应商管理','sys:supplier:index','supplier','/supplier','views/supplier/index.vue','1','Discount','供应商管理',31,'2025-04-12 17:29:21',null),
(23,22,'新增','sys:supplier:add','','','','2','','供应商管理',311,'2025-04-12 17:34:44',null),
(24,22,'编辑','sys:supplier:edit','','','','2','','供应商管理',312,'2025-04-12 17:37:19',null),
(25,22,'删除','sys:supplier:delete','','','','2','','供应商管理',313,'2025-04-12 17:37:45',null),

-- 商品管理
(26,0,'商品管理','sys:goodsRoot','goodsRoot','/goodsRoot','','0','View','顶级菜单',4,'2025-04-14 15:17:25',null),
(27,26,'商品列表','sys:goods:index','goods','/goods','views/goods/index.vue','1','MessageBox','商品管理',41,'2025-04-14 15:19:43',null),
(28,27,'新增','sys:goods:add','','','','2','','商品列表',411,'2025-04-14 15:21:38',null),
(29,27,'编辑','sys:goods:edit','','','','2','','商品列表',412,'2025-04-14 15:22:13',null),
(30,27,'删除','sys:goods:delete','','','','2','','商品列表',413,'2025-04-14 15:22:40',null),

-- 采购管理
(31,0,'采购管理','sys:purchaseRoot:index','purchaseRoot','/purchaseRoot','','0','Search','顶级菜单',5,'2025-04-15 17:00:34',null),
(32,31,'采购申请','sys:purchaseApply:index','purchaseApply','/purchaseApply','views/purchase_apply/index.vue','1','Edit','采购管理',51,'2025-04-15 17:01:34',null),
(33,32,'新增','sys:purchaseApply:add','','','','2','','采购申请',511,'2025-04-15 17:02:05',null),
(34,32,'编辑','sys:purchaseApply:edit','','','','2','','采购申请',512,'2025-04-15 17:02:28',null),
(35,32,'删除','sys:purchaseApply:delete','','','','2','','采购申请',513,'2025-04-15 17:02:47',null),
(36,32,'审批','sys:purchaseApply:apply','','','','2','','采购申请',414,'2025-04-16 11:52:06',null),
(37,31,'采购订单','sys:purchaseOrder:index','purchaseOrder','/purchaseOrder','views/purchase_order/index.vue','1','Promotion','采购管理',52,'2025-04-16 11:49:23',null),
(38,37,'验货入库','sys:purchaseOrder:into','','','','2','','采购订单',521,'2025-04-16 11:52:06',null),
(381,37,'退货','sys:purchaseOrder:return','','','','2','','采购订单',522,'2025-04-16 11:52:06',null),
(39,31,'采购退货','sys:purchaseReturning:index','purchaseReturning','/purchaseReturning','views/purchase_returning/index.vue','1','Discount','采购管理',43,'2025-04-19 09:21:19',null),

-- 销售管理
(40,0,'销售管理','sys:saleRoot','saleRoot','/saleRoot','','0','Setting','顶级菜单',5,'2025-04-21 13:31:20',null),
(41,40,'销售订单','sys:sale:index','sale','/sale','views/sale_order/index.vue','1','Edit','销售管理',51,'2025-04-21 13:32:42',null),
(42,41,'新增','sys:sale:add','','','','2','','销售订单',511,'2025-04-21 13:33:31',null),
(43,41,'编辑','sys:sale:edit','','','','2','','销售订单',512,'2025-04-21 13:34:10',null),
(44,41,'删除','sys:sale:delete','','','','2','','销售订单',513,'2025-04-21 13:34:33',null),
(45,41,'确认订单','sys:sale:confirm','','','','2','','销售订单',514,'2025-04-21 13:34:59',null),
(451,41,'退货','sys:sale:return','','','','2','','销售订单',515,'2025-04-21 13:34:59',null),
(52,40,'销售退货','sys:saleReturn:index','saleReturn','/saleReturnRoot','views/sale_return/index.vue','1','Edit','销售管理',52,'2025-04-21 17:03:30',null),

-- 客户管理
(46,0,'客户管理','sys:consumerRoot','consumerRoot','/consumerRoot','','0','Edit','顶级菜单',6,'2025-04-21 15:49:07',null),
(47,46,'客户列表','sys:consumer:index','consumer','/consumer','views/consumer/index.vue','1','Search','客户管理',41,'2025-04-21 15:50:05',null),
(48,47,'新增','sys:consumer:add','','','','2','','客户列表',611,'2025-04-21 15:50:30',null),
(51,47,'编辑','sys:consumer:edit','','','','2','','客户列表',612,'2025-04-21 16:16:47',null),
(50,47,'删除','sys:consumer:delete','','','','2','','客户列表',613,'2025-04-21 15:51:17',null),

-- 公告管理
(53,0,'公告管理','sys:noticeRoot','noticeRoot','/noticeRoot','','0','Setting','顶级菜单',7,'2025-04-22 14:30:06',null),
(54,53,'公告列表','sys:notice:index','notice','/notice','views/sys_notice/index.vue','1','Search','公告管理',71,'2025-04-22 14:31:02',null),
(55,54,'新增','sys:sysNotice:add','','','','2','','公告列表',711,'2025-04-22 14:31:29',null),
(56,54,'编辑','sys:sysNotice:edit','','','','2','','公告列表',712,'2025-04-22 14:32:08',null),
(57,54,'删除','sys:sysNotice:delete','','','','2','','公告列表',713,'2025-04-22 14:32:08',null);

-- 报表菜单（页面未实现，需要时放开）
-- INSERT INTO `sys_menu`(`menu_id`,`parent_id`,`title`,`code`,`name`,`path`,`url`,`type`,`icon`,`parent_name`,`order_num`) VALUES
-- (452,0,'报表管理','sys:reportRoot','reportRoot','/reportRoot','','0','Search','顶级菜单',8),
-- (453,452,'采购报表','sys:purchaseReport','purchaseReport','/purchaseReport','views/report_purchase/index.vue','1','Edit','报表管理',81),
-- (454,453,'导出','sys:purchaseReport:export','','','','2','','采购报表',811),
-- (455,452,'商品报表','sys:reportSale:index','reportSale','/reportSale','views/report_sale/index.vue','1','Edit','报表管理',82),
-- (456,455,'导出','sys:reportSale:export','','','','2','','商品报表',821),
-- (457,452,'业绩报表','sys:saleUser:index','saleUser','/saleUser','views/sale_user/index.vue','1','Search','报表管理',83),
-- (458,457,'导出','sys:saleUser:export','','','','2','','业绩报表',831);

/* =========================================================
   五、角色-菜单分配
   权限已放开：接口不校验权限码；这里主要影响"普通账号侧边栏菜单显示"。
   角色13（系统管理员）分配全部菜单；admin 超管自动全显。
   ========================================================= */

INSERT INTO `sys_role_menu`(`role_id`,`menu_id`) VALUES
(13,1),(13,2),(13,3),(13,4),(13,8),(13,11),(13,12),(13,13),(13,14),(13,15),(13,16),(13,17),(13,18),(13,19),(13,20),
(13,21),(13,22),(13,23),(13,24),(13,25),
(13,26),(13,27),(13,28),(13,29),(13,30),
(13,31),(13,32),(13,33),(13,34),(13,35),(13,36),
(13,37),(13,38),(13,381),
(13,39),
(13,40),(13,41),(13,42),(13,43),(13,44),(13,45),(13,451),(13,52),
(13,46),(13,47),(13,48),(13,51),(13,50),
(13,53),(13,54),(13,55),(13,56),(13,57),
(11,1),(11,2),(11,3),(11,4),(11,8),(11,11),(11,12),(11,13),(11,14),(11,15),(11,16),(11,17),(11,18),(11,19),(11,20);

SET FOREIGN_KEY_CHECKS=1;
