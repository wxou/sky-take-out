package com.freshgo.service.impl;

import com.freshgo.context.BaseContext;
import com.freshgo.dto.OrdersConfirmDTO;
import com.freshgo.dto.OrdersPaymentDTO;
import com.freshgo.entity.Orders;
import com.freshgo.exception.OrderBusinessException;
import com.freshgo.mapper.OrderMapper;
import com.freshgo.service.ShopStatusService;
import com.freshgo.vo.OrderPaymentVO;
import com.freshgo.websocket.WebSocketServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplConcurrencyTest {

    private static final Long ORDER_ID = 1001L;
    private static final Long USER_ID = 2001L;

    @Mock
    private OrderMapper orderMapper;

    @Mock
    private WebSocketServer webSocketServer;

    @Mock
    private ShopStatusService shopStatusService;

    @InjectMocks
    private OrderServiceImpl orderService;

    @AfterEach
    void clearContext() {
        BaseContext.removeCurrentId();
    }

    @Test
    void confirmOrderShouldSucceedWhenOrderIsStillPendingConfirmation() {
        Orders order = order(Orders.TO_BE_CONFIRMED, USER_ID);
        OrdersConfirmDTO dto = confirmDTO();
        when(orderMapper.getById(String.valueOf(ORDER_ID))).thenReturn(order);
        when(orderMapper.confirmOrderIfStatusMatches(
                ORDER_ID, Orders.TO_BE_CONFIRMED, Orders.CONFIRMED)).thenReturn(1);

        assertDoesNotThrow(() -> orderService.confirmOrder(dto));

        verify(orderMapper).confirmOrderIfStatusMatches(
                ORDER_ID, Orders.TO_BE_CONFIRMED, Orders.CONFIRMED);
    }

    @Test
    void confirmOrderShouldFailWhenConcurrentRequestChangedStatus() {
        Orders order = order(Orders.TO_BE_CONFIRMED, USER_ID);
        when(orderMapper.getById(String.valueOf(ORDER_ID))).thenReturn(order);
        when(orderMapper.confirmOrderIfStatusMatches(
                ORDER_ID, Orders.TO_BE_CONFIRMED, Orders.CONFIRMED)).thenReturn(0);

        assertThrows(OrderBusinessException.class,
                () -> orderService.confirmOrder(confirmDTO()));
    }

    @Test
    void confirmOrderShouldRejectWhenShopIsClosedBeforeQueryingOrder() {
        doThrow(new OrderBusinessException("店铺已打烊，暂不支持该操作"))
                .when(shopStatusService).ensureOpen();

        assertThrows(OrderBusinessException.class, () -> orderService.confirmOrder(confirmDTO()));

        verify(orderMapper, never()).getById(String.valueOf(ORDER_ID));
        verify(orderMapper, never()).confirmOrderIfStatusMatches(any(), any(), any());
    }

    @Test
    void deliveryOrderShouldRejectWhenShopIsClosedBeforeQueryingOrder() {
        doThrow(new OrderBusinessException("店铺已打烊，暂不支持该操作"))
                .when(shopStatusService).ensureOpen();

        assertThrows(OrderBusinessException.class,
                () -> orderService.deliveryOrder(String.valueOf(ORDER_ID)));

        verify(orderMapper, never()).getById(String.valueOf(ORDER_ID));
        verify(orderMapper, never()).updateStatusIfStatusMatches(any(), any(), any(), any());
    }

    @Test
    void cancelPendingConfirmationOrderShouldSetRefundStatus() {
        BaseContext.setCurrentId(USER_ID);
        Orders order = order(Orders.TO_BE_CONFIRMED, USER_ID);
        order.setPayStatus(Orders.PAID);
        when(orderMapper.getById(String.valueOf(ORDER_ID))).thenReturn(order);
        when(orderMapper.cancelOrderIfStatusMatches(
                eq(ORDER_ID), eq(USER_ID), eq(Orders.TO_BE_CONFIRMED),
                eq(Orders.CANCELLED), eq(Orders.REFUND), eq("用户取消"),
                any(LocalDateTime.class))).thenReturn(1);

        assertDoesNotThrow(() -> orderService.userCancelOrderById(String.valueOf(ORDER_ID)));

        verify(orderMapper).cancelOrderIfStatusMatches(
                eq(ORDER_ID), eq(USER_ID), eq(Orders.TO_BE_CONFIRMED),
                eq(Orders.CANCELLED), eq(Orders.REFUND), eq("用户取消"),
                any(LocalDateTime.class));
    }

    @Test
    void cancelPendingPaymentOrderShouldKeepPayStatus() {
        BaseContext.setCurrentId(USER_ID);
        Orders order = order(Orders.PENDING_PAYMENT, USER_ID);
        when(orderMapper.getById(String.valueOf(ORDER_ID))).thenReturn(order);
        when(orderMapper.cancelOrderIfStatusMatches(
                eq(ORDER_ID), eq(USER_ID), eq(Orders.PENDING_PAYMENT),
                eq(Orders.CANCELLED), isNull(), eq("用户取消"),
                any(LocalDateTime.class))).thenReturn(1);

        assertDoesNotThrow(() -> orderService.userCancelOrderById(String.valueOf(ORDER_ID)));

        verify(orderMapper).cancelOrderIfStatusMatches(
                eq(ORDER_ID), eq(USER_ID), eq(Orders.PENDING_PAYMENT),
                eq(Orders.CANCELLED), isNull(), eq("用户取消"),
                any(LocalDateTime.class));
    }

    @Test
    void cancelOrderShouldFailWhenOrderDoesNotBelongToCurrentUser() {
        BaseContext.setCurrentId(USER_ID);
        Orders order = order(Orders.TO_BE_CONFIRMED, USER_ID + 1);
        when(orderMapper.getById(String.valueOf(ORDER_ID))).thenReturn(order);

        assertThrows(OrderBusinessException.class,
                () -> orderService.userCancelOrderById(String.valueOf(ORDER_ID)));

        verify(orderMapper, never()).cancelOrderIfStatusMatches(
                any(), any(), any(), any(), any(), any(), any());
    }

    @Test
    void cancelOrderShouldFailWhenOrderDoesNotExist() {
        BaseContext.setCurrentId(USER_ID);
        when(orderMapper.getById(String.valueOf(ORDER_ID))).thenReturn(null);

        assertThrows(OrderBusinessException.class,
                () -> orderService.userCancelOrderById(String.valueOf(ORDER_ID)));

        verify(orderMapper, never()).cancelOrderIfStatusMatches(
                any(), any(), any(), any(), any(), any(), any());
    }

    @Test
    void cancelOrderShouldFailWhenConcurrentRequestChangedStatus() {
        BaseContext.setCurrentId(USER_ID);
        Orders order = order(Orders.TO_BE_CONFIRMED, USER_ID);
        order.setPayStatus(Orders.PAID);
        when(orderMapper.getById(String.valueOf(ORDER_ID))).thenReturn(order);
        when(orderMapper.cancelOrderIfStatusMatches(
                eq(ORDER_ID), eq(USER_ID), eq(Orders.TO_BE_CONFIRMED),
                eq(Orders.CANCELLED), eq(Orders.REFUND), eq("用户取消"),
                any(LocalDateTime.class))).thenReturn(0);

        assertThrows(OrderBusinessException.class,
                () -> orderService.userCancelOrderById(String.valueOf(ORDER_ID)));
    }

    @Test
    void paymentShouldUpdatePendingOrderAndReturnSimulatedPaymentData() {
        BaseContext.setCurrentId(USER_ID);
        Orders paidOrder = paidOrder();
        when(orderMapper.getByNumberAndUserId(paidOrder.getNumber(), USER_ID)).thenReturn(paidOrder);
        when(orderMapper.updatePaymentStatusByUserIfPending(
                eq(Orders.TO_BE_CONFIRMED), eq(Orders.PAID), any(LocalDateTime.class),
                eq(paidOrder.getNumber()), eq(USER_ID), eq(Orders.PENDING_PAYMENT), eq(Orders.UN_PAID)))
                .thenReturn(1);

        OrderPaymentVO result = assertDoesNotThrow(() -> orderService.payment(paymentDTO()));

        assertEquals("skip", result.getPaySign());
        assertEquals("prepay_id=skip", result.getPackageStr());
        verify(webSocketServer).sendToAllClient(any(String.class));
    }

    @Test
    void paymentShouldNotReviveCancelledOrder() {
        BaseContext.setCurrentId(USER_ID);
        Orders cancelledOrder = order(Orders.CANCELLED, USER_ID);
        cancelledOrder.setNumber("ORDER-1001");
        cancelledOrder.setPayStatus(Orders.UN_PAID);
        when(orderMapper.getByNumberAndUserId(cancelledOrder.getNumber(), USER_ID)).thenReturn(cancelledOrder);
        when(orderMapper.updatePaymentStatusByUserIfPending(
                eq(Orders.TO_BE_CONFIRMED), eq(Orders.PAID), any(LocalDateTime.class),
                eq(cancelledOrder.getNumber()), eq(USER_ID), eq(Orders.PENDING_PAYMENT), eq(Orders.UN_PAID)))
                .thenReturn(0);

        assertThrows(OrderBusinessException.class, () -> orderService.payment(paymentDTO()));

        verify(webSocketServer, never()).sendToAllClient(any(String.class));
    }

    @Test
    void paySuccessShouldUpdatePendingOrderAndPushOnce() {
        Orders paidOrder = paidOrder();
        when(orderMapper.updatePaymentStatusIfPending(
                eq(Orders.TO_BE_CONFIRMED), eq(Orders.PAID), any(LocalDateTime.class),
                eq(paidOrder.getNumber()), eq(Orders.PENDING_PAYMENT), eq(Orders.UN_PAID)))
                .thenReturn(1);
        when(orderMapper.getByNumber(paidOrder.getNumber())).thenReturn(paidOrder);

        assertDoesNotThrow(() -> orderService.paySuccess(paidOrder.getNumber()));

        verify(webSocketServer).sendToAllClient(any(String.class));
    }

    @Test
    void repeatedPaySuccessShouldBeIdempotentAndNotPushAgain() {
        Orders paidOrder = paidOrder();
        when(orderMapper.updatePaymentStatusIfPending(
                eq(Orders.TO_BE_CONFIRMED), eq(Orders.PAID), any(LocalDateTime.class),
                eq(paidOrder.getNumber()), eq(Orders.PENDING_PAYMENT), eq(Orders.UN_PAID)))
                .thenReturn(0);
        when(orderMapper.getByNumber(paidOrder.getNumber())).thenReturn(paidOrder);

        assertDoesNotThrow(() -> orderService.paySuccess(paidOrder.getNumber()));

        verify(webSocketServer, never()).sendToAllClient(any(String.class));
    }

    @Test
    void paySuccessShouldFailWhenOrderDoesNotExist() {
        String orderNumber = "ORDER-1001";
        when(orderMapper.updatePaymentStatusIfPending(
                eq(Orders.TO_BE_CONFIRMED), eq(Orders.PAID), any(LocalDateTime.class),
                eq(orderNumber), eq(Orders.PENDING_PAYMENT), eq(Orders.UN_PAID)))
                .thenReturn(0);
        when(orderMapper.getByNumber(orderNumber)).thenReturn(null);

        assertThrows(OrderBusinessException.class, () -> orderService.paySuccess(orderNumber));

        verify(webSocketServer, never()).sendToAllClient(any(String.class));
    }

    @Test
    void paySuccessShouldFailWhenOrderWasCancelled() {
        Orders cancelledOrder = order(Orders.CANCELLED, USER_ID);
        cancelledOrder.setNumber("ORDER-1001");
        cancelledOrder.setPayStatus(Orders.UN_PAID);
        when(orderMapper.updatePaymentStatusIfPending(
                eq(Orders.TO_BE_CONFIRMED), eq(Orders.PAID), any(LocalDateTime.class),
                eq(cancelledOrder.getNumber()), eq(Orders.PENDING_PAYMENT), eq(Orders.UN_PAID)))
                .thenReturn(0);
        when(orderMapper.getByNumber(cancelledOrder.getNumber())).thenReturn(cancelledOrder);

        assertThrows(OrderBusinessException.class,
                () -> orderService.paySuccess(cancelledOrder.getNumber()));

        verify(webSocketServer, never()).sendToAllClient(any(String.class));
    }

    private Orders order(Integer status, Long userId) {
        Orders order = new Orders();
        order.setId(ORDER_ID);
        order.setStatus(status);
        order.setUserId(userId);
        return order;
    }

    private OrdersConfirmDTO confirmDTO() {
        OrdersConfirmDTO dto = new OrdersConfirmDTO();
        dto.setId(ORDER_ID);
        return dto;
    }

    private OrdersPaymentDTO paymentDTO() {
        OrdersPaymentDTO dto = new OrdersPaymentDTO();
        dto.setOrderNumber("ORDER-1001");
        dto.setPayMethod(1);
        return dto;
    }

    private Orders paidOrder() {
        Orders order = order(Orders.TO_BE_CONFIRMED, USER_ID);
        order.setNumber("ORDER-1001");
        order.setPayStatus(Orders.PAID);
        return order;
    }
}
