-- ==============================================
-- Donkey's PetStore 数据库初始化脚本
-- 数据库名: shtpetstore
-- 字符集: utf8mb4 (支持Emoji)
-- 排序规则: utf8mb4_unicode_ci
-- ==============================================

-- 1. 创建数据库（如果不存在）
CREATE DATABASE IF NOT EXISTS petstore
    DEFAULT CHARACTER SET utf8mb4 
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE petstore;

-- ==============================================
-- 2. 创建表结构
-- ==============================================

-- 用户账户表
CREATE TABLE IF NOT EXISTS account (
    id INT AUTO_INCREMENT PRIMARY KEY COMMENT '自增用户ID',
    username VARCHAR(80) NOT NULL UNIQUE COMMENT '用户名（登录名）',
    email VARCHAR(80) COMMENT '电子邮箱',
    firstname VARCHAR(80) COMMENT '名字',
    lastname VARCHAR(80) COMMENT '姓氏',
    status VARCHAR(2) DEFAULT 'OK' COMMENT '状态 (OK=正常)',
    addr1 VARCHAR(80) COMMENT '主要地址',
    addr2 VARCHAR(80) COMMENT '地址补充',
    city VARCHAR(80) COMMENT '城市',
    state VARCHAR(80) COMMENT '省/州',
    zip VARCHAR(20) COMMENT '邮政编码',
    country VARCHAR(80) COMMENT '国家',
    phone VARCHAR(20) COMMENT '手机号',
    avatar_url VARCHAR(255) COMMENT '头像URL',
    email_verified TINYINT(1) DEFAULT 0 COMMENT '邮箱是否已验证'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户账户表';

-- 登录凭证表（密码由 DataInitializer 用 BCrypt 加密写入）
CREATE TABLE IF NOT EXISTS signon (
    account_id INT PRIMARY KEY COMMENT '关联 account.id',
    password VARCHAR(255) COMMENT '密码（BCrypt加密）',
    FOREIGN KEY (account_id) REFERENCES account(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='登录凭证表';

-- 用户偏好设置表
CREATE TABLE IF NOT EXISTS profile (
    account_id INT PRIMARY KEY COMMENT '关联 account.id',
    langpref VARCHAR(20) DEFAULT 'chinese' COMMENT '语言偏好',
    favcategory VARCHAR(30) COMMENT '最喜欢的宠物分类',
    mylistopt TINYINT(1) DEFAULT 1 COMMENT '是否开启个性化列表',
    banneropt TINYINT(1) DEFAULT 1 COMMENT '是否显示横幅',
    FOREIGN KEY (account_id) REFERENCES account(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户偏好设置表';

-- 宠物分类表
CREATE TABLE IF NOT EXISTS category (
    catid VARCHAR(30) PRIMARY KEY COMMENT '分类ID',
    name VARCHAR(80) COMMENT '分类名称',
    descn TEXT COMMENT '分类描述'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='宠物分类表';

-- 商品表
CREATE TABLE IF NOT EXISTS product (
    productid VARCHAR(30) PRIMARY KEY COMMENT '商品ID',
    category VARCHAR(30) COMMENT '所属分类ID',
    name VARCHAR(80) COMMENT '商品名称',
    descn TEXT COMMENT '商品描述',
    FOREIGN KEY (category) REFERENCES category(catid)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品表';

-- 商品规格(SKU)表
CREATE TABLE IF NOT EXISTS item (
    itemid VARCHAR(30) PRIMARY KEY COMMENT '规格ID',
    productid VARCHAR(30) COMMENT '所属商品ID',
    listprice DECIMAL(10,2) COMMENT '列表价格',
    unitcost DECIMAL(10,2) COMMENT '单位成本',
    supplier INT COMMENT '供应商ID',
    status VARCHAR(2) DEFAULT 'P' COMMENT '状态（P=在售, OL=下架）',
    attr1 VARCHAR(80) COMMENT '规格属性1',
    attr2 VARCHAR(80) COMMENT '规格属性2',
    attr3 VARCHAR(80) COMMENT '规格属性3',
    attr4 VARCHAR(80) COMMENT '规格属性4',
    attr5 VARCHAR(80) COMMENT '规格属性5',
    discount_price DECIMAL(10,2) COMMENT '促销价格（NULL表示无促销）',
    FOREIGN KEY (productid) REFERENCES product(productid)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品规格表';

-- 库存表
CREATE TABLE IF NOT EXISTS inventory (
    itemid VARCHAR(30) PRIMARY KEY COMMENT '规格ID',
    qty INT DEFAULT 0 COMMENT '库存数量',
    FOREIGN KEY (itemid) REFERENCES item(itemid)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='库存表';

-- 供应商表
CREATE TABLE IF NOT EXISTS supplier (
    suppid INT PRIMARY KEY AUTO_INCREMENT COMMENT '供应商ID',
    name VARCHAR(80) COMMENT '供应商名称',
    status VARCHAR(2) DEFAULT 'AC' COMMENT '状态（AC=活跃）',
    addr1 VARCHAR(80) COMMENT '地址1',
    addr2 VARCHAR(80) COMMENT '地址2',
    city VARCHAR(80) COMMENT '城市',
    state VARCHAR(80) COMMENT '省/州',
    zip VARCHAR(20) COMMENT '邮编',
    phone VARCHAR(20) COMMENT '电话'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='供应商表';

-- 订单表
CREATE TABLE IF NOT EXISTS orders (
    orderid INT PRIMARY KEY COMMENT '订单ID',
    account_id INT NOT NULL COMMENT '下单用户ID',
    orderdate DATE COMMENT '下单日期',
    -- 收货信息
    shipaddr1 VARCHAR(80) COMMENT '收货地址1',
    shipaddr2 VARCHAR(80) COMMENT '收货地址2',
    shipcity VARCHAR(80) COMMENT '收货城市',
    shipstate VARCHAR(80) COMMENT '收货省/州',
    shipzip VARCHAR(20) COMMENT '收货邮编',
    shipcountry VARCHAR(80) COMMENT '收货国家',
    shiptofirstname VARCHAR(80) COMMENT '收货人名字',
    shiptolastname VARCHAR(80) COMMENT '收货人姓氏',
    -- 账单信息
    billaddr1 VARCHAR(80) COMMENT '账单地址1',
    billaddr2 VARCHAR(80) COMMENT '账单地址2',
    billcity VARCHAR(80) COMMENT '账单城市',
    billstate VARCHAR(80) COMMENT '账单省/州',
    billzip VARCHAR(20) COMMENT '账单邮编',
    billcountry VARCHAR(80) COMMENT '账单国家',
    billtofirstname VARCHAR(80) COMMENT '账单人名字',
    billtolastname VARCHAR(80) COMMENT '账单人姓氏',
    -- 配送与支付
    courier VARCHAR(30) COMMENT '配送方式',
    totalprice DECIMAL(10,2) COMMENT '订单总金额',
    creditcard VARCHAR(50) COMMENT '信用卡号',
    exprdate VARCHAR(7) COMMENT '信用卡有效期',
    cardtype VARCHAR(20) COMMENT '支付卡类型',
    locale VARCHAR(20) COMMENT '地区/语言',
    FOREIGN KEY (account_id) REFERENCES account(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单表';

-- 订单明细表
CREATE TABLE IF NOT EXISTS lineitem (
    orderid INT COMMENT '订单ID',
    linenum INT COMMENT '行号',
    itemid VARCHAR(30) COMMENT '规格ID',
    quantity INT DEFAULT 1 COMMENT '购买数量',
    unitprice DECIMAL(10,2) COMMENT '下单时单价',
    PRIMARY KEY (orderid, linenum),
    FOREIGN KEY (orderid) REFERENCES orders(orderid),
    FOREIGN KEY (itemid) REFERENCES item(itemid)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单明细表';

-- 订单状态表
CREATE TABLE IF NOT EXISTS orderstatus (
    orderid INT COMMENT '订单ID',
    linenum INT COMMENT '行号',
    timestamp DATE COMMENT '状态变更时间',
    status VARCHAR(2) DEFAULT 'P' COMMENT '状态（P=待处理, C=完成, S=已发货, A=待支付）',
    PRIMARY KEY (orderid, linenum),
    FOREIGN KEY (orderid) REFERENCES orders(orderid)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单状态表';

-- 分类横幅表
CREATE TABLE IF NOT EXISTS bannerdata (
    favcategory VARCHAR(30) PRIMARY KEY COMMENT '分类ID',
    bannername VARCHAR(255) COMMENT '横幅图片HTML标签',
    FOREIGN KEY (favcategory) REFERENCES category(catid)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='分类横幅表';

-- 序列号生成器表
CREATE TABLE IF NOT EXISTS sequence (
    name VARCHAR(30) PRIMARY KEY COMMENT '序列名称',
    nextid INT DEFAULT 1 COMMENT '下一个可用ID'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='序列号生成器表';

-- 购物车表（持久化购物车数据）
CREATE TABLE IF NOT EXISTS cart_item (
    account_id INT NOT NULL COMMENT '用户ID',
    itemid VARCHAR(30) NOT NULL COMMENT '规格ID',
    quantity INT DEFAULT 1 COMMENT '数量',
    added_date DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '添加时间',
    PRIMARY KEY (account_id, itemid),
    FOREIGN KEY (account_id) REFERENCES account(id) ON DELETE CASCADE,
    FOREIGN KEY (itemid) REFERENCES item(itemid)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='购物车表';

-- Token 黑名单表（登出时加入，用于校验 Token 是否已被撤销）
CREATE TABLE IF NOT EXISTS token_blacklist (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '自增ID',
    token_hash VARCHAR(64) NOT NULL UNIQUE COMMENT 'Token的SHA-256哈希',
    expiry_date DATETIME NOT NULL COMMENT 'Token过期时间',
    created_date DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '加入黑名单时间',
    INDEX idx_expiry (expiry_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Token黑名单表';

-- 退换货申请表
CREATE TABLE IF NOT EXISTS return_request (
    id INT AUTO_INCREMENT PRIMARY KEY COMMENT '退货ID',
    order_id INT NOT NULL COMMENT '订单ID',
    account_id INT NOT NULL COMMENT '用户ID',
    reason VARCHAR(500) NOT NULL COMMENT '退货原因',
    status VARCHAR(2) DEFAULT 'P' COMMENT '状态（P=待审核, A=已通过, R=已拒绝, C=已完成）',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (order_id) REFERENCES orders(orderid),
    FOREIGN KEY (account_id) REFERENCES account(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='退换货申请表';

-- 密码重置令牌表
CREATE TABLE IF NOT EXISTS password_reset_token (
    id INT AUTO_INCREMENT PRIMARY KEY,
    account_id INT NOT NULL,
    token VARCHAR(64) NOT NULL UNIQUE,
    expires_at DATETIME NOT NULL,
    used TINYINT(1) DEFAULT 0,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (account_id) REFERENCES account(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='密码重置令牌表';

-- 优惠券表
CREATE TABLE IF NOT EXISTS coupon (
    id INT AUTO_INCREMENT PRIMARY KEY COMMENT '优惠券ID',
    code VARCHAR(30) NOT NULL UNIQUE COMMENT '优惠码',
    discount_type VARCHAR(10) NOT NULL COMMENT '折扣类型（PERCENT=百分比, FIXED=固定金额）',
    discount_value DECIMAL(10,2) NOT NULL COMMENT '折扣值',
    min_amount DECIMAL(10,2) DEFAULT 0 COMMENT '最低消费金额',
    usage_limit INT DEFAULT 100 COMMENT '总使用次数上限',
    used_count INT DEFAULT 0 COMMENT '已使用次数',
    expiry_date DATE COMMENT '过期日期',
    is_active TINYINT(1) DEFAULT 1 COMMENT '是否启用',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='优惠券表';

INSERT IGNORE INTO coupon (code, discount_type, discount_value, min_amount, expiry_date) VALUES
('PET10', 'PERCENT', 10.00, 50.00, '2027-12-31'),
('SAVE20', 'FIXED', 20.00, 100.00, '2027-12-31'),
('NEWUSER', 'PERCENT', 15.00, 0, '2027-12-31');

-- 到货通知订阅表
CREATE TABLE IF NOT EXISTS stock_notification (
    id INT AUTO_INCREMENT PRIMARY KEY COMMENT '通知ID',
    account_id INT NOT NULL COMMENT '用户ID',
    itemid VARCHAR(30) NOT NULL COMMENT '规格ID',
    notified TINYINT(1) DEFAULT 0 COMMENT '是否已通知',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (account_id) REFERENCES account(id) ON DELETE CASCADE,
    FOREIGN KEY (itemid) REFERENCES item(itemid),
    UNIQUE KEY uk_account_item (account_id, itemid)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='到货通知订阅表';

-- 商品评价表
CREATE TABLE IF NOT EXISTS product_review (
    id INT AUTO_INCREMENT PRIMARY KEY COMMENT '评价ID',
    productid VARCHAR(30) NOT NULL COMMENT '商品ID',
    account_id INT NOT NULL COMMENT '用户ID',
    order_id INT COMMENT '订单ID（可选）',
    rating TINYINT NOT NULL COMMENT '评分 1-5',
    content TEXT COMMENT '评价内容',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (productid) REFERENCES product(productid),
    FOREIGN KEY (account_id) REFERENCES account(id),
    FOREIGN KEY (order_id) REFERENCES orders(orderid),
    UNIQUE KEY uk_product_account (productid, account_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品评价表';

-- 心愿单表
CREATE TABLE IF NOT EXISTS wishlist (
    id INT AUTO_INCREMENT PRIMARY KEY COMMENT '收藏ID',
    account_id INT NOT NULL COMMENT '用户ID',
    productid VARCHAR(30) NOT NULL COMMENT '商品ID',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
    FOREIGN KEY (account_id) REFERENCES account(id) ON DELETE CASCADE,
    FOREIGN KEY (productid) REFERENCES product(productid),
    UNIQUE KEY uk_account_product (account_id, productid)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='心愿单表';

-- 商品图片表（支持多张图片）
CREATE TABLE IF NOT EXISTS product_image (
    id INT AUTO_INCREMENT PRIMARY KEY COMMENT '图片ID',
    productid VARCHAR(30) NOT NULL COMMENT '商品ID',
    image_url VARCHAR(255) NOT NULL COMMENT '图片URL（/images/xxx 格式）',
    sort_order INT DEFAULT 0 COMMENT '排序',
    FOREIGN KEY (productid) REFERENCES product(productid) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品图片表';

-- 收货地址簿表
CREATE TABLE IF NOT EXISTS address (
    id INT AUTO_INCREMENT PRIMARY KEY COMMENT '地址ID',
    account_id INT NOT NULL COMMENT '用户ID',
    contact_name VARCHAR(80) NOT NULL COMMENT '联系人姓名',
    phone VARCHAR(20) COMMENT '联系电话',
    addr1 VARCHAR(80) NOT NULL COMMENT '地址1',
    addr2 VARCHAR(80) COMMENT '地址2',
    city VARCHAR(80) NOT NULL COMMENT '城市',
    state VARCHAR(80) COMMENT '省/州',
    zip VARCHAR(20) COMMENT '邮编',
    country VARCHAR(80) DEFAULT 'China' COMMENT '国家',
    is_default TINYINT(1) DEFAULT 0 COMMENT '是否默认地址',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (account_id) REFERENCES account(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='收货地址簿表';

-- ==============================================
-- 3. 插入初始数据
-- ==============================================

-- 分类数据
INSERT IGNORE INTO category (catid, name, descn) VALUES
('FISH', 'Fish', '<image src="../images/fish_icon.gif"><font color="#FF0000">Fish</font>'),
('DOGS', 'Dogs', '<image src="../images/dogs_icon.gif"><font color="#FF0000">Dogs</font>'),
('CATS', 'Cats', '<image src="../images/cats_icon.gif"><font color="#FF0000">Cats</font>'),
('BIRDS', 'Birds', '<image src="../images/birds_icon.gif"><font color="#FF0000">Birds</font>'),
('REPTILES', 'Reptiles', '<image src="../images/reptiles_icon.gif"><font color="#FF0000">Reptiles</font>');

-- 商品数据（鱼类）
INSERT IGNORE INTO product (productid, category, name, descn) VALUES
('FI-SW-01', 'FISH', 'Angelfish', '<image src="../images/fish1.jpg">Salt Water fish from Australia'),
('FI-SW-02', 'FISH', 'Tiger Shark', '<image src="../images/fish4.gif">Salt Water fish from Australia'),
('FI-FW-01', 'FISH', 'Koi', '<image src="../images/fish3.gif">Fresh Water fish from Japan'),
('FI-FW-02', 'FISH', 'Goldfish', '<image src="../images/fish2.gif">Fresh Water fish from China');

-- 商品数据（狗类）
INSERT IGNORE INTO product (productid, category, name, descn) VALUES
('K9-BD-01', 'DOGS', 'Bulldog', '<image src="../images/dog2.gif">Friendly dog from England'),
('K9-BD-02', 'DOGS', 'Golden Retriever', '<image src="../images/dog1.gif">Loyal and friendly. Great with kids.'),
('K9-PO-01', 'DOGS', 'Poodle', '<image src="../images/dog6.gif">Intelligent and elegant breed.'),
('K9-DL-01', 'DOGS', 'Dachshund', '<image src="../images/dog5.gif">Long bodied small dog.');

-- 商品数据（猫类）
INSERT IGNORE INTO product (productid, category, name, descn) VALUES
('FL-DSH-01', 'CATS', 'Domestic Shorthair', '<image src="../images/cat3.gif">Common house cat. Friendly and easy to care for.'),
('FL-DLH-01', 'CATS', 'Domestic Longhair', '<image src="../images/cat1.gif">Long haired house cat. Requires grooming.'),
('FL-PR-01', 'CATS', 'Persian', '<image src="../images/cat1.gif">Long haired breed. Very elegant.'),
('FL-SI-01', 'CATS', 'Siamese', '<image src="../images/cat3.gif">Elegant and vocal breed.');

-- 商品数据（鸟类）
INSERT IGNORE INTO product (productid, category, name, descn) VALUES
('AV-CB-01', 'BIRDS', 'Amazon Parrot', '<image src="../images/bird4.gif">Great companion for up to 75 years'),
('AV-SB-02', 'BIRDS', 'Finch', '<image src="../images/bird1.gif">Great stress reliever');

-- 商品数据（爬行动物）
INSERT IGNORE INTO product (productid, category, name, descn) VALUES
('RP-LI-02', 'REPTILES', 'Iguana', '<image src="../images/lizard2.gif">Friendly green friend'),
('RP-SN-01', 'REPTILES', 'Rattlesnake', '<image src="../images/lizard3.gif">Doubles as a watch dog');

-- 商品规格数据
INSERT IGNORE INTO item (itemid, productid, listprice, unitcost, attr1) VALUES
('EST-1', 'FI-SW-01', 10.99, 5.99, 'Small'),
('EST-2', 'FI-SW-01', 15.99, 8.99, 'Large'),
('EST-3', 'FI-SW-02', 150.00, 80.00, 'Adult Male'),
('EST-4', 'FI-FW-01', 5.99, 2.99, 'Small'),
('EST-5', 'FI-FW-01', 8.99, 4.99, 'Medium'),
('EST-6', 'FI-FW-02', 12.99, 6.99, 'Blue'),
('EST-7', 'FI-FW-02', 14.99, 7.99, 'Red'),
('EST-8', 'K9-BD-01', 800.00, 400.00, 'Male'),
('EST-9', 'K9-BD-01', 850.00, 420.00, 'Female'),
('EST-10', 'K9-BD-02', 1200.00, 600.00, 'Male'),
('EST-11', 'K9-PO-01', 1500.00, 750.00, 'Standard'),
('EST-12', 'K9-PO-01', 2000.00, 1000.00, 'Toy'),
('EST-13', 'FL-DSH-01', 100.00, 50.00, 'Black'),
('EST-14', 'FL-DSH-01', 100.00, 50.00, 'White'),
('EST-15', 'FL-DSH-01', 120.00, 60.00, 'Calico'),
('EST-16', 'FL-DLH-01', 150.00, 75.00, 'Orange'),
('EST-17', 'FL-PR-01', 500.00, 250.00, 'White'),
('EST-18', 'FL-SI-01', 400.00, 200.00, 'Seal Point'),
-- 鸟类
('EST-19', 'AV-CB-01', 193.50, 92.00, 'Adult Male'),
('EST-20', 'AV-SB-02', 15.50, 2.00, 'Adult Male'),
-- 爬行动物
('EST-21', 'RP-LI-02', 18.50, 12.00, 'Green Adult'),
('EST-22', 'RP-SN-01', 18.50, 12.00, 'Venomless'),
('EST-23', 'RP-SN-01', 18.50, 12.00, 'Rattleless');

-- 库存数据
INSERT IGNORE INTO inventory (itemid, qty) VALUES
('EST-1', 100),
('EST-2', 50),
('EST-3', 10),
('EST-4', 200),
('EST-5', 150),
('EST-6', 80),
('EST-7', 80),
('EST-8', 20),
('EST-9', 15),
('EST-10', 25),
('EST-11', 10),
('EST-12', 8),
('EST-13', 50),
('EST-14', 50),
('EST-15', 30),
('EST-16', 25),
('EST-17', 15),
('EST-18', 20),
('EST-19', 100),
('EST-20', 100),
('EST-21', 100),
('EST-22', 100),
('EST-23', 100);

-- 横幅数据
INSERT IGNORE INTO bannerdata (favcategory, bannername) VALUES
('FISH', '<image src="../images/banner_fish.gif">'),
('DOGS', '<image src="../images/banner_dogs.gif">'),
('CATS', '<image src="../images/banner_cats.gif">'),
('BIRDS', '<image src="../images/banner_birds.gif">'),
('REPTILES', '<image src="../images/banner_reptiles.gif">');

-- 序列初始值
INSERT IGNORE INTO sequence (name, nextid) VALUES
('ordernum', 1000),
('linenum', 1);

-- ===== 增量 DDL：为已有表安全添加新列 =====
SET @x = (SELECT COUNT(*) FROM information_schema.columns WHERE table_schema='petstore' AND table_name='account' AND column_name='avatar_url');
SET @sql = IF(@x = 0, 'ALTER TABLE account ADD COLUMN avatar_url VARCHAR(255)', 'SELECT 1'); PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;
SET @x = (SELECT COUNT(*) FROM information_schema.columns WHERE table_schema='petstore' AND table_name='account' AND column_name='email_verified');
SET @sql = IF(@x = 0, 'ALTER TABLE account ADD COLUMN email_verified TINYINT(1) DEFAULT 0', 'SELECT 1'); PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;
SET @x = (SELECT COUNT(*) FROM information_schema.columns WHERE table_schema='petstore' AND table_name='item' AND column_name='discount_price');
SET @sql = IF(@x = 0, 'ALTER TABLE item ADD COLUMN discount_price DECIMAL(10,2)', 'SELECT 1'); PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;
SET @x = (SELECT COUNT(*) FROM information_schema.columns WHERE table_schema='petstore' AND table_name='account' AND column_name='nickname');
SET @sql = IF(@x = 0, 'ALTER TABLE account ADD COLUMN nickname VARCHAR(50)', 'SELECT 1'); PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;

-- ===== 注意：默认用户（j2ee/testuser）由 DataInitializer 自动创建（BCrypt 加密密码） =====