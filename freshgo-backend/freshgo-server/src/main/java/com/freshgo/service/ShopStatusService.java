package com.freshgo.service;

/**
 * 店铺营业状态服务
 */
public interface ShopStatusService {

    /**
     * 设置当天店铺营业状态
     */
    void setStatus(Integer status);

    /**
     * 获取当天有效的店铺营业状态
     */
    Integer getStatus();

    /**
     * 校验当前是否允许创建新的履约操作
     */
    void ensureOpen();

    /**
     * 每日打烊时关闭店铺
     */
    void closeForNewDay();
}
