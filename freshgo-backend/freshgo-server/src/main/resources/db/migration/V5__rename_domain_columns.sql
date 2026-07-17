ALTER TABLE product_specification
    CHANGE COLUMN dish_id product_id bigint NOT NULL COMMENT 'product id',
    RENAME INDEX idx_dish_flavor_dish_id TO idx_product_specification_product_id;

ALTER TABLE product_bundle_item
    CHANGE COLUMN setmeal_id product_bundle_id bigint DEFAULT NULL COMMENT 'product bundle id',
    CHANGE COLUMN dish_id product_id bigint DEFAULT NULL COMMENT 'product id',
    RENAME INDEX idx_setmeal_dish_setmeal_id TO idx_product_bundle_item_bundle_id,
    RENAME INDEX idx_setmeal_dish_dish_id TO idx_product_bundle_item_product_id;

ALTER TABLE order_detail
    CHANGE COLUMN dish_id product_id bigint DEFAULT NULL COMMENT 'product id',
    CHANGE COLUMN setmeal_id product_bundle_id bigint DEFAULT NULL COMMENT 'product bundle id',
    CHANGE COLUMN dish_flavor product_specification varchar(50) DEFAULT NULL COMMENT 'selected product specification';

ALTER TABLE shopping_cart
    CHANGE COLUMN dish_id product_id bigint DEFAULT NULL COMMENT 'product id',
    CHANGE COLUMN setmeal_id product_bundle_id bigint DEFAULT NULL COMMENT 'product bundle id',
    CHANGE COLUMN dish_flavor product_specification varchar(50) DEFAULT NULL COMMENT 'selected product specification';
