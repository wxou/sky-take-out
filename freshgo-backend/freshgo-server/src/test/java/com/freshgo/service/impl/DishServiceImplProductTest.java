package com.freshgo.service.impl;

import com.freshgo.dto.DishDTO;
import com.freshgo.entity.Dish;
import com.freshgo.mapper.DishMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class DishServiceImplProductTest {

    @Mock
    private DishMapper dishMapper;

    @InjectMocks
    private DishServiceImpl dishService;

    @Test
    void saveShouldGenerateCompatibleFreshProductDefaults() {
        DishDTO dto = baseProduct();

        dishService.saveWithFlavor(dto);

        ArgumentCaptor<Dish> captor = ArgumentCaptor.forClass(Dish.class);
        verify(dishMapper).insert(captor.capture());
        Dish saved = captor.getValue();

        assertAll(
                () -> assertTrue(saved.getSkuCode().matches("FG-[A-F0-9]{12}")),
                () -> assertEquals("份", saved.getUnit()),
                () -> assertEquals(0, saved.getStock())
        );
    }

    @Test
    void saveShouldPreserveProvidedFreshProductAttributes() {
        DishDTO dto = baseProduct();
        dto.setSkuCode("FG-VEG-TEST-001");
        dto.setBrand("FreshGo精选");
        dto.setUnit("袋");
        dto.setNetContent("500g");
        dto.setOrigin("中国云南");
        dto.setStorageCondition("0-4℃冷藏");
        dto.setShelfLifeDays(5);
        dto.setStock(88);

        dishService.saveWithFlavor(dto);

        ArgumentCaptor<Dish> captor = ArgumentCaptor.forClass(Dish.class);
        verify(dishMapper).insert(captor.capture());
        Dish saved = captor.getValue();

        assertAll(
                () -> assertEquals("FG-VEG-TEST-001", saved.getSkuCode()),
                () -> assertEquals("FreshGo精选", saved.getBrand()),
                () -> assertEquals("袋", saved.getUnit()),
                () -> assertEquals("500g", saved.getNetContent()),
                () -> assertEquals("中国云南", saved.getOrigin()),
                () -> assertEquals("0-4℃冷藏", saved.getStorageCondition()),
                () -> assertEquals(5, saved.getShelfLifeDays()),
                () -> assertEquals(88, saved.getStock())
        );
    }

    private DishDTO baseProduct() {
        DishDTO dto = new DishDTO();
        dto.setName("测试生鲜商品");
        dto.setCategoryId(19L);
        dto.setPrice(new BigDecimal("9.90"));
        dto.setImage("https://example.com/product.png");
        return dto;
    }
}
