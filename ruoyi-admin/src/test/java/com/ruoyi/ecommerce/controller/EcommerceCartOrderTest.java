package com.ruoyi.ecommerce.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.ruoyi.ecommerce.cart.controller.CartController;
import com.ruoyi.ecommerce.cart.service.CartService;
import com.ruoyi.ecommerce.cart.vo.CartItemVO;
import com.ruoyi.ecommerce.exception.BizException;
import com.ruoyi.ecommerce.exception.Experiment3ExceptionHandler;
import com.ruoyi.ecommerce.order.controller.OrderController;
import com.ruoyi.ecommerce.order.dto.OrderCreateDTO;
import com.ruoyi.ecommerce.order.service.OrderService;
import com.ruoyi.ecommerce.order.service.OrderTokenService;
import com.ruoyi.ecommerce.util.CurrentUserUtil;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

/**
 * 实验三 接口测试（JUnit + MockMvc standalone）
 * <p>
 * 不启动 Spring 容器，手工装配 Controller 与 Mockito 打桩，避免 RuoYi 基础设施
 * （Redis/Druid）对测试环境的影响，测试可独立、可重复运行。
 * 至少覆盖：加购成功、加购超库存被拒(409)、获取购物车、获取下单令牌、正常下单、
 * 重复提交被拒(409)、非法状态流转被拒(409)、发货权限不足(403)。
 *
 * @author 胡灵玉
 */
public class EcommerceCartOrderTest
{
    private MockMvc mockMvc;

    private CartService cartService;

    private OrderService orderService;

    private OrderTokenService orderTokenService;

    private CurrentUserUtil currentUserUtil;

    @BeforeEach
    public void setUp()
    {
        cartService = mock(CartService.class);
        orderService = mock(OrderService.class);
        orderTokenService = mock(OrderTokenService.class);
        currentUserUtil = mock(CurrentUserUtil.class);
        when(currentUserUtil.currentUserId()).thenReturn(1L);

        CartController cartController = new CartController();
        ReflectionTestUtils.setField(cartController, "cartService", cartService);
        ReflectionTestUtils.setField(cartController, "currentUserUtil", currentUserUtil);

        OrderController orderController = new OrderController();
        ReflectionTestUtils.setField(orderController, "orderService", orderService);
        ReflectionTestUtils.setField(orderController, "orderTokenService", orderTokenService);
        ReflectionTestUtils.setField(orderController, "currentUserUtil", currentUserUtil);

        mockMvc = MockMvcBuilders
                .standaloneSetup(cartController, orderController)
                .setControllerAdvice(new Experiment3ExceptionHandler())
                .build();
    }

