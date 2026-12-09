package com.example.takeaway.mapper;

import com.example.takeaway.pojo.Dish;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 菜品数据访问接口，对应 resources/mapper/DishMapper.xml
 */
@Mapper
public interface DishMapper extends UserMapperMarker {

    /**
     * 查询所有上架菜品
     */
    List<Dish> listAvailable();

    /**
     * 根据 id 查询菜品，下单时用于获取真实价格
     */
    Dish findById(@Param("id") Long id);
}
