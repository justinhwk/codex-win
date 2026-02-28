-- 04_product_basic.sql

-- 产品主表
CREATE TABLE pim_product (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    sku             VARCHAR(100) NOT NULL UNIQUE,
    type            VARCHAR(20) NOT NULL DEFAULT 'SIMPLE',
    parent_id       BIGINT DEFAULT NULL,
    status          VARCHAR(20) DEFAULT 'DRAFT',
    attributes      JSON,
    attributes_i18n JSON,
    created_by      BIGINT,
    created_at      DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_by      BIGINT,
    updated_at      DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    published_at    DATETIME,
    deleted         TINYINT DEFAULT 0,
    INDEX idx_type (type),
    INDEX idx_status (status),
    INDEX idx_parent_id (parent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='产品主表';

-- 产品库存表
CREATE TABLE pim_product_inventory (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    product_id      BIGINT NOT NULL UNIQUE,
    qty             DECIMAL(12,2) DEFAULT 0,
    qty_reserved    DECIMAL(12,2) DEFAULT 0,
    is_in_stock     TINYINT DEFAULT 1,
    low_stock_threshold INT DEFAULT 10,
    updated_at      DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='产品库存表';
