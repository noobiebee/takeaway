package com.example.takeaway.controller;

import com.example.takeaway.common.Result;
import com.example.takeaway.pojo.Dish;
import com.example.takeaway.service.DishService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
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
     * 查询上架菜品：不传分类返回全部，传分类只返回该分类，供点餐页展示和筛选
     */
    @GetMapping("/list")
    public Result<List<Dish>> list(@RequestParam(required = false) String category) {
        return Result.success(dishService.listByCategory(category));
    }

    /**
     * 根据 id 查询菜品详情：GET /api/user/dish/detail?id=1
     * id 是 URL 上的查询参数，用 @RequestParam 接收
     */
    @GetMapping("/detail")
    public Result<Dish> detail(@RequestParam Long id) {
        return Result.success(dishService.getById(id));
    }
}
