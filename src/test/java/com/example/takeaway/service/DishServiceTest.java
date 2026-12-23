package com.example.takeaway.service;

import com.example.takeaway.mapper.DishMapper;
import com.example.takeaway.pojo.Dish;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 菜品分类查询单元测试：不启动 Spring、不连数据库，Mapper 行为由 Mockito 模拟
 */
@ExtendWith(MockitoExtension.class)
class DishServiceTest {

    @Mock
    private DishMapper dishMapper;

    @InjectMocks
    private DishService dishService;

    private Dish dish(long id, String name, String category) {
        return new Dish(id, name, category, new BigDecimal("18.00"), "测试菜品", 1);
    }

    private List<Dish> allDishes() {
        return List.of(
                dish(1, "红烧肉", "招牌热菜"),
                dish(2, "宫保鸡丁", "招牌热菜"),
                dish(3, "米饭", "主食"));
    }

    /**
     * 正常流程：传入存在的分类，只返回该分类的菜品
     */
    @Test
    void listByCategoryReturnsMatchedDishes() {
        when(dishMapper.listAvailable()).thenReturn(allDishes());

        List<Dish> result = dishService.listByCategory(" 招牌热菜 ");

        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(item -> "招牌热菜".equals(item.getCategory())));
        verify(dishMapper, times(1)).listAvailable();
    }

    /**
     * 边界条件：分类为 null 或空白时，等价于不筛选，返回全部上架菜品
     */
    @Test
    void listByCategoryReturnsAllWhenCategoryBlank() {
        List<Dish> dishes = allDishes();
        when(dishMapper.listAvailable()).thenReturn(dishes);

        assertSame(dishes, dishService.listByCategory(null));
        assertEquals(3, dishService.listByCategory("   ").size());
        verify(dishMapper, times(2)).listAvailable();
    }

    /**
     * 边界条件：分类不存在时返回空列表，而不是抛异常
     */
    @Test
    void listByCategoryReturnsEmptyWhenCategoryNotFound() {
        when(dishMapper.listAvailable()).thenReturn(allDishes());

        List<Dish> result = dishService.listByCategory("饮品");

        assertTrue(result.isEmpty());
        verify(dishMapper, times(1)).listAvailable();
    }

    /**
     * 异常场景：Mapper 查询失败时异常向上抛出，由全局异常处理器统一返回 500
     */
    @Test
    void listByCategoryPropagatesMapperException() {
        when(dishMapper.listAvailable()).thenThrow(new RuntimeException("数据库连接失败"));

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> dishService.listByCategory("招牌热菜"));

        assertEquals("数据库连接失败", exception.getMessage());
        verify(dishMapper, times(1)).listAvailable();
    }
}
