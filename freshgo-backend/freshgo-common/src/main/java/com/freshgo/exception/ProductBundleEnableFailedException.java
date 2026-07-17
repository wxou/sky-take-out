package com.freshgo.exception;

/**
 * 套餐启用失败异常
 */
public class ProductBundleEnableFailedException extends BaseException {

    public ProductBundleEnableFailedException(){}

    public ProductBundleEnableFailedException(String msg){
        super(msg);
    }
}
