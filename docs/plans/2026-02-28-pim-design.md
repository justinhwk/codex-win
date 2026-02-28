# PIM 产品管理系统设计文档

> 版本：1.0
> 日期：2026-02-28
> 状态：待评审

---

## 目录

1. [项目概述](#1-项目概述)
2. [需求汇总](#2-需求汇总)
3. [系统架构](#3-系统架构)
4. [数据库设计](#4-数据库设计)
5. [API接口设计](#5-api接口设计)
6. [前端设计](#6-前端设计)
7. [后端设计](#7-后端设计)
8. [部署设计](#8-部署设计)
9. [迭代计划](#9-迭代计划)
10. [附录](#10-附录)

---

## 1. 项目概述

### 1.1 项目背景

设计一个产品信息管理系统（PIM），用于管理企业产品信息并发布到多个销售渠道。参考Magento的产品管理模块设计，支持灵活的产品属性、多语言、多币种、工作流审批等功能。

### 1.2 核心目标

- 统一管理产品信息，支持多渠道发布
- 灵活的产品属性体系（EAV + JSON存储）
- 完整的多语言、多币种、区域定价支持
- 可配置的工作流审批
- 高效的全文搜索能力

### 1.3 技术栈

| 层次 | 技术 | 版本 |
|------|------|------|
| 后端框架 | Spring Boot | 3.4.x |
| ORM | MyBatis-Plus | 3.5.x |
| 数据库 | MySQL | 8.0 |
| 缓存 | Redis | 7.x |
| 搜索 | Elasticsearch | 8.x |
| 认证 | Sa-Token | 1.39.x |
| 前端框架 | Vue | 3.5.x |
| UI组件 | Element Plus | 2.x |
| 构建工具 | Vite | 6.x |

---

## 2. 需求汇总

### 2.1 功能需求

| 维度 | 需求 |
|------|------|
| 使用场景 | 多渠道产品信息发布 |
| 部署规模 | 弹性扩展架构，暂单租户，预留多租户能力 |
| 多语言 | 产品所有文本字段 + 管理界面完整多语言 |
| 多币种 | 区域定价，支持手动定价 |
| 产品类型 | 简单产品、可配置产品、组合产品、虚拟产品 |
| 属性模型 | 动态属性 + 分类继承，JSON存储 |
| 渠道对接 | API输出 |
| 权限控制 | 数据级（菜单+操作+数据范围） |
| 操作日志 | 字段级变更追踪 |
| 工作流 | 可配置多级审批流程 |
| 分类体系 | 多分类 + 多树 |
| 生命周期 | 草稿→待审核→已发布→已下架 |
| 搜索 | ES多条件筛选 + 聚合统计 |
| 数据导入 | API + 文件导入 |

### 2.2 非功能需求

| 维度 | 需求 |
|------|------|
| 性能 | 单机部署，响应时间1秒内 |
| 可用性 | 数据每日备份 |
| 扩展性 | 架构预留扩展能力 |

---

## 3. 系统架构

### 3.1 整体架构图

```
┌────────────────────────────────────────────────────────────────┐
│                        前端层 (Vue 3)                           │
│                   Vue 3 + Element Plus + Pinia                 │
└────────────────────────────────────────────────────────────────┘
                              │ HTTPS / REST API
┌────────────────────────────────────────────────────────────────┐
│                        应用层 (Spring Boot)                     │
│  ┌──────────────────────────────────────────────────────────┐  │
│  │                     Controller 层                         │  │
│  └──────────────────────────────────────────────────────────┘  │
│                              ↓                                  │
│  ┌──────────────────────────────────────────────────────────┐  │
│  │                      Service 层                           │  │
│  └──────────────────────────────────────────────────────────┘  │
│                              ↓                                  │
│  ┌──────────────────────────────────────────────────────────┐  │
│  │                     Repository 层                         │  │
│  └──────────────────────────────────────────────────────────┘  │
└────────────────────────────────────────────────────────────────┘
                              │
┌────────────────────────────────────────────────────────────────┐
│                        数据层                                   │
│  ┌────────────┐  ┌────────────┐  ┌────────────────────────┐   │
│  │   MySQL    │  │   Redis    │  │    Elasticsearch       │   │
│  │  主数据存储 │  │ 缓存+会话  │  │      搜索索引          │   │
│  └────────────┘  └────────────┘  └────────────────────────┘   │
└────────────────────────────────────────────────────────────────┘
```

### 3.2 模块划分

```
pim-server/
├── pim-common/           # 公共模块：配置、异常、工具类
├── pim-system/           # 系统管理：用户、角色、权限、字典
├── pim-i18n/             # 国际化：语言、币种、翻译
├── pim-product/          # 产品管理：产品、分类、属性、价格
├── pim-workflow/         # 工作流：流程定义、审批
├── pim-channel/          # 渠道：API输出、渠道管理
├── pim-import/           # 导入导出：Excel处理
└── pim-admin/            # 启动模块
```

---

## 4. 数据库设计

### 4.1 命名规范

- 表前缀：`pim_`
- 主键：`id` (BIGINT AUTO_INCREMENT)
- 软删除：`deleted` (TINYINT)
- 时间戳：`created_at`, `updated_at`

### 4.2 系统模块

#### 用户表
```sql
CREATE TABLE pim_user (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    username        VARCHAR(50) NOT NULL UNIQUE,
    password        VARCHAR(100) NOT NULL,
    real_name       VARCHAR(50),
    email           VARCHAR(100),
    phone           VARCHAR(20),
    avatar          VARCHAR(255),
    status          TINYINT DEFAULT 1,
    dept_id         BIGINT,
    last_login_at   DATETIME,
    last_login_ip   VARCHAR(50),
    created_at      DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted         TINYINT DEFAULT 0
);
```

#### 部门表
```sql
CREATE TABLE pim_dept (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    parent_id       BIGINT DEFAULT 0,
    name            VARCHAR(50) NOT NULL,
    full_path       VARCHAR(255),
    leader_id       BIGINT,
    sort            INT DEFAULT 0,
    status          TINYINT DEFAULT 1,
    created_at      DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted         TINYINT DEFAULT 0
);
```

#### 角色表
```sql
CREATE TABLE pim_role (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    code            VARCHAR(50) NOT NULL UNIQUE,
    name            VARCHAR(50) NOT NULL,
    data_scope      TINYINT DEFAULT 1 COMMENT '1-全部 2-本部门 3-本部门及以下 4-仅本人 5-自定义',
    status          TINYINT DEFAULT 1,
    remark          VARCHAR(500),
    created_at      DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted         TINYINT DEFAULT 0
);
```

#### 用户角色关联表
```sql
CREATE TABLE pim_user_role (
    user_id         BIGINT NOT NULL,
    role_id         BIGINT NOT NULL,
    PRIMARY KEY (user_id, role_id)
);
```

#### 菜单表
```sql
CREATE TABLE pim_menu (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    parent_id       BIGINT DEFAULT 0,
    type            TINYINT COMMENT '1-目录 2-菜单 3-按钮',
    name            VARCHAR(50) NOT NULL,
    code            VARCHAR(100),
    path            VARCHAR(200),
    component       VARCHAR(200),
    icon            VARCHAR(50),
    sort            INT DEFAULT 0,
    visible         TINYINT DEFAULT 1,
    status          TINYINT DEFAULT 1,
    created_at      DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted         TINYINT DEFAULT 0
);
```

#### 角色菜单关联表
```sql
CREATE TABLE pim_role_menu (
    role_id         BIGINT NOT NULL,
    menu_id         BIGINT NOT NULL,
    PRIMARY KEY (role_id, menu_id)
);
```

#### 角色数据权限表
```sql
CREATE TABLE pim_role_data_scope (
    role_id         BIGINT NOT NULL,
    dept_id         BIGINT NOT NULL,
    PRIMARY KEY (role_id, dept_id)
);
```

#### 数据字典类型表
```sql
CREATE TABLE pim_dict_type (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    code            VARCHAR(50) NOT NULL UNIQUE,
    name            VARCHAR(100) NOT NULL,
    status          TINYINT DEFAULT 1,
    remark          VARCHAR(500),
    created_at      DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted         TINYINT DEFAULT 0
);
```

#### 数据字典数据表
```sql
CREATE TABLE pim_dict_data (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    type_code       VARCHAR(50) NOT NULL,
    label           VARCHAR(100) NOT NULL,
    value           VARCHAR(100) NOT NULL,
    sort            INT DEFAULT 0,
    status          TINYINT DEFAULT 1,
    remark          VARCHAR(500),
    created_at      DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted         TINYINT DEFAULT 0,
    UNIQUE KEY uk_type_value (type_code, value)
);
```

### 4.3 国际化模块

#### 语言表
```sql
CREATE TABLE pim_language (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    code            VARCHAR(10) NOT NULL UNIQUE COMMENT 'zh-CN, en-US',
    name            VARCHAR(50) NOT NULL,
    native_name     VARCHAR(50),
    icon            VARCHAR(255),
    is_default      TINYINT DEFAULT 0,
    status          TINYINT DEFAULT 1,
    sort            INT DEFAULT 0
);
```

#### 币种表
```sql
CREATE TABLE pim_currency (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    code            VARCHAR(10) NOT NULL UNIQUE COMMENT 'CNY, USD',
    name            VARCHAR(50) NOT NULL,
    symbol          VARCHAR(10),
    exchange_rate   DECIMAL(18,6),
    is_base         TINYINT DEFAULT 0,
    status          TINYINT DEFAULT 1
);
```

#### 区域表
```sql
CREATE TABLE pim_region (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    code            VARCHAR(20) NOT NULL UNIQUE COMMENT 'CN, US, EU',
    name            VARCHAR(100) NOT NULL,
    currency_id     BIGINT,
    status          TINYINT DEFAULT 1
);
```

#### 翻译表
```sql
CREATE TABLE pim_translation (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    module          VARCHAR(50) NOT NULL,
    key             VARCHAR(200) NOT NULL,
    lang_code       VARCHAR(10) NOT NULL,
    value           VARCHAR(1000) NOT NULL,
    UNIQUE KEY uk_module_key_lang (module, key, lang_code)
);
```

### 4.4 产品模块

#### 分类树表
```sql
CREATE TABLE pim_category_tree (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    code            VARCHAR(50) NOT NULL UNIQUE,
    name            VARCHAR(100) NOT NULL,
    description     VARCHAR(500),
    is_default      TINYINT DEFAULT 0,
    status          TINYINT DEFAULT 1,
    sort            INT DEFAULT 0,
    created_at      DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted         TINYINT DEFAULT 0
);
```

#### 分类节点表
```sql
CREATE TABLE pim_category (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    tree_id         BIGINT NOT NULL,
    parent_id       BIGINT DEFAULT 0,
    name            VARCHAR(100) NOT NULL,
    full_path       VARCHAR(255),
    level           INT DEFAULT 1,
    sort            INT DEFAULT 0,
    icon            VARCHAR(255),
    status          TINYINT DEFAULT 1,
    created_at      DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted         TINYINT DEFAULT 0,
    INDEX idx_tree_id (tree_id)
);
```

#### 产品分类关联表
```sql
CREATE TABLE pim_product_category (
    product_id      BIGINT NOT NULL,
    category_id     BIGINT NOT NULL,
    tree_id         BIGINT NOT NULL,
    is_primary      TINYINT DEFAULT 0,
    PRIMARY KEY (product_id, category_id)
);
```

#### 属性组表
```sql
CREATE TABLE pim_attribute_group (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    code            VARCHAR(50) NOT NULL UNIQUE,
    name            VARCHAR(100) NOT NULL,
    sort            INT DEFAULT 0,
    created_at      DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted         TINYINT DEFAULT 0
);
```

#### 属性定义表
```sql
CREATE TABLE pim_attribute (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    code            VARCHAR(50) NOT NULL UNIQUE,
    name            VARCHAR(100) NOT NULL,
    group_id        BIGINT,
    type            VARCHAR(20) NOT NULL COMMENT 'TEXT/NUMBER/SELECT/MULTI_SELECT/DATE/BOOLEAN',
    is_required     TINYINT DEFAULT 0,
    is_unique       TINYINT DEFAULT 0,
    is_filterable   TINYINT DEFAULT 0,
    is_searchable   TINYINT DEFAULT 0,
    is_i18n         TINYINT DEFAULT 1,
    sort            INT DEFAULT 0,
    options         JSON COMMENT '选项值',
    validation      JSON COMMENT '校验规则',
    created_at      DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted         TINYINT DEFAULT 0
);
```

#### 属性多语言表
```sql
CREATE TABLE pim_attribute_i18n (
    attribute_id    BIGINT NOT NULL,
    lang_code       VARCHAR(10) NOT NULL,
    name            VARCHAR(100) NOT NULL,
    options         JSON,
    PRIMARY KEY (attribute_id, lang_code)
);
```

#### 分类属性关联表
```sql
CREATE TABLE pim_category_attribute (
    category_id     BIGINT NOT NULL,
    attribute_id    BIGINT NOT NULL,
    is_required     TINYINT DEFAULT 0,
    sort            INT DEFAULT 0,
    PRIMARY KEY (category_id, attribute_id)
);
```

#### 产品主表
```sql
CREATE TABLE pim_product (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    sku             VARCHAR(100) NOT NULL UNIQUE,
    type            VARCHAR(20) NOT NULL COMMENT 'SIMPLE/CONFIGURABLE/BUNDLE/VIRTUAL',
    parent_id       BIGINT DEFAULT NULL,
    status          VARCHAR(20) DEFAULT 'DRAFT' COMMENT 'DRAFT/PENDING/PUBLISHED/OFFLINE',
    attributes      JSON COMMENT '非多语言属性',
    attributes_i18n JSON COMMENT '多语言属性',
    created_by      BIGINT,
    created_at      DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_by      BIGINT,
    updated_at      DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    published_at    DATETIME,
    deleted         TINYINT DEFAULT 0,
    INDEX idx_type (type),
    INDEX idx_status (status),
    INDEX idx_parent_id (parent_id)
);
```

#### 产品图片表
```sql
CREATE TABLE pim_product_image (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    product_id      BIGINT NOT NULL,
    url             VARCHAR(500) NOT NULL,
    type            VARCHAR(20) DEFAULT 'IMAGE',
    sort            INT DEFAULT 0,
    is_main         TINYINT DEFAULT 0,
    created_at      DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_product_id (product_id)
);
```

#### 可配置产品属性表
```sql
CREATE TABLE pim_configurable_attribute (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    product_id      BIGINT NOT NULL,
    attribute_id    BIGINT NOT NULL,
    position        INT DEFAULT 0,
    PRIMARY KEY (product_id, attribute_id)
);
```

#### 组合产品子项表
```sql
CREATE TABLE pim_bundle_item (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    bundle_id       BIGINT NOT NULL,
    product_id      BIGINT NOT NULL,
    quantity        DECIMAL(10,2) DEFAULT 1,
    sort            INT DEFAULT 0,
    INDEX idx_bundle_id (bundle_id)
);
```

#### 产品库存表
```sql
CREATE TABLE pim_product_inventory (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    product_id      BIGINT NOT NULL UNIQUE,
    qty             DECIMAL(12,2) DEFAULT 0,
    qty_reserved    DECIMAL(12,2) DEFAULT 0,
    is_in_stock     TINYINT DEFAULT 1,
    low_stock_threshold INT DEFAULT 10,
    updated_at      DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
```

#### 产品价格表
```sql
CREATE TABLE pim_product_price (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    product_id      BIGINT NOT NULL,
    region_id       BIGINT NOT NULL,
    currency_id     BIGINT NOT NULL,
    price           DECIMAL(18,2) NOT NULL,
    original_price  DECIMAL(18,2),
    cost_price      DECIMAL(18,2),
    min_qty         INT DEFAULT 1,
    max_qty         INT,
    effective_from  DATETIME,
    effective_to    DATETIME,
    created_at      DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_product_region_currency (product_id, region_id, currency_id),
    INDEX idx_product_id (product_id)
);
```

### 4.5 工作流模块

#### 流程定义表
```sql
CREATE TABLE pim_workflow_definition (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    code            VARCHAR(50) NOT NULL UNIQUE,
    name            VARCHAR(100) NOT NULL,
    description     VARCHAR(500),
    biz_type        VARCHAR(50) NOT NULL,
    version         INT DEFAULT 1,
    is_active       TINYINT DEFAULT 1,
    created_at      DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted         TINYINT DEFAULT 0
);
```

#### 流程节点表
```sql
CREATE TABLE pim_workflow_node (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    definition_id   BIGINT NOT NULL,
    code            VARCHAR(50) NOT NULL,
    name            VARCHAR(100) NOT NULL,
    type            VARCHAR(20) NOT NULL COMMENT 'START/END/APPROVAL/CONDITION',
    approver_type   VARCHAR(20),
    approver_ids    JSON,
    approve_mode    VARCHAR(20),
    conditions      JSON,
    next_nodes      JSON,
    sort            INT DEFAULT 0,
    created_at      DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_definition_id (definition_id)
);
```

#### 流程实例表
```sql
CREATE TABLE pim_workflow_instance (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    definition_id   BIGINT NOT NULL,
    definition_version INT NOT NULL,
    biz_type        VARCHAR(50) NOT NULL,
    biz_id          BIGINT NOT NULL,
    biz_no          VARCHAR(100),
    title           VARCHAR(200),
    status          VARCHAR(20) DEFAULT 'RUNNING',
    applicant_id    BIGINT NOT NULL,
    current_node    VARCHAR(50),
    created_at      DATETIME DEFAULT CURRENT_TIMESTAMP,
    completed_at    DATETIME,
    INDEX idx_biz (biz_type, biz_id),
    INDEX idx_applicant_id (applicant_id),
    INDEX idx_status (status)
);
```

#### 审批任务表
```sql
CREATE TABLE pim_workflow_task (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    instance_id     BIGINT NOT NULL,
    node_id         BIGINT NOT NULL,
    node_code       VARCHAR(50) NOT NULL,
    task_name       VARCHAR(100) NOT NULL,
    assignee_id     BIGINT,
    assignee_type   VARCHAR(20),
    status          VARCHAR(20) DEFAULT 'PENDING',
    result          VARCHAR(20),
    comment         VARCHAR(500),
    due_at          DATETIME,
    created_at      DATETIME DEFAULT CURRENT_TIMESTAMP,
    completed_at    DATETIME,
    INDEX idx_instance_id (instance_id),
    INDEX idx_assignee_id (assignee_id),
    INDEX idx_status (status)
);
```

#### 任务转办记录表
```sql
CREATE TABLE pim_workflow_task_transfer (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    task_id         BIGINT NOT NULL,
    from_user_id    BIGINT NOT NULL,
    to_user_id      BIGINT NOT NULL,
    reason          VARCHAR(500),
    created_at      DATETIME DEFAULT CURRENT_TIMESTAMP
);
```

#### 产品操作记录表
```sql
CREATE TABLE pim_product_operation (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    product_id      BIGINT NOT NULL,
    operation       VARCHAR(50) NOT NULL,
    from_status     VARCHAR(20),
    to_status       VARCHAR(20),
    workflow_instance_id BIGINT,
    operator_id     BIGINT NOT NULL,
    operator_name   VARCHAR(50),
    comment         VARCHAR(500),
    snapshot        JSON,
    created_at      DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_product_id (product_id)
);
```

### 4.6 渠道模块

#### 渠道配置表
```sql
CREATE TABLE pim_channel (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    code            VARCHAR(50) NOT NULL UNIQUE,
    name            VARCHAR(100) NOT NULL,
    description     VARCHAR(500),
    auth_type       VARCHAR(20) NOT NULL,
    auth_config     JSON,
    permissions     JSON,
    rate_limit      INT DEFAULT 1000,
    status          TINYINT DEFAULT 1,
    expired_at      DATETIME,
    created_at      DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted         TINYINT DEFAULT 0
);
```

#### API日志表
```sql
CREATE TABLE pim_api_log (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    channel_id      BIGINT,
    channel_code    VARCHAR(50),
    request_id      VARCHAR(50),
    api_path        VARCHAR(200),
    method          VARCHAR(10),
    params          TEXT,
    response_code   INT,
    duration        INT,
    ip              VARCHAR(50),
    created_at      DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_channel_id (channel_id),
    INDEX idx_created_at (created_at)
);
```

### 4.7 导入导出模块

#### 导入任务表
```sql
CREATE TABLE pim_import_task (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    type            VARCHAR(50) NOT NULL,
    file_name       VARCHAR(200) NOT NULL,
    file_path       VARCHAR(500) NOT NULL,
    file_size       BIGINT,
    total_rows      INT,
    success_rows    INT DEFAULT 0,
    fail_rows       INT DEFAULT 0,
    status          VARCHAR(20) DEFAULT 'PENDING',
    result_file     VARCHAR(500),
    options         JSON,
    created_by      BIGINT,
    created_at      DATETIME DEFAULT CURRENT_TIMESTAMP,
    completed_at    DATETIME,
    INDEX idx_status (status),
    INDEX idx_created_by (created_by)
);
```

#### 导出任务表
```sql
CREATE TABLE pim_export_task (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    type            VARCHAR(50) NOT NULL,
    file_name       VARCHAR(200) NOT NULL,
    file_path       VARCHAR(500),
    file_size       BIGINT,
    total_rows      INT,
    status          VARCHAR(20) DEFAULT 'PENDING',
    filters         JSON,
    fields          JSON,
    created_by      BIGINT,
    created_at      DATETIME DEFAULT CURRENT_TIMESTAMP,
    completed_at    DATETIME,
    INDEX idx_status (status),
    INDEX idx_created_by (created_by)
);
```

#### 导入模板表
```sql
CREATE TABLE pim_import_template (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    code            VARCHAR(50) NOT NULL UNIQUE,
    name            VARCHAR(100) NOT NULL,
    type            VARCHAR(50) NOT NULL,
    columns         JSON,
    is_default      TINYINT DEFAULT 0,
    created_at      DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted         TINYINT DEFAULT 0
);
```

### 4.8 日志模块

#### 操作日志表
```sql
CREATE TABLE pim_operation_log (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    trace_id        VARCHAR(50),
    user_id         BIGINT NOT NULL,
    username        VARCHAR(50),
    module          VARCHAR(50),
    operation       VARCHAR(50),
    method          VARCHAR(200),
    request_url     VARCHAR(255),
    request_method  VARCHAR(10),
    request_params  TEXT,
    response_result TEXT,
    ip              VARCHAR(50),
    user_agent      VARCHAR(500),
    duration        INT,
    status          TINYINT,
    error_msg       TEXT,
    created_at      DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id),
    INDEX idx_created_at (created_at)
);
```

#### 数据变更日志表
```sql
CREATE TABLE pim_data_change_log (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    trace_id        VARCHAR(50),
    table_name      VARCHAR(50) NOT NULL,
    record_id       BIGINT NOT NULL,
    operation_type  VARCHAR(10) NOT NULL,
    field_name      VARCHAR(50) NOT NULL,
    old_value       TEXT,
    new_value       TEXT,
    operator_id     BIGINT,
    operator_name   VARCHAR(50),
    created_at      DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_table_record (table_name, record_id),
    INDEX idx_created_at (created_at)
);
```

---

## 5. API接口设计

### 5.1 设计规范

```
基础路径: /api/v1
认证方式: Bearer Token (JWT)
请求格式: application/json
响应格式: application/json

响应结构:
{
    "code": 0,
    "message": "success",
    "data": {},
    "traceId": "xxx"
}
```

### 5.2 接口清单

#### 产品管理 API

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /products | 创建产品 |
| PUT | /products/{id} | 更新产品 |
| DELETE | /products/{id} | 删除产品 |
| GET | /products/{id} | 获取产品详情 |
| GET | /products | 产品列表 |
| POST | /products/batch | 批量操作 |
| POST | /products/{id}/submit | 提交审核 |
| POST | /products/{id}/publish | 发布 |
| POST | /products/{id}/offline | 下架 |
| GET | /products/{id}/variants | 获取变体 |
| POST | /products/{id}/variants | 添加变体 |
| GET | /products/{id}/images | 获取图片 |
| POST | /products/{id}/images | 上传图片 |
| GET | /products/{id}/prices | 获取价格 |
| POST | /products/{id}/prices | 设置价格 |
| GET | /products/{id}/inventory | 获取库存 |
| PUT | /products/{id}/inventory | 更新库存 |

#### 分类管理 API

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /category-trees | 分类树列表 |
| POST | /category-trees | 创建分类树 |
| PUT | /category-trees/{id} | 更新分类树 |
| DELETE | /category-trees/{id} | 删除分类树 |
| GET | /category-trees/{treeId}/categories | 获取分类节点 |
| POST | /category-trees/{treeId}/categories | 创建分类 |
| PUT | /categories/{id} | 更新分类 |
| DELETE | /categories/{id} | 删除分类 |

#### 属性管理 API

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /attribute-groups | 属性组列表 |
| POST | /attribute-groups | 创建属性组 |
| GET | /attributes | 属性列表 |
| POST | /attributes | 创建属性 |
| PUT | /attributes/{id} | 更新属性 |
| DELETE | /attributes/{id} | 删除属性 |

#### 工作流 API

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /workflow/definitions | 流程定义列表 |
| POST | /workflow/definitions | 创建流程定义 |
| GET | /workflow/instances | 流程实例列表 |
| POST | /workflow/instances/{id}/cancel | 撤销流程 |
| GET | /workflow/tasks/todo | 我的待办 |
| GET | /workflow/tasks/done | 我的已办 |
| POST | /workflow/tasks/{id}/approve | 审批通过 |
| POST | /workflow/tasks/{id}/reject | 审批拒绝 |
| POST | /workflow/tasks/{id}/transfer | 转办 |

#### 渠道开放 API

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /open/products | 产品列表 |
| GET | /open/products/{id} | 产品详情 |
| GET | /open/products/by-sku/{sku} | 按SKU查询 |
| POST | /open/products/search | 高级搜索 |
| POST | /open/products/batch | 批量查询 |
| GET | /open/categories | 分类列表 |

#### 导入导出 API

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /import/products | 导入产品 |
| GET | /import/tasks | 导入任务列表 |
| GET | /import/tasks/{id} | 导入任务详情 |
| GET | /import/templates | 导入模板列表 |
| POST | /export/products | 导出产品 |
| GET | /export/tasks | 导出任务列表 |
| GET | /export/tasks/{id}/download | 下载导出文件 |

#### 系统管理 API

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /users | 用户列表 |
| POST | /users | 创建用户 |
| PUT | /users/{id} | 更新用户 |
| DELETE | /users/{id} | 删除用户 |
| GET | /roles | 角色列表 |
| POST | /roles | 创建角色 |
| PUT | /roles/{id}/menus | 设置角色菜单 |
| GET | /menus | 菜单树 |
| POST | /menus | 创建菜单 |
| GET | /depts | 部门树 |
| POST | /depts | 创建部门 |
| GET | /dict-types | 字典类型列表 |
| GET | /dict-types/{code}/data | 获取字典数据 |
| GET | /languages | 语言列表 |
| GET | /currencies | 币种列表 |
| GET | /operation-logs | 操作日志列表 |

---

## 6. 前端设计

### 6.1 技术栈

| 技术 | 版本 | 用途 |
|------|------|------|
| Vue | 3.5.x | 前端框架 |
| Vite | 6.x | 构建工具 |
| Element Plus | 2.x | UI组件库 |
| Pinia | 2.x | 状态管理 |
| Vue Router | 4.x | 路由管理 |
| Axios | 1.x | HTTP请求 |
| TypeScript | 5.x | 类型支持 |
| Vue I18n | 9.x | 国际化 |

### 6.2 项目结构

```
pim-web/
├── src/
│   ├── api/                    # API接口
│   ├── assets/                 # 静态资源
│   ├── components/             # 通用组件
│   │   ├── common/             # 公共组件
│   │   ├── product/            # 产品组件
│   │   └── workflow/           # 工作流组件
│   ├── composables/            # 组合式函数
│   ├── directives/             # 自定义指令
│   ├── i18n/                   # 国际化
│   ├── layouts/                # 布局组件
│   ├── router/                 # 路由配置
│   ├── stores/                 # 状态管理
│   ├── types/                  # TypeScript类型
│   ├── utils/                  # 工具函数
│   └── views/                  # 页面视图
```

### 6.3 页面清单

| 模块 | 页面 | 路径 |
|------|------|------|
| 登录 | 登录页 | /login |
| 仪表盘 | 工作台 | /dashboard |
| 产品管理 | 产品列表 | /product/list |
| | 产品详情 | /product/detail/:id |
| | 产品回收站 | /product/recycle |
| | 分类管理 | /category |
| | 属性组管理 | /attribute/group |
| | 属性管理 | /attribute/list |
| 工作流 | 流程定义 | /workflow/definition |
| | 流程设计器 | /workflow/design/:id |
| | 流程实例 | /workflow/instance |
| | 我的待办 | /workflow/todo |
| | 我的已办 | /workflow/done |
| 渠道管理 | 渠道列表 | /channel |
| | 渠道详情 | /channel/detail/:id |
| | API日志 | /channel/log |
| 导入导出 | 导入中心 | /import |
| | 导出中心 | /export |
| | 模板管理 | /template |
| 系统管理 | 用户管理 | /system/user |
| | 角色管理 | /system/role |
| | 菜单管理 | /system/menu |
| | 部门管理 | /system/dept |
| | 数据字典 | /system/dict |
| | 操作日志 | /system/log/operation |
| | 变更日志 | /system/log/change |
| 国际化 | 语言管理 | /i18n/language |
| | 币种管理 | /i18n/currency |
| | 区域管理 | /i18n/region |
| | 翻译管理 | /i18n/translation |
| 个人中心 | 个人信息 | /profile |
| | 修改密码 | /profile/password |
| | 我的消息 | /profile/message |

**共计 33 个页面**

---

## 7. 后端设计

### 7.1 项目结构

```
pim-server/
├── pim-common/                 # 公共模块
│   ├── config/                 # 配置类
│   ├── constant/               # 常量
│   ├── enums/                  # 枚举
│   ├── exception/              # 异常
│   ├── result/                 # 响应封装
│   └── util/                   # 工具类
├── pim-system/                 # 系统模块
├── pim-i18n/                   # 国际化模块
├── pim-product/                # 产品模块
│   ├── controller/
│   ├── service/
│   ├── mapper/
│   ├── entity/
│   ├── dto/
│   └── vo/
├── pim-workflow/               # 工作流模块
│   └── engine/                 # 流程引擎
├── pim-channel/                # 渠道模块
│   └── interceptor/            # 拦截器
├── pim-import/                 # 导入导出模块
│   └── excel/                  # Excel处理
└── pim-admin/                  # 启动模块
```

### 7.2 核心类设计

#### 产品实体类

```java
@Data
@TableName("pim_product")
public class PimProduct {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String sku;
    private ProductType type;
    private Long parentId;
    private ProductStatus status;

    @TableField(typeHandler = JacksonTypeHandler.class)
    private Map<String, Object> attributes;

    @TableField(typeHandler = JacksonTypeHandler.class)
    private Map<String, Map<String, Object>> attributesI18n;

    private Long createdBy;
    private LocalDateTime createdAt;
    private Long updatedBy;
    private LocalDateTime updatedAt;
    private LocalDateTime publishedAt;

    @TableLogic
    private Integer deleted;
}
```

#### 产品服务接口

```java
public interface ProductService {
    Long create(ProductCreateDTO dto);
    void update(Long id, ProductUpdateDTO dto);
    void delete(Long id);
    ProductDetailVO getDetail(Long id, String langCode);
    PageResult<ProductListVO> list(ProductQueryDTO query);

    void submit(Long id);
    void publish(Long id);
    void offline(Long id);

    void bindCategories(Long productId, List<Long> categoryIds, Long primaryCategoryId);
    void setPrices(Long productId, List<PriceDTO> prices);
    void updateInventory(Long productId, InventoryDTO dto);

    void addVariant(Long configurableId, VariantDTO variant);
    void removeVariant(Long configurableId, Long variantId);
    List<ProductListVO> getVariants(Long configurableId);

    void batchUpdateStatus(List<Long> ids, ProductStatus status);
    void batchDelete(List<Long> ids);
}
```

---

## 8. 部署设计

### 8.1 Docker Compose

```yaml
version: '3.8'

services:
  mysql:
    image: mysql:8.0
    environment:
      MYSQL_ROOT_PASSWORD: root123
      MYSQL_DATABASE: pim
    ports:
      - "3306:3306"
    volumes:
      - mysql_data:/var/lib/mysql

  redis:
    image: redis:7-alpine
    ports:
      - "6379:6379"

  elasticsearch:
    image: elasticsearch:8.12.0
    environment:
      - discovery.type=single-node
      - xpack.security.enabled=false
    ports:
      - "9200:9200"

  pim-server:
    build: .
    ports:
      - "8080:8080"
    depends_on:
      - mysql
      - redis
      - elasticsearch

  pim-web:
    image: nginx:alpine
    ports:
      - "80:80"
    volumes:
      - ./pim-web/dist:/usr/share/nginx/html
      - ./nginx.conf:/etc/nginx/nginx.conf

volumes:
  mysql_data:
```

### 8.2 环境变量

| 变量 | 说明 | 默认值 |
|------|------|--------|
| MYSQL_HOST | MySQL地址 | localhost |
| MYSQL_USER | MySQL用户 | root |
| MYSQL_PASSWORD | MySQL密码 | root |
| REDIS_HOST | Redis地址 | localhost |
| ES_HOSTS | ES地址 | localhost:9200 |

---

## 9. 迭代计划

### 9.1 三期规划

| 阶段 | 周期 | 核心内容 |
|------|------|----------|
| 一期 | 4-6周 | 系统框架、用户权限、多语言、多币种、基础产品 |
| 二期 | 4-6周 | 分类体系、属性EAV、产品CRUD、ES搜索、区域定价 |
| 三期 | 4-6周 | 工作流引擎、渠道API、导入导出、操作日志 |

### 9.2 一期任务

1. 项目初始化、Maven多模块
2. 公共模块开发
3. 认证授权（Sa-Token）
4. 用户、角色、菜单、部门管理
5. 数据权限
6. 数据字典
7. 语言、币种、区域管理
8. 前端框架搭建
9. 系统管理页面
10. 基础产品CRUD

### 9.3 二期任务

1. 分类树管理
2. 属性组、属性管理
3. 产品属性编辑（JSON存储）
4. 产品分类关联
5. 图片管理
6. 可配置产品、组合产品、虚拟产品
7. 区域定价
8. ES索引设计
9. ES同步服务
10. 产品搜索、筛选
11. 前端产品管理页面

### 9.4 三期任务

1. 流程定义、节点配置
2. 流程引擎
3. 审批任务
4. 流程与产品联动
5. 渠道管理
6. 开放API
7. API认证、限流
8. 导入模板
9. 产品导入导出
10. 操作日志
11. 变更日志
12. 前端工作流、渠道、导入导出页面

---

## 10. 附录

### 10.1 数据库表汇总

| 模块 | 表数量 |
|------|--------|
| 系统 | 11 |
| 国际化 | 4 |
| 产品 | 12 |
| 工作流 | 6 |
| 渠道 | 2 |
| 导入导出 | 3 |
| 日志 | 2 |
| **合计** | **40** |

### 10.2 API接口汇总

| 模块 | 接口数量 |
|------|----------|
| 产品管理 | 25 |
| 分类管理 | 8 |
| 属性管理 | 6 |
| 工作流 | 12 |
| 渠道API | 8 |
| 导入导出 | 12 |
| 系统管理 | 35 |
| **合计** | **106** |

### 10.3 页面汇总

| 模块 | 页面数量 |
|------|----------|
| 登录/仪表盘 | 2 |
| 产品管理 | 5 |
| 工作流 | 5 |
| 渠道管理 | 3 |
| 导入导出 | 3 |
| 系统管理 | 8 |
| 国际化 | 4 |
| 个人中心 | 3 |
| **合计** | **33** |

---

## 修订记录

| 版本 | 日期 | 修订内容 | 作者 |
|------|------|----------|------|
| 1.0 | 2026-02-28 | 初版 | - |
