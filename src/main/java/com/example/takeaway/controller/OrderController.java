package com.example.takeaway.controller;

import com.example.takeaway.common.BaseContext;
import com.example.takeaway.common.Result;
import com.example.takeaway.dto.OrderItemDTO;
import com.example.takeaway.pojo.User;
import com.example.takeaway.service.OrderService;
import com.example.takeaway.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 用户端订单接口：登录校验由 UserTokenInterceptor 统一完成
 */
@RestController
@RequestMapping("/api/user/order")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private UserService userService;

    /**
     * 提交订单，返回订单 id
     */
    @PostMapping("/submit")
    @ResponseStatus(HttpStatus.CREATED)
    public Result<Long> submit(@RequestBody List<OrderItemDTO> items) {
        User user = userService.getById(BaseContext.getCurrentId());
        return Result.created("下单成功", orderService.submit(user, items));
    }
}
