package com.example.takeaway.mapper;

import com.example.takeaway.pojo.Dish;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 商户端菜品数据访问接口，对应 resources/mapper/MerchantDishMapper.xml
 */
@Mapper
public interface MerchantDishMapper extends MerchantMapperMarker {

    /**
     * 查询全部菜品（含下架）
     */
    List<Dish> listAll();

    /**
     * 根据 id 查询菜品
     */
    Dish findById(@Param("id") Long id);

    /**
     * 新增菜品
     */
    void insert(Dish dish);

    /**
     * 修改菜品
     */
    void update(Dish dish);

    /**
     * 删除菜品
     */
    void deleteById(@Param("id") Long id);
}
