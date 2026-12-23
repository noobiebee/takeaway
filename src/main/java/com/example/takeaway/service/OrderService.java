package com.example.takeaway.service;

import com.example.takeaway.common.ApiStatus;
import com.example.takeaway.common.BusinessException;
import com.example.takeaway.dto.OrderItemDTO;
import com.example.takeaway.mapper.DishMapper;
import com.example.takeaway.mapper.OrderMapper;
import com.example.takeaway.pojo.Dish;
import com.example.takeaway.pojo.Order;
import com.example.takeaway.pojo.OrderItem;
import com.example.takeaway.pojo.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 用户端下单业务逻辑
 */
@Service
public class OrderService {

    @Autowired
    private DishMapper dishMapper;

    @Autowired
    private OrderMapper orderMapper;

    /**
     * 提交订单：价格全部按数据库中的菜品价格计算，不信任前端传的金额
     */
    @Transactional
    public Long submit(User user, List<OrderItemDTO> items) {
        if (items == null || items.isEmpty()) {
            throw new BusinessException(ApiStatus.BAD_REQUEST, "请先选择菜品");
        }

        List<OrderItem> orderItems = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;

        for (OrderItemDTO dto : items) {
            if (dto.getDishId() == null || dto.getQuantity() == null || dto.getQuantity() <= 0) {
                throw new BusinessException(ApiStatus.BAD_REQUEST, "菜品信息不合法");
            }
            Dish dish = dishMapper.findById(dto.getDishId());
            if (dish == null) {
                throw new BusinessException(ApiStatus.NOT_FOUND, "菜品不存在，请刷新菜单");
            }
            if (dish.getStatus() == null || dish.getStatus() != 1) {
                throw new BusinessException(ApiStatus.UNPROCESSABLE_ENTITY, "菜品已下架，请刷新菜单");
            }

            OrderItem item = new OrderItem();
            item.setDishId(dish.getId());
            item.setDishName(dish.getName());
            item.setPrice(dish.getPrice());
            item.setQuantity(dto.getQuantity());
            orderItems.add(item);

            totalAmount = totalAmount.add(dish.getPrice().multiply(BigDecimal.valueOf(dto.getQuantity())));
        }

        Order order = new Order();
        order.setUserId(user.getId());
        order.setUsername(user.getUsername());
        order.setTotalAmount(totalAmount);
        order.setStatus(0);
        orderMapper.insertOrder(order);

        for (OrderItem item : orderItems) {
            item.setOrderId(order.getId());
        }
        orderMapper.insertItems(orderItems);

        return order.getId();
    }
}
