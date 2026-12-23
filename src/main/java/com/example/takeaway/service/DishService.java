package com.example.takeaway.service;

import com.example.takeaway.common.ApiStatus;
import com.example.takeaway.common.BusinessException;
import com.example.takeaway.mapper.DishMapper;
import com.example.takeaway.pojo.Dish;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 用户端菜单业务逻辑
 */
@Service
public class DishService {

    @Autowired
    private DishMapper dishMapper;

    /**
     * 查询所有上架菜品
     */
    public List<Dish> listAvailable() {
        return dishMapper.listAvailable();
    }

    /**
     * 按分类查询上架菜品：复用 listAvailable 取全部，再按分类过滤；
     * 分类为空时返回全部，分类不存在时返回空列表
     */
    public List<Dish> listByCategory(String category) {
        List<Dish> dishes = dishMapper.listAvailable();
        if (category == null || category.isBlank()) {
            return dishes;
        }
        String target = category.trim();
        return dishes.stream()
                .filter(dish -> target.equals(dish.getCategory()))
                .toList();
    }

    /**
     * 根据 id 查询菜品，查不到返回 404
     */
    public Dish getById(Long id) {
        Dish dish = dishMapper.findById(id);
        if (dish == null) {
            throw new BusinessException(ApiStatus.NOT_FOUND, "菜品不存在");
        }
        return dish;
    }
}
