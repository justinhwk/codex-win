-- 03_i18n.sql

-- 语言表
CREATE TABLE pim_language (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    code            VARCHAR(10) NOT NULL UNIQUE,
    name            VARCHAR(50) NOT NULL,
    native_name     VARCHAR(50),
    icon            VARCHAR(255),
    is_default      TINYINT DEFAULT 0,
    status          TINYINT DEFAULT 1,
    sort            INT DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='语言表';

-- 币种表
CREATE TABLE pim_currency (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    code            VARCHAR(10) NOT NULL UNIQUE,
    name            VARCHAR(50) NOT NULL,
    symbol          VARCHAR(10),
    exchange_rate   DECIMAL(18,6),
    is_base         TINYINT DEFAULT 0,
    status          TINYINT DEFAULT 1
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='币种表';

-- 区域表
CREATE TABLE pim_region (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    code            VARCHAR(20) NOT NULL UNIQUE,
    name            VARCHAR(100) NOT NULL,
    currency_id     BIGINT,
    status          TINYINT DEFAULT 1
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='区域表';
