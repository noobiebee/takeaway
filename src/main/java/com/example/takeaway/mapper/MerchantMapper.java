package com.example.takeaway.mapper;

import com.example.takeaway.pojo.Merchant;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 商户端数据访问接口，对应 resources/mapper/MerchantMapper.xml
 */
@Mapper
public interface MerchantMapper extends MerchantMapperMarker {

    /**
     * 根据账号查询商户，用于注册查重和登录校验
     */
    Merchant findByUsername(@Param("username") String username);

    /**
     * 根据 id 查询商户，用于从令牌还原当前登录人
     */
    Merchant findById(@Param("id") Long id);

    /**
     * 新增商户
     */
    void insert(Merchant merchant);

    /**
     * 修改密码
     */
    void updatePassword(@Param("id") Long id, @Param("password") String password);
}
