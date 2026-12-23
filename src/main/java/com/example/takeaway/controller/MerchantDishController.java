package com.example.takeaway.controller;

import com.example.takeaway.common.Result;
import com.example.takeaway.pojo.Dish;
import com.example.takeaway.service.MerchantDishService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 商户端菜品管理接口：登录校验由 MerchantTokenInterceptor 统一完成
 */
@RestController
@RequestMapping("/api/merchant/dish")
public class MerchantDishController {

    @Autowired
    private MerchantDishService merchantDishService;

    @GetMapping("/list")
    public Result<List<Dish>> list() {
        return Result.success(merchantDishService.listAll());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Result<Dish> create(@RequestBody Dish dish) {
        return Result.created("新增成功", merchantDishService.create(dish));
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody Dish dish) {
        merchantDishService.update(id, dish);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        merchantDishService.delete(id);
        return Result.success();
    }
}
