package com.example.takeaway.controller;

import com.example.takeaway.common.Result;
import com.example.takeaway.pojo.Dish;
import com.example.takeaway.service.DishService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 用户端菜单接口
 */
@RestController
@RequestMapping("/api/user/dish")
public class DishController {

    @Autowired
    private DishService dishService;

    /**
     * 查询全部上架菜品，供点餐页展示
     */
    @GetMapping("/list")
    public Result<List<Dish>> list() {
        return Result.success(dishService.listAvailable());
    }
}
