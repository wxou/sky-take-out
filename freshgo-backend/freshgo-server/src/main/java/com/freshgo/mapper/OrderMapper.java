package com.freshgo.mapper;

import com.github.pagehelper.Page;
import com.freshgo.dto.GoodsSalesDTO;
import com.freshgo.dto.OrdersPageQueryDTO;
import com.freshgo.entity.Orders;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Mapper
public interface OrderMapper {
    /**
     * 插入订单数据
     * @param orders
     */
    void insert(Orders orders);

    /**
     * 根据订单号查询订单
     * @param orderNumber
     */
    @Select("select * from orders where number = #{orderNumber}")
    Orders getByNumber(String orderNumber);

    @Select("select * from orders where number = #{orderNumber} and user_id = #{userId}")
    Orders getByNumberAndUserId(@Param("orderNumber") String orderNumber, @Param("userId") Long userId);

    @Select("select * from orders where user_id = #{userId} and request_id = #{requestId}")
    @Options(useCache = false, flushCache = Options.FlushCachePolicy.TRUE)
    Orders getByUserIdAndRequestId(@Param("userId") Long userId, @Param("requestId") String requestId);

    /**
     * 修改订单信息
     * @param orders
     */
    void update(Orders orders);

    /**
     * 将待接单订单原子地更新为已接单
     *
     * @return 受影响行数
     */
    int confirmOrderIfStatusMatches(@Param("id") Long id,
                                    @Param("oldStatus") Integer oldStatus,
                                    @Param("newStatus") Integer newStatus);

    /**
     * 按原状态原子地更新订单状态
     *
     * @return 受影响行数
     */
    int updateStatusIfStatusMatches(@Param("id") Long id,
                                    @Param("oldStatus") Integer oldStatus,
                                    @Param("newStatus") Integer newStatus,
                                    @Param("deliveryTime") LocalDateTime deliveryTime);

    /**
     * 按用户归属和原状态原子地取消订单
     *
     * @return 受影响行数
     */
    int cancelOrderIfStatusMatches(@Param("id") Long id,
                                   @Param("userId") Long userId,
                                   @Param("oldStatus") Integer oldStatus,
                                   @Param("newStatus") Integer newStatus,
                                   @Param("payStatus") Integer payStatus,
                                   @Param("cancelReason") String cancelReason,
                                   @Param("cancelTime") LocalDateTime cancelTime);

    /**
     * 按原状态原子地取消订单
     *
     * @return 受影响行数
     */
    int cancelOrderByStatus(@Param("id") Long id,
                            @Param("oldStatus") Integer oldStatus,
                            @Param("newStatus") Integer newStatus,
                            @Param("payStatus") Integer payStatus,
                            @Param("cancelReason") String cancelReason,
                            @Param("rejectionReason") String rejectionReason,
                            @Param("cancelTime") LocalDateTime cancelTime);


    /**
     * 仅当订单仍处于待支付、未支付状态时完成模拟支付
     *
     * @return 受影响行数
     */
    @Update("update orders set status = #{newOrderStatus}, pay_status = #{newPayStatus}, " +
            "checkout_time = #{checkOutTime} where number = #{orderNumber} " +
            "and status = #{oldOrderStatus} and pay_status = #{oldPayStatus}")
    int updatePaymentStatusIfPending(@Param("newOrderStatus") Integer newOrderStatus,
                                     @Param("newPayStatus") Integer newPayStatus,
                                     @Param("checkOutTime") LocalDateTime checkOutTime,
                                     @Param("orderNumber") String orderNumber,
                                     @Param("oldOrderStatus") Integer oldOrderStatus,
                                     @Param("oldPayStatus") Integer oldPayStatus);

