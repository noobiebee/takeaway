package com.example.takeaway.service;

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
}
