package com.ruoyi.ecommerce.order.controller;

import com.ruoyi.ecommerce.exception.BizException;
import com.ruoyi.ecommerce.order.dto.OrderCreateDTO;
import com.ruoyi.ecommerce.order.service.OrderService;
import com.ruoyi.ecommerce.order.service.OrderTokenService;
import com.ruoyi.ecommerce.order.vo.OrderVO;
import com.ruoyi.ecommerce.util.CurrentUserUtil;
import com.ruoyi.ecommerce.vo.Result;
import java.util.List;
import javax.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 订单控制器
 *
 * @author 胡灵玉
 */
@RestController
@RequestMapping("/api/order")
public class OrderController
{
    @Autowired
    private OrderService orderService;

    @Autowired
    private OrderTokenService orderTokenService;

    @Autowired
    private CurrentUserUtil currentUserUtil;

    /** 获取下单幂等令牌 */
    @GetMapping("/token")
    public Result<String> getToken()
    {
        return Result.success(orderTokenService.generateToken(currentUserUtil.currentUserId()));
    }

    /** 创建订单（含令牌校验） */
    @PostMapping
    public Result<String> create(@Valid @RequestBody OrderCreateDTO dto)
    {
        String orderNo = orderService.createOrder(currentUserUtil.currentUserId(), dto);
        return Result.success("下单成功", orderNo);
    }

    /** 查询我的订单列表 */
    @GetMapping
    public Result<List<OrderVO>> listMine()
    {
        return Result.success(orderService.listMyOrders(currentUserUtil.currentUserId()));
    }

    /** 查询订单详情 */
    @GetMapping("/{orderNo}")
    public Result<OrderVO> detail(@PathVariable("orderNo") String orderNo)
    {
        return Result.success(orderService.getOrderDetail(currentUserUtil.currentUserId(), orderNo));
    }

    /** 用户取消订单 */
    @PutMapping("/{orderNo}/cancel")
    public Result<Void> cancel(@PathVariable("orderNo") String orderNo)
    {
        orderService.cancelOrder(currentUserUtil.currentUserId(), orderNo);
        return Result.success("订单已取消", null);
    }

    /** 后台发货（仅管理员） */
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{orderNo}/ship")
    public Result<Void> ship(@PathVariable("orderNo") String orderNo)
    {
        if (!currentUserUtil.isAdmin())
        {
            throw new BizException(403, "权限不足，该操作需要管理员权限");
        }
        orderService.shipOrder(orderNo);
        return Result.success("发货成功", null);
    }

    /** 确认收货 */
    @PutMapping("/{orderNo}/confirm")
    public Result<Void> confirm(@PathVariable("orderNo") String orderNo)
    {
        orderService.confirmReceive(currentUserUtil.currentUserId(), orderNo);
        return Result.success("确认收货成功", null);
    }
}
