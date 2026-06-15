-- ==============================================
-- 数据初始化脚本（将 mockData.js 的数据导入数据库）
-- 非商品表使用 INSERT IGNORE 避免重复插入
-- 商品/规格表使用 REPLACE 覆盖已有数据（确保 descn 含图片标签）
-- ==============================================

-- ===== 分类 =====
INSERT IGNORE INTO category (catid, name, descn) VALUES
('FISH', 'Fish', '<image src="../images/fish_icon.gif"><font size="5" color="blue"> Fish</font>'),
('DOGS', 'Dogs', '<image src="../images/dogs_icon.gif"><font size="5" color="blue"> Dogs</font>'),
('CATS', 'Cats', '<image src="../images/cats_icon.gif"><font size="5" color="blue"> Cats</font>'),
('BIRDS', 'Birds', '<image src="../images/birds_icon.gif"><font size="5" color="blue"> Birds</font>'),
('REPTILES', 'Reptiles', '<image src="../images/reptiles_icon.gif"><font size="5" color="blue"> Reptiles</font>');

-- ===== 横幅 =====
INSERT IGNORE INTO bannerdata (favcategory, bannername) VALUES
('FISH', '<image src="../images/banner_fish.gif">'),
('DOGS', '<image src="../images/banner_dogs.gif">'),
('CATS', '<image src="../images/banner_cats.gif">'),
('BIRDS', '<image src="../images/banner_birds.gif">'),
('REPTILES', '<image src="../images/banner_reptiles.gif">');

-- ===== 供应商 =====
INSERT IGNORE INTO supplier (suppid, name, status, addr1, city, state, zip, phone) VALUES
(1, 'XYZ Pets', 'AC', '100 Pet Street', 'Beijing', 'Beijing', '100000', '13800138000');

-- ===== 商品（REPLACE 覆盖，确保 descn 含图片标签） =====
REPLACE INTO product (productid, category, name, descn) VALUES
-- 鱼类（fish1.jpg 是实际存在的 .jpg，其余统一用 .gif 匹配磁盘文件）
('FI-SW-01', 'FISH', 'Angelfish', '<image src="../images/fish1.jpg">Salt Water fish from Australia'),
('FI-SW-02', 'FISH', 'Tiger Shark', '<image src="../images/fish4.gif">Salt Water fish from Australia'),
('FI-FW-01', 'FISH', 'Koi', '<image src="../images/fish3.gif">Fresh Water fish from Japan'),
('FI-FW-02', 'FISH', 'Goldfish', '<image src="../images/fish2.gif">Fresh Water fish from China'),
-- 狗类
('K9-BD-01', 'DOGS', 'Bulldog', '<image src="../images/dog2.gif">Friendly dog from England'),
('K9-CW-01', 'DOGS', 'Chihuahua', '<image src="../images/dog4.gif">Great companion dog'),
('K9-DL-01', 'DOGS', 'Dalmation', '<image src="../images/dog5.gif">Great dog for a Fire Station'),
('K9-PO-02', 'DOGS', 'Poodle', '<image src="../images/dog6.gif">Cute dog from France'),
('K9-RT-01', 'DOGS', 'Golden Retriever', '<image src="../images/dog1.gif">Great family dog'),
('K9-RT-02', 'DOGS', 'Labrador Retriever', '<image src="../images/dog5.gif">Great hunting dog'),
-- 猫类
('FL-DLH-02', 'CATS', 'Persian', '<image src="../images/cat1.gif">Friendly house cat, doubles as a princess'),
('FL-DSH-01', 'CATS', 'Manx', '<image src="../images/cat3.gif">Great for reducing mouse populations'),
-- 鸟类
('AV-CB-01', 'BIRDS', 'Amazon Parrot', '<image src="../images/bird4.gif">Great companion for up to 75 years'),
('AV-SB-02', 'BIRDS', 'Finch', '<image src="../images/bird1.gif">Great stress reliever'),
-- 爬行动物
('RP-LI-02', 'REPTILES', 'Iguana', '<image src="../images/lizard2.gif">Friendly green friend'),
('RP-SN-01', 'REPTILES', 'Rattlesnake', '<image src="../images/lizard3.gif">Doubles as a watch dog');

