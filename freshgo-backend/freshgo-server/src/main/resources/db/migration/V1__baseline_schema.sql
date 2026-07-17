CREATE TABLE address_book (
    id bigint NOT NULL AUTO_INCREMENT COMMENT 'primary key',
    user_id bigint NOT NULL COMMENT 'user id',
    consignee varchar(50) DEFAULT NULL COMMENT 'consignee',
    sex varchar(2) DEFAULT NULL COMMENT 'sex',
    phone varchar(11) NOT NULL COMMENT 'phone',
    province_code varchar(12) DEFAULT NULL COMMENT 'province code',
    province_name varchar(32) DEFAULT NULL COMMENT 'province name',
    city_code varchar(12) DEFAULT NULL COMMENT 'city code',
    city_name varchar(32) DEFAULT NULL COMMENT 'city name',
    district_code varchar(12) DEFAULT NULL COMMENT 'district code',
    district_name varchar(32) DEFAULT NULL COMMENT 'district name',
    detail varchar(200) DEFAULT NULL COMMENT 'detail address',
    label varchar(100) DEFAULT NULL COMMENT 'label',
    is_default tinyint(1) NOT NULL DEFAULT 0 COMMENT '0 no, 1 yes',
    PRIMARY KEY (id),
    KEY idx_address_book_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='address book';

CREATE TABLE category (
    id bigint NOT NULL AUTO_INCREMENT COMMENT 'primary key',
    type int DEFAULT NULL COMMENT '1 dish, 2 setmeal',
    name varchar(32) NOT NULL COMMENT 'category name',
    sort int NOT NULL DEFAULT 0 COMMENT 'sort order',
    status int DEFAULT NULL COMMENT '0 disabled, 1 enabled',
    create_time datetime DEFAULT NULL,
    update_time datetime DEFAULT NULL,
    create_user bigint DEFAULT NULL,
    update_user bigint DEFAULT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_category_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='category';

CREATE TABLE dish (
    id bigint NOT NULL AUTO_INCREMENT COMMENT 'primary key',
    name varchar(32) NOT NULL COMMENT 'dish name',
    category_id bigint NOT NULL COMMENT 'category id',
    price decimal(10,2) DEFAULT NULL COMMENT 'price',
    image varchar(255) DEFAULT NULL COMMENT 'image',
    description varchar(255) DEFAULT NULL COMMENT 'description',
    status int DEFAULT 1 COMMENT '0 disabled, 1 enabled',
    create_time datetime DEFAULT NULL,
    update_time datetime DEFAULT NULL,
    create_user bigint DEFAULT NULL,
    update_user bigint DEFAULT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_dish_name (name),
    KEY idx_dish_category_id (category_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='dish';

CREATE TABLE dish_flavor (
    id bigint NOT NULL AUTO_INCREMENT COMMENT 'primary key',
    dish_id bigint NOT NULL COMMENT 'dish id',
    name varchar(32) DEFAULT NULL COMMENT 'flavor name',
    value varchar(255) DEFAULT NULL COMMENT 'flavor values',
    PRIMARY KEY (id),
    KEY idx_dish_flavor_dish_id (dish_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='dish flavor';

CREATE TABLE employee (
    id bigint NOT NULL AUTO_INCREMENT COMMENT 'primary key',
    name varchar(32) NOT NULL COMMENT 'name',
    username varchar(32) NOT NULL COMMENT 'username',
    password varchar(100) NOT NULL COMMENT 'BCrypt password or legacy MD5 password',
    phone varchar(11) NOT NULL COMMENT 'phone',
    sex varchar(2) NOT NULL COMMENT 'sex',
    id_number varchar(18) NOT NULL COMMENT 'id number',
    status int NOT NULL DEFAULT 1 COMMENT '0 disabled, 1 enabled',
    role varchar(20) NOT NULL DEFAULT 'STAFF' COMMENT 'employee role',
    create_time datetime DEFAULT NULL,
    update_time datetime DEFAULT NULL,
    create_user bigint DEFAULT NULL,
    update_user bigint DEFAULT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_employee_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='employee';

CREATE TABLE order_detail (
    id bigint NOT NULL AUTO_INCREMENT COMMENT 'primary key',
    name varchar(32) DEFAULT NULL COMMENT 'item name',
    image varchar(255) DEFAULT NULL COMMENT 'image',
    order_id bigint NOT NULL COMMENT 'order id',
    dish_id bigint DEFAULT NULL COMMENT 'dish id',
    setmeal_id bigint DEFAULT NULL COMMENT 'setmeal id',
    dish_flavor varchar(50) DEFAULT NULL COMMENT 'dish flavor',
    number int NOT NULL DEFAULT 1 COMMENT 'quantity',
    amount decimal(10,2) NOT NULL COMMENT 'amount',
    PRIMARY KEY (id),
    KEY idx_order_detail_order_id (order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='order detail';

CREATE TABLE orders (
    id bigint NOT NULL AUTO_INCREMENT COMMENT 'primary key',
    number varchar(50) DEFAULT NULL COMMENT 'order number',
    status int NOT NULL DEFAULT 1 COMMENT '1 pending payment, 2 pending confirm, 3 confirmed, 4 delivering, 5 completed, 6 cancelled',
    user_id bigint NOT NULL COMMENT 'user id',
    address_book_id bigint NOT NULL COMMENT 'address id',
    order_time datetime NOT NULL COMMENT 'order time',
    checkout_time datetime DEFAULT NULL COMMENT 'checkout time',
    pay_method int NOT NULL DEFAULT 1 COMMENT '1 wechat, 2 alipay',
    pay_status tinyint NOT NULL DEFAULT 0 COMMENT '0 unpaid, 1 paid, 2 refunded',
    amount decimal(10,2) NOT NULL COMMENT 'amount',
    remark varchar(100) DEFAULT NULL COMMENT 'remark',
    phone varchar(11) DEFAULT NULL COMMENT 'phone',
    address varchar(255) DEFAULT NULL COMMENT 'address',
    user_name varchar(32) DEFAULT NULL COMMENT 'user name',
    consignee varchar(32) DEFAULT NULL COMMENT 'consignee',
    cancel_reason varchar(255) DEFAULT NULL COMMENT 'cancel reason',
    rejection_reason varchar(255) DEFAULT NULL COMMENT 'rejection reason',
    cancel_time datetime DEFAULT NULL COMMENT 'cancel time',
    estimated_delivery_time datetime DEFAULT NULL COMMENT 'estimated delivery time',
    delivery_status tinyint(1) NOT NULL DEFAULT 1 COMMENT '1 immediate, 0 scheduled',
    delivery_time datetime DEFAULT NULL COMMENT 'delivery time',
    pack_amount int DEFAULT NULL COMMENT 'pack amount',
    tableware_number int DEFAULT NULL COMMENT 'tableware number',
    tableware_status tinyint(1) NOT NULL DEFAULT 1 COMMENT '1 by quantity, 0 specified',
    PRIMARY KEY (id),
    UNIQUE KEY uk_orders_number (number),
    KEY idx_orders_user_time (user_id, order_time),
    KEY idx_orders_status_time (status, order_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='orders';

CREATE TABLE setmeal (
    id bigint NOT NULL AUTO_INCREMENT COMMENT 'primary key',
    category_id bigint NOT NULL COMMENT 'category id',
    name varchar(32) NOT NULL COMMENT 'setmeal name',
    price decimal(10,2) NOT NULL COMMENT 'price',
    status int DEFAULT 1 COMMENT '0 disabled, 1 enabled',
    description varchar(255) DEFAULT NULL,
    image varchar(255) DEFAULT NULL,
    create_time datetime DEFAULT NULL,
    update_time datetime DEFAULT NULL,
    create_user bigint DEFAULT NULL,
    update_user bigint DEFAULT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_setmeal_name (name),
    KEY idx_setmeal_category_id (category_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='setmeal';

CREATE TABLE setmeal_dish (
    id bigint NOT NULL AUTO_INCREMENT COMMENT 'primary key',
    setmeal_id bigint DEFAULT NULL COMMENT 'setmeal id',
    dish_id bigint DEFAULT NULL COMMENT 'dish id',
    name varchar(32) DEFAULT NULL COMMENT 'dish name',
    price decimal(10,2) DEFAULT NULL COMMENT 'dish price',
    copies int DEFAULT NULL COMMENT 'copies',
    PRIMARY KEY (id),
    KEY idx_setmeal_dish_setmeal_id (setmeal_id),
    KEY idx_setmeal_dish_dish_id (dish_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='setmeal dish';

CREATE TABLE shopping_cart (
    id bigint NOT NULL AUTO_INCREMENT COMMENT 'primary key',
    name varchar(32) DEFAULT NULL COMMENT 'item name',
    image varchar(255) DEFAULT NULL COMMENT 'image',
    user_id bigint NOT NULL COMMENT 'user id',
    dish_id bigint DEFAULT NULL COMMENT 'dish id',
    setmeal_id bigint DEFAULT NULL COMMENT 'setmeal id',
    dish_flavor varchar(50) DEFAULT NULL COMMENT 'dish flavor',
    number int NOT NULL DEFAULT 1 COMMENT 'quantity',
    amount decimal(10,2) NOT NULL COMMENT 'amount',
    create_time datetime DEFAULT NULL,
    PRIMARY KEY (id),
    KEY idx_shopping_cart_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='shopping cart';

CREATE TABLE `user` (
    id bigint NOT NULL AUTO_INCREMENT COMMENT 'primary key',
    openid varchar(45) DEFAULT NULL COMMENT 'wechat openid',
    name varchar(32) DEFAULT NULL COMMENT 'name',
    phone varchar(11) DEFAULT NULL COMMENT 'phone',
    sex varchar(2) DEFAULT NULL COMMENT 'sex',
    id_number varchar(18) DEFAULT NULL COMMENT 'id number',
    avatar varchar(500) DEFAULT NULL COMMENT 'avatar',
    create_time datetime DEFAULT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_openid (openid)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='user';

INSERT INTO employee
    (id, name, username, password, phone, sex, id_number, status, role, create_time, update_time, create_user, update_user)
VALUES
    (1, 'Admin', 'admin', '$2a$10$bYYxYHIqRzQCDRunB32vaui8Kj.orAY3OrYywnMuxEQorqQuhXKfS',
     '13812312312', '1', '110101199001010047', 1, 'ADMIN', NOW(), NOW(), 1, 1);

INSERT INTO category (id, type, name, sort, status, create_time, update_time, create_user, update_user) VALUES
    (11, 1, 'Drinks', 10, 1, NOW(), NOW(), 1, 1),
    (12, 1, 'Staple Food', 9, 1, NOW(), NOW(), 1, 1),
    (13, 2, 'Popular Setmeals', 12, 1, NOW(), NOW(), 1, 1),
    (15, 2, 'Business Setmeals', 13, 1, NOW(), NOW(), 1, 1),
    (16, 1, 'Grilled Fish', 4, 1, NOW(), NOW(), 1, 1),
    (17, 1, 'Beef', 5, 1, NOW(), NOW(), 1, 1),
    (18, 1, 'Steamed Dishes', 6, 1, NOW(), NOW(), 1, 1),
    (19, 1, 'Vegetables', 7, 1, NOW(), NOW(), 1, 1),
    (20, 1, 'Boiled Fish', 8, 1, NOW(), NOW(), 1, 1),
    (21, 1, 'Soup', 11, 1, NOW(), NOW(), 1, 1);

INSERT INTO dish
    (id, name, category_id, price, image, description, status, create_time, update_time, create_user, update_user)
VALUES
    (46, 'Herbal Tea', 11, 6.00, NULL, 'Classic herbal tea', 1, NOW(), NOW(), 1, 1),
    (47, 'Orange Soda', 11, 4.00, NULL, 'Orange soda', 1, NOW(), NOW(), 1, 1),
    (48, 'Beer', 11, 4.00, NULL, 'Cold beer', 1, NOW(), NOW(), 1, 1),
    (49, 'Rice', 12, 2.00, NULL, 'Steamed rice', 1, NOW(), NOW(), 1, 1),
    (50, 'Steamed Bun', 12, 1.00, NULL, 'Wheat bun', 1, NOW(), NOW(), 1, 1),
    (51, 'Sour Cabbage Fish', 20, 56.00, NULL, 'Fish with sour cabbage', 1, NOW(), NOW(), 1, 1),
    (53, 'Spicy Boiled Fish', 20, 38.00, NULL, 'Fish and bean sprouts', 1, NOW(), NOW(), 1, 1),
    (54, 'Stir Fried Greens', 19, 18.00, NULL, 'Fresh vegetables', 1, NOW(), NOW(), 1, 1),
    (55, 'Garlic Baby Cabbage', 19, 18.00, NULL, 'Garlic flavor', 1, NOW(), NOW(), 1, 1),
    (58, 'Steamed Fish', 18, 98.00, NULL, 'Fresh steamed fish', 1, NOW(), NOW(), 1, 1),
    (60, 'Pork with Preserved Vegetables', 18, 58.00, NULL, 'Pork belly and preserved vegetables', 1, NOW(), NOW(), 1, 1),
    (62, 'Golden Soup Beef', 17, 88.00, NULL, 'Beef in sour soup', 1, NOW(), NOW(), 1, 1),
    (65, 'Grilled Fish', 16, 68.00, NULL, 'Fish, bean sprouts and lotus root', 1, NOW(), NOW(), 1, 1),
    (68, 'Egg Soup', 21, 4.00, NULL, 'Egg and seaweed soup', 1, NOW(), NOW(), 1, 1),
    (69, 'Tofu Mushroom Soup', 21, 6.00, NULL, 'Tofu and mushroom soup', 1, NOW(), NOW(), 1, 1);

INSERT INTO dish_flavor (dish_id, name, value) VALUES
    (51, 'Avoid', '["no onion","no garlic","no cilantro","no chili"]'),
    (51, 'Spicy', '["not spicy","mild","medium","hot"]'),
    (53, 'Spicy', '["not spicy","mild","medium","hot"]'),
    (60, 'Avoid', '["no onion","no garlic","no cilantro"]'),
    (62, 'Spicy', '["not spicy","mild","medium","hot"]'),
    (65, 'Spicy', '["not spicy","mild","medium","hot"]');

INSERT INTO setmeal
    (id, category_id, name, price, status, description, image, create_time, update_time, create_user, update_user)
VALUES
    (31, 13, 'Classic Setmeal for Two', 66.00, 1, 'Fish, rice and drinks', NULL, NOW(), NOW(), 1, 1);

INSERT INTO setmeal_dish (setmeal_id, dish_id, name, price, copies) VALUES
    (31, 51, 'Sour Cabbage Fish', 56.00, 1),
    (31, 49, 'Rice', 2.00, 2),
    (31, 46, 'Herbal Tea', 6.00, 1);
