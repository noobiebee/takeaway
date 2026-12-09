package com.example.takeaway.dto;

/**
 * 下单请求中的单个菜品项（只传菜品 id 和数量，价格由后端查库计算）
 */
public class OrderItemDTO {

    private Long dishId;
    private Integer quantity;

    public Long getDishId() {
        return dishId;
    }

    public void setDishId(Long dishId) {
        this.dishId = dishId;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }
}
