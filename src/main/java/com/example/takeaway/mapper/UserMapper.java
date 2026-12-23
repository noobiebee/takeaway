package com.example.takeaway.mapper;

import com.example.takeaway.pojo.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 用户端数据访问接口，对应 resources/mapper/UserMapper.xml
 */
@Mapper
public interface UserMapper extends UserMapperMarker {

    /**
     * 根据用户名查询用户，用于注册查重和登录校验
     */
    User findByUsername(@Param("username") String username);

    /**
     * 根据手机号查询用户，用于注册查重和手机号验证码登录
     */
    User findByPhone(@Param("phone") String phone);

    /**
     * 根据 id 查询用户，用于从令牌还原当前登录人
     */
    User findById(@Param("id") Long id);

    /**
     * 新增用户
     */
    void insert(User user);

    /**
     * 修改密码
     */
    void updatePassword(@Param("id") Long id, @Param("password") String password);
}
