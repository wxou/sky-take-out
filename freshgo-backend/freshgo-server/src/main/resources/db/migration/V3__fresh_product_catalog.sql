ALTER TABLE dish
    ADD COLUMN sku_code varchar(64) DEFAULT NULL COMMENT 'FreshGo SKU code' AFTER price,
    ADD COLUMN brand varchar(64) DEFAULT NULL COMMENT 'brand' AFTER sku_code,
    ADD COLUMN unit varchar(16) NOT NULL DEFAULT '份' COMMENT 'selling unit' AFTER brand,
    ADD COLUMN net_content varchar(32) DEFAULT NULL COMMENT 'net content' AFTER unit,
    ADD COLUMN origin varchar(128) DEFAULT NULL COMMENT 'place of origin' AFTER net_content,
    ADD COLUMN storage_condition varchar(128) DEFAULT NULL COMMENT 'storage condition' AFTER origin,
    ADD COLUMN shelf_life_days int DEFAULT NULL COMMENT 'shelf life in days' AFTER storage_condition,
    ADD COLUMN stock int NOT NULL DEFAULT 0 COMMENT 'display stock; not yet reserved on order' AFTER shelf_life_days;

UPDATE category
SET name = CASE id
               WHEN 11 THEN '时令水果'
               WHEN 12 THEN '乳品烘焙'
               WHEN 13 THEN '人气组合'
               WHEN 15 THEN '家庭囤货'
               WHEN 16 THEN '海鲜水产'
               WHEN 17 THEN '肉禽蛋品'
               WHEN 18 THEN '粮油调味'
               WHEN 19 THEN '新鲜蔬菜'
               WHEN 20 THEN '速食冷藏'
               WHEN 21 THEN '饮料酒水'
               ELSE name
           END,
    update_time = NOW()
WHERE id IN (11, 12, 13, 15, 16, 17, 18, 19, 20, 21);