    @Update("update orders set status = #{newOrderStatus}, pay_status = #{newPayStatus}, " +
            "checkout_time = #{checkOutTime} where number = #{orderNumber} and user_id = #{userId} " +
            "and status = #{oldOrderStatus} and pay_status = #{oldPayStatus}")
    int updatePaymentStatusByUserIfPending(@Param("newOrderStatus") Integer newOrderStatus,
                                           @Param("newPayStatus") Integer newPayStatus,
                                           @Param("checkOutTime") LocalDateTime checkOutTime,
                                           @Param("orderNumber") String orderNumber,
                                           @Param("userId") Long userId,
                                           @Param("oldOrderStatus") Integer oldOrderStatus,
                                           @Param("oldPayStatus") Integer oldPayStatus);

    /**
     * 分页查询订单
     * @param ordersPageQueryDTO
     * @return
     */
    Page<Orders> pageQuery(OrdersPageQueryDTO ordersPageQueryDTO);

    /**
     * 根据id查询订单
     * @param id
     * @return
     */
    @Select("select * from orders where id = #{id}")
    Orders getById(String id);

    @Select("select * from orders where id = #{id} and user_id = #{userId}")
    Orders getByIdAndUserId(@Param("id") String id, @Param("userId") Long userId);

    /**
     * 根据状态统计订单数量
     * @param  status
     * @return
     */
    @Select("select count(id) from orders where status = #{status}")
    Integer countStatus(Integer status);


    @Select("select * from orders where status = #{status} and order_time < #{orderTime}")
    List<Orders> getByStatusAndOrderTimeLT(Integer status, LocalDateTime orderTime);

    @Update("update orders set status = #{status}, cancel_reason = #{cancelReason}, cancel_time = #{cancelTime} where status = #{oldStatus} and order_time < #{orderTime}")
    void batchUpdateStatusByOrderTimeLT(@Param("status") Integer status, @Param("cancelReason") String cancelReason, @Param("cancelTime") LocalDateTime cancelTime, @Param("oldStatus") Integer oldStatus, @Param("orderTime") LocalDateTime orderTime);

    @Update("update orders set status = #{status} where status = #{oldStatus} and order_time < #{orderTime}")
    void batchUpdateByStatusAndOrderTimeLT(@Param("status") Integer status, @Param("oldStatus") Integer oldStatus, @Param("orderTime") LocalDateTime orderTime);

    /**
     * 根据动态条件统计营业额数据
     * @param map
     * @return
     */
    Double sumByMap( Map map);

    /**
     * 根据动态条件统计订单数量
     * @param map
     * @return
     */
    Integer countByMap(Map map);

    /**
     * 统计直到时间区域内销量排名top10
     * @param begin
     * @param end
     * @return
     */
    List<GoodsSalesDTO> getSalesTop10(LocalDateTime begin, LocalDateTime end);

    @Select("SELECT DATE(order_time) AS date, IFNULL(SUM(amount), 0) AS amount FROM orders WHERE order_time >= #{begin} AND order_time <= #{end} AND status = #{status} GROUP BY DATE(order_time) ORDER BY DATE(order_time)")
    List<Map<String, Object>> sumGroupByDate(@Param("begin") LocalDateTime begin, @Param("end") LocalDateTime end, @Param("status") Integer status);

    @Select("SELECT DATE(order_time) AS date, COUNT(id) AS count FROM orders WHERE order_time >= #{begin} AND order_time <= #{end} GROUP BY DATE(order_time) ORDER BY DATE(order_time)")
    List<Map<String, Object>> countGroupByDate(@Param("begin") LocalDateTime begin, @Param("end") LocalDateTime end);

    @Select("SELECT DATE(order_time) AS date, COUNT(id) AS count FROM orders WHERE order_time >= #{begin} AND order_time <= #{end} AND status = #{status} GROUP BY DATE(order_time) ORDER BY DATE(order_time)")
    List<Map<String, Object>> countByStatusGroupByDate(@Param("begin") LocalDateTime begin, @Param("end") LocalDateTime end, @Param("status") Integer status);
}
