package com.freshgo.service.impl;

import com.freshgo.constant.MessageConstant;
import com.freshgo.constant.StatusConstant;
import com.freshgo.exception.OrderBusinessException;
import com.freshgo.service.ShopStatusService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Objects;

@Service
public class ShopStatusServiceImpl implements ShopStatusService {

    private static final String SHOP_STATUS_KEY = "SHOP_STATUS";
    private static final String SHOP_STATUS_DATE_KEY = "SHOP_STATUS_DATE";
    private static final ZoneId BUSINESS_ZONE_ID = ZoneId.of("Asia/Shanghai");

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Override
    public void setStatus(Integer status) {
        if (!StatusConstant.ENABLE.equals(status) && !StatusConstant.DISABLE.equals(status)) {
            throw new OrderBusinessException(MessageConstant.SHOP_STATUS_INVALID);
        }

        redisTemplate.opsForValue().set(SHOP_STATUS_KEY, status);
        redisTemplate.opsForValue().set(SHOP_STATUS_DATE_KEY, currentBusinessDate().toString());
    }

    @Override
    public Integer getStatus() {
        Object status = redisTemplate.opsForValue().get(SHOP_STATUS_KEY);
        Object statusDate = redisTemplate.opsForValue().get(SHOP_STATUS_DATE_KEY);

        if (!Objects.equals(currentBusinessDate().toString(), statusDate)
                || !StatusConstant.ENABLE.equals(status)) {
            return StatusConstant.DISABLE;
        }
        return StatusConstant.ENABLE;
    }

    @Override
    public void ensureOpen() {
        if (!StatusConstant.ENABLE.equals(getStatus())) {
            throw new OrderBusinessException(MessageConstant.SHOP_CLOSED);
        }
    }

    @Override
    public void closeForNewDay() {
        setStatus(StatusConstant.DISABLE);
    }

    private LocalDate currentBusinessDate() {
        return LocalDate.now(BUSINESS_ZONE_ID);
    }
}