UPDATE dish SET name = '海南金钻凤梨', category_id = 11, price = 19.90, sku_code = 'FG-FRUIT-00046', brand = 'FreshGo精选', unit = '个', net_content = '约1.25kg', origin = '中国海南', storage_condition = '阴凉通风处保存', shelf_life_days = 7, stock = 120, description = '产地直采，香甜多汁', update_time = NOW() WHERE id = 46;
UPDATE dish SET name = '云南高山蓝莓', category_id = 11, price = 29.90, sku_code = 'FG-FRUIT-00047', brand = 'FreshGo精选', unit = '盒', net_content = '125g', origin = '中国云南', storage_condition = '0-4℃冷藏', shelf_life_days = 5, stock = 86, description = '果粉完整，酸甜清爽', update_time = NOW() WHERE id = 47;
UPDATE dish SET name = '阳光玫瑰葡萄', category_id = 11, price = 39.90, sku_code = 'FG-FRUIT-00048', brand = 'FreshGo精选', unit = '盒', net_content = '500g', origin = '中国云南', storage_condition = '0-4℃冷藏', shelf_life_days = 5, stock = 64, description = '脆甜无涩，颗粒饱满', update_time = NOW() WHERE id = 48;
UPDATE dish SET name = '每日鲜牛奶', category_id = 12, price = 12.90, sku_code = 'FG-DAIRY-00049', brand = '牧场日记', unit = '瓶', net_content = '950ml', origin = '中国广东', storage_condition = '2-6℃冷藏', shelf_life_days = 7, stock = 98, description = '当日冷链配送，口感醇厚', update_time = NOW() WHERE id = 49;
UPDATE dish SET name = '全麦吐司', category_id = 12, price = 15.80, sku_code = 'FG-BAKERY-00050', brand = '麦香工坊', unit = '袋', net_content = '400g', origin = '中国广东', storage_condition = '常温密封保存', shelf_life_days = 5, stock = 76, description = '全麦粉制作，柔软麦香', update_time = NOW() WHERE id = 50;
UPDATE dish SET name = '鲜活鲈鱼', category_id = 16, price = 56.00, sku_code = 'FG-SEAFOOD-00051', brand = 'FreshGo鲜选', unit = '条', net_content = '约600g', origin = '中国广东', storage_condition = '0-4℃冷藏', shelf_life_days = 2, stock = 35, description = '鲜活到店，可选基础处理', update_time = NOW() WHERE id = 51;
UPDATE dish SET name = '厄瓜多尔白虾', category_id = 16, price = 45.90, sku_code = 'FG-SEAFOOD-00053', brand = 'FreshGo鲜选', unit = '盒', net_content = '400g', origin = '厄瓜多尔', storage_condition = '-18℃冷冻', shelf_life_days = 180, stock = 52, description = '虾肉紧实，规格均匀', update_time = NOW() WHERE id = 53;
UPDATE dish SET name = '云南高山娃娃菜', category_id = 19, price = 8.90, sku_code = 'FG-VEG-00054', brand = 'FreshGo精选', unit = '袋', net_content = '约500g', origin = '中国云南', storage_condition = '0-4℃冷藏', shelf_life_days = 5, stock = 140, description = '叶片鲜嫩，清甜爽口', update_time = NOW() WHERE id = 54;
UPDATE dish SET name = '有机上海青', category_id = 19, price = 9.90, sku_code = 'FG-VEG-00055', brand = '绿田农场', unit = '袋', net_content = '约350g', origin = '中国广东', storage_condition = '0-4℃冷藏', shelf_life_days = 4, stock = 128, description = '基地直采，清脆鲜嫩', update_time = NOW() WHERE id = 55;
UPDATE dish SET name = '五常稻花香大米', category_id = 18, price = 89.00, sku_code = 'FG-GRAIN-00058', brand = '稻香田', unit = '袋', net_content = '5kg', origin = '中国黑龙江', storage_condition = '阴凉干燥处保存', shelf_life_days = 365, stock = 42, description = '米粒饱满，饭香自然', update_time = NOW() WHERE id = 58;
UPDATE dish SET name = '黑猪前腿肉', category_id = 17, price = 32.90, sku_code = 'FG-MEAT-00060', brand = 'FreshGo鲜选', unit = '盒', net_content = '约500g', origin = '中国湖南', storage_condition = '0-4℃冷藏', shelf_life_days = 2, stock = 58, description = '冷鲜分切，肥瘦均匀', update_time = NOW() WHERE id = 60;
UPDATE dish SET name = '谷饲牛腩块', category_id = 17, price = 69.90, sku_code = 'FG-MEAT-00062', brand = '牧野优选', unit = '盒', net_content = '500g', origin = '澳大利亚', storage_condition = '-18℃冷冻', shelf_life_days = 270, stock = 46, description = '谷饲牛肉，适合炖煮', update_time = NOW() WHERE id = 62;
UPDATE dish SET name = '手工荠菜鲜肉水饺', category_id = 20, price = 26.90, sku_code = 'FG-FROZEN-00065', brand = 'FreshGo厨房', unit = '袋', net_content = '600g', origin = '中国上海', storage_condition = '-18℃冷冻', shelf_life_days = 180, stock = 73, description = '薄皮大馅，方便速食', update_time = NOW() WHERE id = 65;
UPDATE dish SET name = 'NFC鲜榨橙汁', category_id = 21, price = 16.90, sku_code = 'FG-DRINK-00068', brand = '每日果园', unit = '瓶', net_content = '300ml', origin = '中国江西', storage_condition = '0-4℃冷藏', shelf_life_days = 15, stock = 92, description = '非浓缩还原，果香自然', update_time = NOW() WHERE id = 68;
UPDATE dish SET name = '原味低温酸奶', category_id = 12, price = 13.90, sku_code = 'FG-DAIRY-00069', brand = '牧场日记', unit = '组', net_content = '135g×3杯', origin = '中国广东', storage_condition = '2-6℃冷藏', shelf_life_days = 21, stock = 84, description = '低温发酵，口感细腻', update_time = NOW() WHERE id = 69;

ALTER TABLE dish
    MODIFY COLUMN sku_code varchar(64) NOT NULL COMMENT 'FreshGo SKU code',
    ADD UNIQUE KEY uk_dish_sku_code (sku_code),
    ADD KEY idx_dish_stock (stock);

DELETE FROM dish_flavor WHERE dish_id IN (46, 47, 51, 53, 60, 62);
INSERT INTO dish_flavor (dish_id, name, value) VALUES
    (46, '规格', '["单个装","2个家庭装"]'),
    (47, '规格', '["125g","125g×2盒"]'),
    (51, '处理方式', '["不处理","去鳞去内脏"]'),
    (53, '规格', '["400g","800g家庭装"]'),
    (60, '切法', '["整块","切片","切丝"]'),
    (62, '规格', '["500g","1kg家庭装"]');

UPDATE setmeal
SET name = 'FreshGo周末鲜享组合',
    price = 88.00,
    description = '鲜活鲈鱼、时令凤梨与每日鲜牛奶组合',
    update_time = NOW()
WHERE id = 31;

UPDATE setmeal_dish
SET name = CASE dish_id WHEN 51 THEN '鲜活鲈鱼' WHEN 49 THEN '海南金钻凤梨' WHEN 46 THEN '每日鲜牛奶' ELSE name END,
    price = CASE dish_id WHEN 51 THEN 56.00 WHEN 49 THEN 19.90 WHEN 46 THEN 12.90 ELSE price END,
    copies = 1,
    dish_id = CASE dish_id WHEN 49 THEN 46 WHEN 46 THEN 49 ELSE dish_id END
WHERE setmeal_id = 31;
