package com.freshgo.service.impl;

import cn.hutool.core.lang.Snowflake;
import cn.hutool.core.util.IdUtil;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.freshgo.constant.MessageConstant;
import com.freshgo.context.BaseContext;
import com.freshgo.dto.*;
import com.freshgo.entity.*;
import com.freshgo.exception.AddressBookBusinessException;
import com.freshgo.exception.OrderBusinessException;
import com.freshgo.mapper.*;
import com.freshgo.result.PageResult;
import com.freshgo.service.OrderService;
import com.freshgo.service.ShopStatusService;
import com.freshgo.utils.WeChatPayUtil;
import com.freshgo.vo.OrderPaymentVO;
import com.freshgo.vo.OrderStatisticsVO;
import com.freshgo.vo.OrderSubmitVO;
import com.freshgo.vo.OrderVO;
import com.freshgo.websocket.WebSocketServer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class OrderServiceImpl implements OrderService {

    private static final ObjectMapper objectMapper = new ObjectMapper();
    private static final Snowflake snowflake = IdUtil.getSnowflake(1, 1);

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private OrderDetailMapper orderDetailMapper;

    @Autowired
    private AddressBookMapper addressBookMapper;

    @Autowired
    private ShoppingCartMapper shoppingCartMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private WeChatPayUtil weChatPayUtil;

    @Autowired
    private WebSocketServer webSocketServer;

    @Autowired
    private ShopStatusService shopStatusService;

    // private Snowflake snowflake = IdUtil.getSnowflake(1, 1);

    /**
     * 用户下单
     *
     * @param ordersSubmitDTO
     * @return
     */
    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public OrderSubmitVO submitOrder(OrdersSubmitDTO ordersSubmitDTO) {
        Long userId = BaseContext.getCurrentId();
        String requestId = ordersSubmitDTO.getRequestId();
        if (!StringUtils.hasText(requestId)) {
            throw new OrderBusinessException(MessageConstant.ORDER_REQUEST_ID_REQUIRED);
        }

        // 已完成请求直接返回首次创建结果，重试不再依赖已被清空的购物车。
        Orders existingOrder = orderMapper.getByUserIdAndRequestId(userId, requestId);
        if (existingOrder != null) {
            return buildOrderSubmitVO(existingOrder);
        }

        shopStatusService.ensureOpen();

        //1.处理业务异常(地址簿为空,购物车数据为空)
        AddressBook addressBook = addressBookMapper.getByIdAndUserId(ordersSubmitDTO.getAddressBookId(), userId);
        if (addressBook == null) {
            //抛出业务异常
            throw new AddressBookBusinessException(MessageConstant.ADDRESS_BOOK_IS_NULL);
        }

        //查询当前用户的购物车数据
        ShoppingCart shoppingCart = new ShoppingCart();
        shoppingCart.setUserId(userId);
        List<ShoppingCart> shoppingCartList = shoppingCartMapper.list(shoppingCart);

        if (shoppingCartList == null || shoppingCartList.size() == 0) {
            // 并发的首次请求可能刚完成下单并清空购物车。强制刷新查询后，
            // 优先回放首次请求结果，避免把重复请求误报为“购物车为空”。
            Orders completedOrder = orderMapper.getByUserIdAndRequestId(userId, requestId);
            if (completedOrder != null) {
                return buildOrderSubmitVO(completedOrder);
            }
            //抛出业务异常
            throw new AddressBookBusinessException(MessageConstant.SHOPPING_CART_IS_NULL);
        }

        BigDecimal orderAmount = calculateOrderAmount(shoppingCartList);

        //2.向订单表插入一条数据
        Orders orders = new Orders();
        // 客户端金额、打包费不参与成交金额计算；可空餐具数量单独设置，避免复制到基本类型时异常。
        BeanUtils.copyProperties(ordersSubmitDTO, orders, "amount", "packAmount", "tablewareNumber");
        orders.setOrderTime(LocalDateTime.now());
        orders.setPayStatus(Orders.UN_PAID);
        orders.setStatus(Orders.PENDING_PAYMENT);
        orders.setUserId(userId);
        orders.setRequestId(requestId);
        orders.setAmount(orderAmount);
        orders.setPackAmount(0);
        orders.setTablewareNumber(ordersSubmitDTO.getTablewareNumber() == null
                ? 0 : ordersSubmitDTO.getTablewareNumber());
        orders.setDeliveryStatus(ordersSubmitDTO.getDeliveryStatus() == null
                ? 1 : ordersSubmitDTO.getDeliveryStatus());
        orders.setTablewareStatus(ordersSubmitDTO.getTablewareStatus() == null
                ? 1 : ordersSubmitDTO.getTablewareStatus());
        orders.setNumber(snowflake.nextIdStr());
        orders.setPhone(addressBook.getPhone());
        orders.setConsignee(addressBook.getConsignee());
        orders.setAddress(addressBook.getDetail());

        try {
            orderMapper.insert(orders);
        } catch (DuplicateKeyException ex) {
            // 唯一索引裁决真正的并发请求。READ_COMMITTED 保证等待首个事务
            // 提交后，这里能够读取并返回首次创建的订单。
            Orders concurrentOrder = orderMapper.getByUserIdAndRequestId(userId, requestId);
            if (concurrentOrder != null) {
                return buildOrderSubmitVO(concurrentOrder);
            }
            throw ex;
        }

        List<OrderDetail> orderDetailList = new ArrayList<>();
        for (ShoppingCart cart : shoppingCartList) {
            OrderDetail orderDetail = new OrderDetail();
            BeanUtils.copyProperties(cart, orderDetail);
            orderDetail.setOrderId(orders.getId());
            orderDetailList.add(orderDetail);
        }

        orderDetailMapper.insertBatch(orderDetailList);

        shoppingCartMapper.deleteByUserId(userId);

        return buildOrderSubmitVO(orders);
    }

    /**
     * 订单支付
     *
     * @param ordersPaymentDTO
     * @return
     */
    public OrderPaymentVO payment(OrdersPaymentDTO ordersPaymentDTO) throws Exception {
        String orderNumber = ordersPaymentDTO.getOrderNumber();
        Long userId = BaseContext.getCurrentId();
        Orders orders = orderMapper.getByNumberAndUserId(orderNumber, userId);
        if (orders == null) {
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }

        log.info("跳过微信支付，直接更新订单状态为已支付");
        int updatedRows = orderMapper.updatePaymentStatusByUserIfPending(
                Orders.TO_BE_CONFIRMED, Orders.PAID, LocalDateTime.now(), orderNumber,
                userId, Orders.PENDING_PAYMENT, Orders.UN_PAID);

        if (updatedRows == 0) {
            throw new OrderBusinessException(MessageConstant.ORDER_STATUS_ERROR);
        }

        Map<String, Object> map = new HashMap<>();
        map.put("type", 1);
        map.put("orderId", orders.getId());
        map.put("content", "订单号：" + orderNumber);

        try {
            String jsonMsg = objectMapper.writeValueAsString(map);
            webSocketServer.sendToAllClient(jsonMsg);
            log.info("来单提醒：{}", jsonMsg);
        } catch (Exception e) {
            log.error("来单提醒推送失败", e);
        }

        OrderPaymentVO vo = OrderPaymentVO.builder()
                .nonceStr(String.valueOf(System.currentTimeMillis()))
                .timeStamp(String.valueOf(System.currentTimeMillis() / 1000))
                .signType("RSA")
                .paySign("skip")
                .packageStr("prepay_id=skip")
                .build();

        return vo;
    }

    /**
     * 支付成功，修改订单状态
     *
     * @param outTradeNo
     */
    public void paySuccess(String outTradeNo) {
        int updatedRows = orderMapper.updatePaymentStatusIfPending(
                Orders.TO_BE_CONFIRMED, Orders.PAID, LocalDateTime.now(), outTradeNo,
                Orders.PENDING_PAYMENT, Orders.UN_PAID);

        Orders ordersDB = orderMapper.getByNumber(outTradeNo);
        if (ordersDB == null) {
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }
        if (updatedRows == 0) {
            if (Objects.equals(ordersDB.getStatus(), Orders.TO_BE_CONFIRMED)
                    && Objects.equals(ordersDB.getPayStatus(), Orders.PAID)) {
                log.info("重复的模拟支付回调，订单已处理：{}", outTradeNo);
                return;
            }
            throw new OrderBusinessException(MessageConstant.ORDER_STATUS_ERROR);
        }

        log.info("已支付订单状态：{}", ordersDB);

        Map<String, Object> map = new HashMap<>();
        map.put("type", 1);
        map.put("orderId", ordersDB.getId());
        map.put("content", "订单号: " + outTradeNo);

        String json;
        try {
            json = objectMapper.writeValueAsString(map);
        } catch (JsonProcessingException e) {
            throw new OrderBusinessException("消息序列化失败");
        }
        webSocketServer.sendToAllClient(json);
        log.info("来单提醒：{}", json);


//        Map map = new HashMap();
//        map.put("type", 1);// 消息类型，1表示来单提醒
//        //获取订单id
//        Orders orders=orderMapper.getByNumberAndUserId(orderNumber, userId);
//        map.put("orderId", orders.getId());
//        map.put("content", "订单号：" + orderNumber);
//
//        // 通过WebSocket实现来单提醒，向客户端浏览器推送消息
//        webSocketServer.sendToAllClient(JSON.toJSONString(map));
//        log.info("来单提醒：{}", JSON.toJSONString(map));
    }

    /**
     * 历史订单分页查询
     *
     * @param ordersPageQueryDTO
     * @return
     */
    @Override
    public PageResult historyOrders(OrdersPageQueryDTO ordersPageQueryDTO) {
        //开启分页
        PageHelper.startPage(ordersPageQueryDTO.getPage(), ordersPageQueryDTO.getPageSize());

        //设置当前用户id
        ordersPageQueryDTO.setUserId(BaseContext.getCurrentId());
        Page<Orders> page = orderMapper.pageQuery(ordersPageQueryDTO);

        // 提取所有订单ID
        List<Long> orderIds = page.stream()
                .map(Orders::getId)
                .collect(Collectors.toList());

        // 批量查询订单明细(只需1次SQL)
        Map<Long, List<OrderDetail>> orderDetailMap = new HashMap<>();
        if (!orderIds.isEmpty()) {
            List<OrderDetail> allDetails = orderDetailMapper.getByOrderIds(orderIds);
            orderDetailMap = allDetails.stream()
                    .collect(Collectors.groupingBy(OrderDetail::getOrderId));
        }

        // 组装数据
        List<OrderVO> orderVOList = new ArrayList<>();
        for (Orders orders : page) {
            OrderVO orderVO = new OrderVO();
            BeanUtils.copyProperties(orders, orderVO);
            orderVO.setOrderDetailList(orderDetailMap.getOrDefault(orders.getId(), Collections.emptyList()));
            orderVOList.add(orderVO);
        }

        return new PageResult(page.getTotal(), orderVOList);
    }

    /**
     * 订单详情
     *
     * @param id
     * @return
     */
    @Override
    public OrderVO getOrderDetail(String id) {
        // 根据订单id查询订单数据
        Orders orders = orderMapper.getById(id);
        return buildOrderDetail(orders);
    }

    @Override
    public OrderVO getUserOrderDetail(String id) {
        Orders orders = orderMapper.getByIdAndUserId(id, BaseContext.getCurrentId());
        return buildOrderDetail(orders);
    }

    /**
     * 取消订单
     * @param id
     */
    @Override
    @Transactional
    public void userCancelOrderById(String id) throws Exception {
        // 查询订单
        Orders ordersDB = orderMapper.getById(id);
        Long currentUserId = BaseContext.getCurrentId();

        // 同时校验订单归属，避免用户操作他人订单
        if (ordersDB == null || !Objects.equals(ordersDB.getUserId(), currentUserId)) {
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }
        Integer oldStatus = ordersDB.getStatus();
        if (!Objects.equals(oldStatus, Orders.PENDING_PAYMENT)
                && !Objects.equals(oldStatus, Orders.TO_BE_CONFIRMED)) {
            throw new OrderBusinessException(MessageConstant.ORDER_STATUS_ERROR);
        }

        // 待接单状态取消需要退款
        Integer payStatus = Objects.equals(oldStatus, Orders.TO_BE_CONFIRMED) ? refundStatusIfPaid(ordersDB) : null;

        int updatedRows = orderMapper.cancelOrderIfStatusMatches(
                ordersDB.getId(), currentUserId, oldStatus, Orders.CANCELLED,
                payStatus, "用户取消", LocalDateTime.now());
        ensureUpdated(updatedRows);
    }

    /**
     * 再来一单
     * @param id
     */
    @Override
    public void repetition(String id) {
        //获取当前用户id
        Long userId = BaseContext.getCurrentId();

        if (orderMapper.getByIdAndUserId(id, userId) == null) {
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }

        //查询订单详情
        List<OrderDetail> orderDetailList = orderDetailMapper.getByOrderId(Long.valueOf(id));

        //转化为购物车对象
        List<ShoppingCart> shoppingCartList = orderDetailList.stream().map(x -> {
            ShoppingCart shoppingCart = new ShoppingCart();
            //属性拷贝
            BeanUtils.copyProperties(x, shoppingCart);
            shoppingCart.setUserId(userId);
            shoppingCart.setCreateTime(LocalDateTime.now());
            return shoppingCart;
        }).collect(Collectors.toList());

        //批量加入购物车
        shoppingCartMapper.insertBatch(shoppingCartList);

    }

    /**
     * 条件搜索订单
     * @param ordersPageQueryDTO
     * @return
     */
    @Override
    public PageResult conditionSearch(OrdersPageQueryDTO ordersPageQueryDTO) {
        //开启分页
        PageHelper.startPage(ordersPageQueryDTO.getPage(), ordersPageQueryDTO.getPageSize());

        //调 mapper 查询
        Page<Orders> page = orderMapper.pageQuery(ordersPageQueryDTO);

        // 提取所有订单ID
        List<Long> orderIds = page.stream()
                .map(Orders::getId)
                .collect(Collectors.toList());

        // 批量查询订单明细(只需1次SQL)
        Map<Long, List<OrderDetail>> orderDetailMap = new HashMap<>();
        if (!orderIds.isEmpty()) {
            List<OrderDetail> allDetails = orderDetailMapper.getByOrderIds(orderIds);
            orderDetailMap = allDetails.stream()
                    .collect(Collectors.groupingBy(OrderDetail::getOrderId));
        }

        //Entity 转 VO
        List<OrderVO> orderVOList = new ArrayList<>();
        for (Orders orders : page) {
            OrderVO orderVO = new OrderVO();
            BeanUtils.copyProperties(orders, orderVO);
            orderVO.setOrderDetailList(orderDetailMap.getOrDefault(orders.getId(), Collections.emptyList()));
            orderVOList.add(orderVO);
        }

        //封装 PageResult
        return new PageResult(page.getTotal(), orderVOList);
    }

    /**
     * 各个状态的订单数量统计
     * @return
     */
    @Override
    public OrderStatisticsVO statistics() {
        //分别查询不同状态的订单数量
        Integer toBeConfirmed = orderMapper.countStatus(Orders.TO_BE_CONFIRMED);
        Integer confirmed = orderMapper.countStatus(Orders.CONFIRMED);
        Integer deliveryInProgress = orderMapper.countStatus(Orders.DELIVERY_IN_PROGRESS);

        //组装数据并返回
        return  OrderStatisticsVO.builder()
                .toBeConfirmed(toBeConfirmed)
                .confirmed(confirmed)
                .deliveryInProgress(deliveryInProgress)
                .build();
    }

    /**
     * 接单
     * @param ordersConfirmDTO
     */
    @Override
    @Transactional
    public void confirmOrder(OrdersConfirmDTO ordersConfirmDTO) {
        shopStatusService.ensureOpen();

        Orders ordersDB = orderMapper.getById(String.valueOf(ordersConfirmDTO.getId()));
        if (ordersDB == null) {
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }
        if (!Objects.equals(ordersDB.getStatus(), Orders.TO_BE_CONFIRMED)) {
            throw new OrderBusinessException(MessageConstant.ORDER_STATUS_ERROR);
        }

        int updatedRows = orderMapper.confirmOrderIfStatusMatches(
                ordersConfirmDTO.getId(), Orders.TO_BE_CONFIRMED, Orders.CONFIRMED);
        if (updatedRows == 0) {
            throw new OrderBusinessException(MessageConstant.ORDER_STATUS_ERROR);
        }
    }

    /**
     * 派送订单
     * @param id
     */
    @Override
    @Transactional
    public void deliveryOrder(String id) {
        shopStatusService.ensureOpen();

        Long orderId = Long.valueOf(id);
        Orders ordersDB = orderMapper.getById(id);
        if (ordersDB == null) {
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }
        if (!Objects.equals(ordersDB.getStatus(), Orders.CONFIRMED)) {
            throw new OrderBusinessException(MessageConstant.ORDER_STATUS_ERROR);
        }

        int updatedRows = orderMapper.updateStatusIfStatusMatches(
                orderId, Orders.CONFIRMED, Orders.DELIVERY_IN_PROGRESS, null);
        ensureUpdated(updatedRows);
    }

    /**
     * 完成订单
     * @param id
     */
    @Override
    @Transactional
    public void completeOrder(String id) {
        Long orderId = Long.valueOf(id);
        Orders ordersDB = orderMapper.getById(id);
        if (ordersDB == null) {
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }
        if (!Objects.equals(ordersDB.getStatus(), Orders.DELIVERY_IN_PROGRESS)) {
            throw new OrderBusinessException(MessageConstant.ORDER_STATUS_ERROR);
        }

        int updatedRows = orderMapper.updateStatusIfStatusMatches(
                orderId, Orders.DELIVERY_IN_PROGRESS, Orders.COMPLETED, LocalDateTime.now());
        ensureUpdated(updatedRows);
    }

    /**
     * 拒单 rejection
     * @param ordersRejectionDTO
     */
    @Override
    @Transactional
    public void rejectionOrder(OrdersRejectionDTO ordersRejectionDTO) {

        //获取订单
        Orders ordersDB = orderMapper.getById(String.valueOf(ordersRejectionDTO.getId()));

        //订单状态校验
        if (ordersDB == null) {
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }
        if (!Objects.equals(ordersDB.getStatus(), Orders.TO_BE_CONFIRMED)){
            throw new OrderBusinessException(MessageConstant.ORDER_STATUS_ERROR);
        }

        int updatedRows = orderMapper.cancelOrderByStatus(
                ordersDB.getId(), Orders.TO_BE_CONFIRMED, Orders.CANCELLED,
                refundStatusIfPaid(ordersDB), null, ordersRejectionDTO.getRejectionReason(), LocalDateTime.now());
        ensureUpdated(updatedRows);
    }

    /**
     * 管理端取消订单
     * @param ordersCancelDTO
     */
    @Override
    @Transactional
    public void adminCancelOrder(OrdersCancelDTO ordersCancelDTO) {
        //获取订单
        Orders ordersDB = orderMapper.getById(String.valueOf(ordersCancelDTO.getId()));

        //订单状态校验
        if (ordersDB == null ){
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }
        if (!isAdminCancelableStatus(ordersDB.getStatus())) {
            throw new OrderBusinessException(MessageConstant.ORDER_STATUS_ERROR);
        }

        int updatedRows = orderMapper.cancelOrderByStatus(
                ordersCancelDTO.getId(), ordersDB.getStatus(), Orders.CANCELLED,
                refundStatusIfPaid(ordersDB), ordersCancelDTO.getCancelReason(), null, LocalDateTime.now());
        ensureUpdated(updatedRows);
    }

    private Integer refundStatusIfPaid(Orders orders) {
        return Objects.equals(orders.getPayStatus(), Orders.PAID) ? Orders.REFUND : null;
    }

    private boolean isAdminCancelableStatus(Integer status) {
        return Objects.equals(status, Orders.TO_BE_CONFIRMED)
                || Objects.equals(status, Orders.CONFIRMED);
    }

    private BigDecimal calculateOrderAmount(List<ShoppingCart> shoppingCartList) {
        BigDecimal amount = BigDecimal.ZERO;
        for (ShoppingCart cart : shoppingCartList) {
            if (cart.getAmount() == null || cart.getAmount().compareTo(BigDecimal.ZERO) <= 0
                    || cart.getNumber() == null || cart.getNumber() <= 0) {
                throw new OrderBusinessException("购物车商品数据异常");
            }
            amount = amount.add(cart.getAmount().multiply(BigDecimal.valueOf(cart.getNumber())));
        }
        return amount;
    }

    private OrderSubmitVO buildOrderSubmitVO(Orders orders) {
        return OrderSubmitVO.builder()
                .id(orders.getId())
                .orderNumber(orders.getNumber())
                .orderTime(orders.getOrderTime())
                .orderAmount(orders.getAmount())
                .build();
    }

    private OrderVO buildOrderDetail(Orders orders) {
        if (orders == null) {
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }

        List<OrderDetail> orderDetailList = orderDetailMapper.getByOrderId(orders.getId());
        OrderVO orderVO = new OrderVO();
        BeanUtils.copyProperties(orders, orderVO);
        orderVO.setOrderDetailList(orderDetailList);
        return orderVO;
    }

    private void ensureUpdated(int updatedRows) {
        if (updatedRows == 0) {
            throw new OrderBusinessException(MessageConstant.ORDER_STATUS_ERROR);
        }
    }

    /**
     * 客户催单
     * @param id
     */
    @Override
    public void reminder(Long id) {
        //获取订单
        Orders ordersDB = orderMapper.getByIdAndUserId(String.valueOf(id), BaseContext.getCurrentId());

        //订单状态校验
        if (ordersDB == null ){
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }

        Map<String, Object> map = new HashMap<>();
        map.put("type", 2);
        map.put("orderId", id);
        map.put("content", "订单号：" + ordersDB.getNumber());

        try {
            webSocketServer.sendToAllClient(objectMapper.writeValueAsString(map));
        } catch (JsonProcessingException e) {
            log.error("催单消息序列化失败", e);
        }
    }

}

