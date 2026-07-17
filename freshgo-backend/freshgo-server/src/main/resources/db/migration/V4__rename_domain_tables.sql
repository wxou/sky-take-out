RENAME TABLE
    category TO product_category,
    dish TO product,
    dish_flavor TO product_specification,
    employee TO staff,
    setmeal TO product_bundle,
    setmeal_dish TO product_bundle_item;

ALTER TABLE product
    RENAME INDEX uk_dish_sku_code TO uk_product_sku_code,
    RENAME INDEX idx_dish_stock TO idx_product_stock;
