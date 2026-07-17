package com.freshgo.service;

import com.freshgo.vo.BusinessDataVO;
import com.freshgo.vo.ProductOverviewVO;
import com.freshgo.vo.OrderOverViewVO;
import com.freshgo.vo.ProductBundleOverviewVO;
import java.time.LocalDateTime;

public interface WorkspaceService {

    /**
     * 根据时间段统计营业数据
     * @param begin
     * @param end
     * @return
     */
    BusinessDataVO getBusinessData(LocalDateTime begin, LocalDateTime end);

    /**
     * 查询订单管理数据
     * @return
     */
    OrderOverViewVO getOrderOverView();

    /**
     * 查询菜品总览
     * @return
     */
    ProductOverviewVO getDishOverView();

    /**
     * 查询套餐总览
     * @return
     */
    ProductBundleOverviewVO getSetmealOverView();

}
