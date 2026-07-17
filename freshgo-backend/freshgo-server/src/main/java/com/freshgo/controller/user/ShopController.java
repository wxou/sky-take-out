package com.freshgo.controller.user;

import com.freshgo.result.Result;
import com.freshgo.service.ShopStatusService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController("userShopController")
@RequestMapping("/user/shop")
@Api(tags = "店铺相关接口")
@Slf4j
public class ShopController {

    @Autowired
    private ShopStatusService shopStatusService;

    @GetMapping("/status")
    @ApiOperation("获取店铺营业状态")
    public Result<Integer> getStatus(){
        Integer status = shopStatusService.getStatus();
        log.info("获取店铺营业状态: {}",status==1? "营业中":"打烊中");
        return Result.success(status);
    }

}
