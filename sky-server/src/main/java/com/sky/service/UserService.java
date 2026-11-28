package com.sky.service;

import com.sky.dto.UserLoginDTO;
import com.sky.entity.User;

public interface UserService {

    /**
     * 微信登录
     */
    User wxLogin(UserLoginDTO userLoginDTO);

    /**
     * 演示登录：跳过微信授权
     *
     * @param openid 为空时使用固定演示账号；压测时可传不同 openid 生成多个用户
     */
    User testLogin(String openid);
}
