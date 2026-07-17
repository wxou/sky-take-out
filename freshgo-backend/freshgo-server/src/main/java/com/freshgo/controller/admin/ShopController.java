package com.freshgo.controller.admin;

import com.freshgo.result.Result;
import com.freshgo.service.ShopStatusService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.NotNull;

@RestController("adminShopController")
@RequestMapping("/admin/shop")
@Api(tags = "店铺相关接口")
@Slf4j
@Validated
public class ShopController {

    @Autowired
    private ShopStatusService shopStatusService;

    /**
     * 设置店铺营业状态
     * @param status
     * @return
     */
    @PutMapping("/{status}")
    @ApiOperation("设置店铺营业状态")
    public Result setStatus(@PathVariable @NotNull(message = "营业状态不能为空") Integer status) {
        log.info("设置店铺营业状态:{}", status==1 ? "营业中":"打烊中");
        shopStatusService.setStatus(status);
        return Result.success();
    }

    @GetMapping("/status")
    @ApiOperation("获取店铺营业状态")
    public Result<Integer> getStatus(){
        Integer status = shopStatusService.getStatus();
        log.info("获取店铺营业状态: {}",status==1? "营业中":"打烊中");
        return Result.success(status);
    }

}
