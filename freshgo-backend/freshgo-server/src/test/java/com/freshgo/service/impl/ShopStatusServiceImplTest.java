package com.freshgo.service.impl;

import com.freshgo.constant.StatusConstant;
import com.freshgo.exception.OrderBusinessException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.time.LocalDate;
import java.time.ZoneId;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ShopStatusServiceImplTest {

    private static final String SHOP_STATUS_KEY = "SHOP_STATUS";
    private static final String SHOP_STATUS_DATE_KEY = "SHOP_STATUS_DATE";
    private static final ZoneId BUSINESS_ZONE_ID = ZoneId.of("Asia/Shanghai");

    @Mock
    private RedisTemplate<String, Object> redisTemplate;

    @Mock
    private ValueOperations<String, Object> valueOperations;

    @InjectMocks
    private ShopStatusServiceImpl shopStatusService;

    @BeforeEach
    void setUp() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
    }

    @Test
    void ensureOpenShouldPassWhenShopIsOpenToday() {
        mockStatus(StatusConstant.ENABLE, today());

        assertDoesNotThrow(() -> shopStatusService.ensureOpen());
        assertEquals(StatusConstant.ENABLE, shopStatusService.getStatus());
    }

    @Test
    void ensureOpenShouldRejectWhenShopIsClosed() {
        mockStatus(StatusConstant.DISABLE, today());

        assertThrows(OrderBusinessException.class, () -> shopStatusService.ensureOpen());
        assertEquals(StatusConstant.DISABLE, shopStatusService.getStatus());
    }

    @Test
    void ensureOpenShouldRejectWhenStatusIsMissing() {
        mockStatus(null, null);

        assertThrows(OrderBusinessException.class, () -> shopStatusService.ensureOpen());
        assertEquals(StatusConstant.DISABLE, shopStatusService.getStatus());
    }

    @Test
    void ensureOpenShouldRejectWhenBusinessDateIsStale() {
        mockStatus(StatusConstant.ENABLE, today().minusDays(1));

        assertThrows(OrderBusinessException.class, () -> shopStatusService.ensureOpen());
        assertEquals(StatusConstant.DISABLE, shopStatusService.getStatus());
    }

    @Test
    void closeForNewDayShouldWriteClosedStatusForToday() {
        shopStatusService.closeForNewDay();

        verify(valueOperations).set(SHOP_STATUS_KEY, StatusConstant.DISABLE);
        verify(valueOperations).set(SHOP_STATUS_DATE_KEY, today().toString());
    }

    private void mockStatus(Integer status, LocalDate date) {
        when(valueOperations.get(SHOP_STATUS_KEY)).thenReturn(status);
        when(valueOperations.get(SHOP_STATUS_DATE_KEY)).thenReturn(date == null ? null : date.toString());
    }

    private LocalDate today() {
        return LocalDate.now(BUSINESS_ZONE_ID);
    }
}
