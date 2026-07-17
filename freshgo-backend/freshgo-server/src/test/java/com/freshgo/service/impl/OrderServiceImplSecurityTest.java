package com.freshgo.service.impl;

import com.freshgo.context.BaseContext;
import com.freshgo.dto.OrdersPaymentDTO;
import com.freshgo.dto.OrdersSubmitDTO;
import com.freshgo.entity.AddressBook;
import com.freshgo.entity.Orders;
import com.freshgo.entity.ShoppingCart;
import com.freshgo.exception.OrderBusinessException;
import com.freshgo.mapper.AddressBookMapper;
import com.freshgo.mapper.OrderDetailMapper;
import com.freshgo.mapper.OrderMapper;
import com.freshgo.mapper.ShoppingCartMapper;
import com.freshgo.service.ShopStatusService;
import com.freshgo.vo.OrderSubmitVO;
import com.freshgo.websocket.WebSocketServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DuplicateKeyException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplSecurityTest {

    private static final Long USER_ID = 2001L;
    private static final Long ORDER_ID = 1001L;
    private static final Long ADDRESS_ID = 3001L;

    @Mock
    private OrderMapper orderMapper;

    @Mock
    private OrderDetailMapper orderDetailMapper;

    @Mock
    private AddressBookMapper addressBookMapper;

    @Mock
    private ShoppingCartMapper shoppingCartMapper;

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
    void paymentShouldRejectAnotherUsersOrder() {
        BaseContext.setCurrentId(USER_ID);
        when(orderMapper.getByNumberAndUserId("ORDER-1001", USER_ID)).thenReturn(null);

        assertThrows(OrderBusinessException.class, () -> orderService.payment(paymentDTO()));

        verify(orderMapper, never()).updatePaymentStatusByUserIfPending(
                any(), any(), any(), any(), any(), any(), any());
    }

    @Test
    void userOrderDetailShouldRejectAnotherUsersOrder() {
        BaseContext.setCurrentId(USER_ID);
        when(orderMapper.getByIdAndUserId(String.valueOf(ORDER_ID), USER_ID)).thenReturn(null);

        assertThrows(OrderBusinessException.class,
                () -> orderService.getUserOrderDetail(String.valueOf(ORDER_ID)));

        verify(orderDetailMapper, never()).getByOrderId(any());
    }

    @Test
    void repetitionShouldRejectAnotherUsersOrder() {
        BaseContext.setCurrentId(USER_ID);
        when(orderMapper.getByIdAndUserId(String.valueOf(ORDER_ID), USER_ID)).thenReturn(null);

        assertThrows(OrderBusinessException.class,
                () -> orderService.repetition(String.valueOf(ORDER_ID)));

        verify(orderDetailMapper, never()).getByOrderId(any());
        verify(shoppingCartMapper, never()).insertBatch(anyList());
    }

    @Test
    void reminderShouldRejectAnotherUsersOrder() {
        BaseContext.setCurrentId(USER_ID);
        when(orderMapper.getByIdAndUserId(String.valueOf(ORDER_ID), USER_ID)).thenReturn(null);

        assertThrows(OrderBusinessException.class, () -> orderService.reminder(ORDER_ID));

        verify(webSocketServer, never()).sendToAllClient(any());
    }

    @Test
    void submitOrderShouldCalculateAmountOnServerAndIgnoreClientValues() {
        BaseContext.setCurrentId(USER_ID);
        AddressBook addressBook = new AddressBook();
        addressBook.setId(ADDRESS_ID);
        addressBook.setUserId(USER_ID);
        addressBook.setPhone("13800000000");
        addressBook.setConsignee("测试用户");
        addressBook.setDetail("测试地址");

        ShoppingCart cart = new ShoppingCart();
        cart.setAmount(new BigDecimal("12.50"));
        cart.setNumber(2);
        cart.setProductId(1L);
        cart.setName("测试菜品");

        when(addressBookMapper.getByIdAndUserId(ADDRESS_ID, USER_ID)).thenReturn(addressBook);
        when(shoppingCartMapper.list(any(ShoppingCart.class))).thenReturn(List.of(cart));
        doAnswer(invocation -> {
            Orders order = invocation.getArgument(0);
            order.setId(ORDER_ID);
            return null;
        }).when(orderMapper).insert(any(Orders.class));

        orderService.submitOrder(submitDTO());

        ArgumentCaptor<Orders> orderCaptor = ArgumentCaptor.forClass(Orders.class);
        verify(orderMapper).insert(orderCaptor.capture());
        Orders savedOrder = orderCaptor.getValue();
        assertEquals(0, new BigDecimal("25.00").compareTo(savedOrder.getAmount()));
        assertEquals(0, savedOrder.getPackAmount());
        assertEquals(1, savedOrder.getDeliveryStatus());
        assertEquals(1, savedOrder.getTablewareStatus());
        verify(addressBookMapper).getByIdAndUserId(ADDRESS_ID, USER_ID);
        verify(shoppingCartMapper).deleteByUserId(USER_ID);
    }

    @Test
    void submitOrderShouldRejectWhenShopIsClosedBeforeQueryingData() {
        BaseContext.setCurrentId(USER_ID);
        doThrow(new OrderBusinessException("店铺已打烊，暂不支持该操作"))
                .when(shopStatusService).ensureOpen();

        assertThrows(OrderBusinessException.class, () -> orderService.submitOrder(submitDTO()));

        verify(addressBookMapper, never()).getByIdAndUserId(any(), any());
        verify(shoppingCartMapper, never()).list(any(ShoppingCart.class));
        verify(orderMapper, never()).insert(any(Orders.class));
    }

    @Test
    void submitOrderShouldRejectInvalidCartItem() {
        BaseContext.setCurrentId(USER_ID);
        AddressBook addressBook = new AddressBook();
        addressBook.setId(ADDRESS_ID);
        ShoppingCart invalidCart = new ShoppingCart();
        invalidCart.setAmount(BigDecimal.ZERO);
        invalidCart.setNumber(1);

        when(addressBookMapper.getByIdAndUserId(ADDRESS_ID, USER_ID)).thenReturn(addressBook);
        when(shoppingCartMapper.list(any(ShoppingCart.class))).thenReturn(List.of(invalidCart));

        assertThrows(OrderBusinessException.class, () -> orderService.submitOrder(submitDTO()));

        verify(orderMapper, never()).insert(any(Orders.class));
    }

    @Test
    void repeatedRequestShouldReturnOriginalOrderWithoutCreatingAnother() {
        BaseContext.setCurrentId(USER_ID);
        Orders existing = existingOrder();
        when(orderMapper.getByUserIdAndRequestId(USER_ID, "security-test-request-1"))
                .thenReturn(existing);

        OrderSubmitVO result = orderService.submitOrder(submitDTO());

        assertEquals(ORDER_ID, result.getId());
        assertEquals(existing.getNumber(), result.getOrderNumber());
        verify(shopStatusService, never()).ensureOpen();
        verify(orderMapper, never()).insert(any(Orders.class));
        verify(shoppingCartMapper, never()).deleteByUserId(any());
    }

    @Test
    void concurrentDuplicateKeyShouldReturnWinningOrder() {
        BaseContext.setCurrentId(USER_ID);
        AddressBook addressBook = AddressBook.builder()
                .id(ADDRESS_ID).userId(USER_ID).phone("13800000000")
                .consignee("测试用户").detail("测试地址").build();
        ShoppingCart cart = ShoppingCart.builder()
                .amount(new BigDecimal("12.50")).number(1).productId(1L).name("测试菜品").build();
        Orders winner = existingOrder();

        when(orderMapper.getByUserIdAndRequestId(USER_ID, "security-test-request-1"))
                .thenReturn(null, winner);
        when(addressBookMapper.getByIdAndUserId(ADDRESS_ID, USER_ID)).thenReturn(addressBook);
        when(shoppingCartMapper.list(any(ShoppingCart.class))).thenReturn(List.of(cart));
        org.mockito.Mockito.doThrow(new DuplicateKeyException("duplicate request id"))
                .when(orderMapper).insert(any(Orders.class));

        OrderSubmitVO result = orderService.submitOrder(submitDTO());

        assertEquals(ORDER_ID, result.getId());
        verify(orderDetailMapper, never()).insertBatch(anyList());
        verify(shoppingCartMapper, never()).deleteByUserId(any());
    }

    @Test
    void concurrentRequestShouldReplayWinnerWhenCartWasAlreadyCleared() {
        BaseContext.setCurrentId(USER_ID);
        AddressBook addressBook = AddressBook.builder()
                .id(ADDRESS_ID).userId(USER_ID).phone("13800000000")
                .consignee("测试用户").detail("测试地址").build();
        Orders winner = existingOrder();

        when(orderMapper.getByUserIdAndRequestId(USER_ID, "security-test-request-1"))
                .thenReturn(null, winner);
        when(addressBookMapper.getByIdAndUserId(ADDRESS_ID, USER_ID)).thenReturn(addressBook);
        when(shoppingCartMapper.list(any(ShoppingCart.class))).thenReturn(List.of());

        OrderSubmitVO result = orderService.submitOrder(submitDTO());

        assertEquals(ORDER_ID, result.getId());
        assertEquals("ORDER-1001", result.getOrderNumber());
        verify(orderMapper, never()).insert(any(Orders.class));
        verify(orderDetailMapper, never()).insertBatch(anyList());
        verify(shoppingCartMapper, never()).deleteByUserId(any());
    }

    private OrdersPaymentDTO paymentDTO() {
        OrdersPaymentDTO dto = new OrdersPaymentDTO();
        dto.setOrderNumber("ORDER-1001");
        dto.setPayMethod(1);
        return dto;
    }

    private OrdersSubmitDTO submitDTO() {
        OrdersSubmitDTO dto = new OrdersSubmitDTO();
        dto.setRequestId("security-test-request-1");
        dto.setAddressBookId(ADDRESS_ID);
        dto.setAmount(new BigDecimal("0.01"));
        dto.setPackAmount(99);
        return dto;
    }

    private Orders existingOrder() {
        return Orders.builder()
                .id(ORDER_ID)
                .userId(USER_ID)
                .requestId("security-test-request-1")
                .number("ORDER-1001")
                .orderTime(LocalDateTime.now())
                .amount(new BigDecimal("25.00"))
                .build();
    }
}
