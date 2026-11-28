package com.sky.mapper;

import com.sky.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.Map;

/**
 * @author 夏可怡
 * @version 1.0
 */
@Mapper
public interface UserMapper {

    @Select("select * from user where openid = #{openid}")
    User getByOpenId(String openid);


    void insert(User user);

    @Select("select * from user where id = #{id}")
    User getById(Long userId);


    Integer countByMap(Map map);
}