    /** 用例1：加入购物车成功 */
    @Test
    @DisplayName("用例1：加入购物车成功，返回 200")
    public void testAddCartSuccess() throws Exception
    {
        mockMvc.perform(post("/api/cart")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"productId\":1,\"qty\":2}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    /** 用例2：加购超库存被拒 -> 409 */
    @Test
    @DisplayName("用例2：加购超库存被拒，返回 409")
    public void testAddCartOverStock() throws Exception
    {
        doThrow(new BizException(409, "库存不足，当前库存 100"))
                .when(cartService).addToCart(anyLong(), anyLong(), anyInt());

        mockMvc.perform(post("/api/cart")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"productId\":1,\"qty\":999}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value(409))
                .andExpect(jsonPath("$.msg").value("库存不足，当前库存 100"));
    }

    /** 用例3：获取购物车列表 */
    @Test
    @DisplayName("用例3：获取购物车列表，返回购物车项 VO")
    public void testListCart() throws Exception
    {
        CartItemVO vo = new CartItemVO();
        vo.setProductId(1L);
        vo.setProductName("无线鼠标");
        vo.setPrice(new BigDecimal("99.00"));
        vo.setQuantity(2);
        vo.setSubtotal(new BigDecimal("198.00"));
        vo.setChecked(true);
        List<CartItemVO> list = new ArrayList<CartItemVO>();
        list.add(vo);
        when(cartService.listCart(1L)).thenReturn(list);

        mockMvc.perform(get("/api/cart"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].productName").value("无线鼠标"))
                .andExpect(jsonPath("$.data[0].quantity").value(2))
                .andExpect(jsonPath("$.data[0].checked").value(true));
    }

    /** 用例4：获取下单幂等令牌 */
    @Test
    @DisplayName("用例4：获取下单令牌")
    public void testGetToken() throws Exception
    {
        when(orderTokenService.generateToken(1L)).thenReturn("abc123token");

        mockMvc.perform(get("/api/order/token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value("abc123token"));
    }

    /** 用例5：正常下单 */
    @Test
    @DisplayName("用例5：正常下单，返回订单号")
    public void testCreateOrderSuccess() throws Exception
    {
        when(orderService.createOrder(anyLong(), any(OrderCreateDTO.class)))
                .thenReturn("126791807039311872");

        mockMvc.perform(post("/api/order")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"token\":\"abc123\",\"productIds\":[1],\"receiverName\":\"张三\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value("126791807039311872"));
    }

    /** 用例6（负向，强制）：重复提交同一令牌被拒 -> 409 */
    @Test
    @DisplayName("用例6：重复提交被拒，返回 409")
    public void testDuplicateSubmit() throws Exception
    {
        when(orderService.createOrder(anyLong(), any(OrderCreateDTO.class)))
                .thenThrow(new BizException(409, "请勿重复提交"));

        mockMvc.perform(post("/api/order")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"token\":\"used-token\",\"productIds\":[1]}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value(409))
                .andExpect(jsonPath("$.msg").value("请勿重复提交"));
    }

    /** 用例7（负向，强制）：库存不足下单失败 -> 409 */
    @Test
    @DisplayName("用例7：库存不足下单失败，返回 409")
    public void testCreateOrderStockInsufficient() throws Exception
    {
        when(orderService.createOrder(anyLong(), any(OrderCreateDTO.class)))
                .thenThrow(new BizException(409, "库存不足：无线鼠标"));

        mockMvc.perform(post("/api/order")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"token\":\"token2\",\"productIds\":[1]}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value(409));
    }

    /** 用例8（负向，强制）：非法状态流转被拒 -> 409 */
    @Test
    @DisplayName("用例8：非法状态流转被拒，返回 409")
    public void testIllegalStateTransition() throws Exception
    {
        doThrow(new BizException(409, "非法的状态流转：已取消 → 已取消"))
                .when(orderService).cancelOrder(anyLong(), anyString());

        mockMvc.perform(put("/api/order/126791807039311872/cancel"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value(409))
                .andExpect(jsonPath("$.msg").value("非法的状态流转：已取消 → 已取消"));
    }

    /** 用例9：查询订单详情 */
    @Test
    @DisplayName("用例9：查询订单详情")
    public void testOrderDetail() throws Exception
    {
        com.ruoyi.ecommerce.order.vo.OrderVO vo = new com.ruoyi.ecommerce.order.vo.OrderVO();
        vo.setOrderNo("126791807039311872");
        vo.setStatus(0);
        vo.setStatusLabel("待支付");
        vo.setTotalAmount(new BigDecimal("297.00"));
        vo.setItems(Collections.emptyList());
        when(orderService.getOrderDetail(anyLong(), anyString())).thenReturn(vo);

        mockMvc.perform(get("/api/order/126791807039311872"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.orderNo").value("126791807039311872"))
                .andExpect(jsonPath("$.data.statusLabel").value("待支付"));
    }

    /** 用例10：非管理员发货被拒 -> 403 */
    @Test
    @DisplayName("用例10：非管理员发货被拒，返回 403")
    public void testShipForbidden() throws Exception
    {
        when(currentUserUtil.isAdmin()).thenReturn(false);

        mockMvc.perform(put("/api/order/126791807039311872/ship"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value(403));
    }
}