-- ===== 规格（REPLACE 覆盖） =====
REPLACE INTO item (itemid, productid, listprice, unitcost, supplier, status, attr1) VALUES
-- Angelfish (FI-SW-01)
('EST-1',  'FI-SW-01', 16.50, 10.00, 1, 'P', 'Large'),
('EST-2',  'FI-SW-01', 16.50, 10.00, 1, 'P', 'Small'),
-- Tiger Shark (FI-SW-02)
('EST-3',  'FI-SW-02', 18.50, 12.00, 1, 'P', 'Toothless'),
-- Koi (FI-FW-01)
('EST-4',  'FI-FW-01', 18.50, 12.00, 1, 'P', 'Spotted'),
('EST-5',  'FI-FW-01', 18.50, 12.00, 1, 'P', 'Spotless'),
-- Goldfish (FI-FW-02)
('EST-20', 'FI-FW-02', 5.50,  2.00,  1, 'P', 'Adult Male'),
('EST-21', 'FI-FW-02', 5.29,  1.00,  1, 'P', 'Adult Female'),
-- Bulldog (K9-BD-01)
('EST-6',  'K9-BD-01', 18.50, 12.00, 1, 'P', 'Male Adult'),
('EST-7',  'K9-BD-01', 18.50, 12.00, 1, 'P', 'Female Puppy'),
-- Chihuahua (K9-CW-01)
('EST-26', 'K9-CW-01', 125.50, 92.00, 1, 'P', 'Adult Male'),
('EST-27', 'K9-CW-01', 155.29, 90.00, 1, 'P', 'Adult Female'),
-- Dalmation (K9-DL-01)
('EST-9',  'K9-DL-01', 18.50, 12.00, 1, 'P', 'Spotless Male Puppy'),
('EST-10', 'K9-DL-01', 18.50, 12.00, 1, 'P', 'Spotted Adult Female'),
-- Poodle (K9-PO-02)
('EST-8',  'K9-PO-02', 18.50, 12.00, 1, 'P', 'Male Puppy'),
-- Golden Retriever (K9-RT-01)
('EST-28', 'K9-RT-01', 155.29, 90.00, 1, 'P', 'Adult Female'),
-- Labrador Retriever (K9-RT-02)
('EST-22', 'K9-RT-02', 135.50, 100.00, 1, 'P', 'Adult Male'),
('EST-23', 'K9-RT-02', 145.49, 100.00, 1, 'P', 'Adult Female'),
('EST-24', 'K9-RT-02', 255.50, 92.00,  1, 'P', 'Adult Male'),
('EST-25', 'K9-RT-02', 325.29, 90.00,  1, 'P', 'Adult Female'),
-- Persian (FL-DLH-02)
('EST-16', 'FL-DLH-02', 93.50, 12.00, 1, 'P', 'Adult Female'),
('EST-17', 'FL-DLH-02', 93.50, 12.00, 1, 'P', 'Adult Male'),
-- Manx (FL-DSH-01)
('EST-14', 'FL-DSH-01', 58.50, 12.00, 1, 'P', 'Tailless'),
('EST-15', 'FL-DSH-01', 23.50, 12.00, 1, 'P', 'With tail'),
-- Amazon Parrot (AV-CB-01)
('EST-18', 'AV-CB-01', 193.50, 92.00, 1, 'P', 'Adult Male'),
-- Finch (AV-SB-02)
('EST-19', 'AV-SB-02', 15.50, 2.00,  1, 'P', 'Adult Male'),
-- Iguana (RP-LI-02)
('EST-13', 'RP-LI-02', 18.50, 12.00, 1, 'P', 'Green Adult'),
-- Rattlesnake (RP-SN-01)
('EST-11', 'RP-SN-01', 18.50, 12.00, 1, 'P', 'Venomless'),
('EST-12', 'RP-SN-01', 18.50, 12.00, 1, 'P', 'Rattleless');

-- ===== 库存 =====
INSERT IGNORE INTO inventory (itemid, qty) VALUES
('EST-1', 100),  ('EST-2', 100),  ('EST-3', 100),  ('EST-4', 100),
('EST-5', 100),  ('EST-6', 100),  ('EST-7', 100),  ('EST-8', 100),
('EST-9', 100),  ('EST-10', 100), ('EST-11', 100), ('EST-12', 100),
('EST-13', 100), ('EST-14', 100), ('EST-15', 100), ('EST-16', 100),
('EST-17', 100), ('EST-18', 100), ('EST-19', 100), ('EST-20', 100),
('EST-21', 100), ('EST-22', 100), ('EST-23', 100), ('EST-24', 100),
('EST-25', 100), ('EST-26', 100), ('EST-27', 100), ('EST-28', 100);

-- ===== 序列 =====
INSERT IGNORE INTO sequence (name, nextid) VALUES
('ordernum', 1000),
('linenum', 1);

-- ===== 注意：默认用户（j2ee/testuser/ACID）由 DataInitializer 自动创建（BCrypt 加密密码） =====
