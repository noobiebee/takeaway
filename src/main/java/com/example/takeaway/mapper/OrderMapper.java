package com.example.takeaway.mapper;

import com.example.takeaway.pojo.Order;
import com.example.takeaway.pojo.OrderItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 订单数据访问接口，对应 resources/mapper/OrderMapper.xml
 */
@Mapper
public interface OrderMapper extends UserMapperMarker {

    /**
     * 新增订单（插入后 order 对象会自动带回自增 id）
     */
    void insertOrder(Order order);

    /**
     * 批量新增订单明细
     */
    void insertItems(@Param("items") List<OrderItem> items);
}
