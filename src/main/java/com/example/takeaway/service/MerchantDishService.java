package com.example.takeaway.service;

import com.example.takeaway.common.ApiStatus;
import com.example.takeaway.common.BusinessException;
import com.example.takeaway.mapper.MerchantDishMapper;
import com.example.takeaway.pojo.Dish;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

/**
 * 商户端菜品管理业务逻辑
 */
@Service
public class MerchantDishService {

    @Autowired
    private MerchantDishMapper merchantDishMapper;

    /**
     * 查询全部菜品
     */
    public List<Dish> listAll() {
        return merchantDishMapper.listAll();
    }

    /**
     * 新增菜品
     */
    public Dish create(Dish dish) {
        validate(dish);
        if (dish.getStatus() == null) {
            dish.setStatus(1);
        }
        merchantDishMapper.insert(dish);
        return dish;
    }

    /**
     * 修改菜品
     */
    public void update(Long id, Dish dish) {
        if (merchantDishMapper.findById(id) == null) {
            throw new BusinessException(ApiStatus.NOT_FOUND, "菜品不存在");
        }
        validate(dish);
        dish.setId(id);
        if (dish.getStatus() == null) {
            dish.setStatus(1);
        }
        merchantDishMapper.update(dish);
    }

    /**
     * 删除菜品
     */
    public void delete(Long id) {
        if (merchantDishMapper.findById(id) == null) {
            throw new BusinessException(ApiStatus.NOT_FOUND, "菜品不存在");
        }
        merchantDishMapper.deleteById(id);
    }

    private void validate(Dish dish) {
        if (dish.getName() == null || dish.getName().isBlank()) {
            throw new BusinessException(ApiStatus.BAD_REQUEST, "菜品名称不能为空");
        }
        if (dish.getCategory() == null || dish.getCategory().isBlank()) {
            throw new BusinessException(ApiStatus.BAD_REQUEST, "菜品分类不能为空");
        }
        if (dish.getPrice() == null || dish.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException(ApiStatus.BAD_REQUEST, "价格必须大于 0");
        }
    }
}
