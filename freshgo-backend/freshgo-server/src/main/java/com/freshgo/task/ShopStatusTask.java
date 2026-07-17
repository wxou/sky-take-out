package com.freshgo.task;

import com.freshgo.service.ShopStatusService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class ShopStatusTask {

    @Autowired
    private ShopStatusService shopStatusService;

    /**
     * 每日零点自动打烊，恢复营业由管理端手动操作。
     */
    @Scheduled(cron = "0 0 0 * * ?", zone = "Asia/Shanghai")
    public void closeShopAtMidnight() {
        shopStatusService.closeForNewDay();
        log.info("店铺已自动打烊");
    }
}
