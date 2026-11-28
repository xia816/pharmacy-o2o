package com.sky.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.sky.constant.MessageConstant;
import com.sky.dto.UserLoginDTO;
import com.sky.entity.User;
import com.sky.exception.LoginFailedException;
import com.sky.mapper.UserMapper;
import com.sky.properties.WeChatProperties;
import com.sky.service.UserService;
import com.sky.utils.HttpClientUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * @author 夏可怡
 * @version 1.0
 */
@Service
@Slf4j
public class UserServiceImpl implements UserService {

    //服务接口地址
    public static final String WX_LOGIN = "https://api.weixin.qq.com/sns/jscode2session";

    // 演示账号固定 openid，避免每次登录都新建用户
    public static final String TEST_OPENID = "test_openid_yaojisong";

    @Autowired
    private WeChatProperties weChatProperties;

    @Autowired
    private UserMapper userMapper;

    @Override
    public User wxLogin(UserLoginDTO userLoginDTO) {

        String openid = getOpenid(userLoginDTO.getCode());

        // 判断openid是否为空，如果为空，表示登录失败，抛出业务异常
        if (openid == null) {
            throw new LoginFailedException(MessageConstant.LOGIN_FAILED);
        }

        //判断是不是新用户
        User user = userMapper.getByOpenId(openid);

        if (user == null) {
            //自动注册
            user = User.builder()
                    .openid(openid)
                    .createTime(LocalDateTime.now())
                    .build();

            userMapper.insert(user);
        }

        return user;
    }

    @Override
    public User testLogin(String openid) {
        String oid = (openid == null || openid.trim().isEmpty()) ? TEST_OPENID : openid.trim();

        User user = userMapper.getByOpenId(oid);
        if (user == null) {
            user = User.builder()
                    .openid(oid)
                    .name("测试用户")
                    .createTime(LocalDateTime.now())
                    .build();
            userMapper.insert(user);
            log.info("演示登录：自动创建测试用户 id={}, openid={}", user.getId(), oid);
        }
        return user;
    }

    private String getOpenid(String code) {
        Map<String, String> map = new HashMap<>();

        map.put("appid", weChatProperties.getAppid());
        map.put("secret", weChatProperties.getSecret());
        map.put("js_code", code);
        map.put("grant_type", "authorization_code");
        String json = HttpClientUtil.doGet(WX_LOGIN, map);
        log.info("微信返回：{}", json);

        JSONObject jsonObject = JSON.parseObject(json);
        String openid = jsonObject.getString("openid");
        return openid;
    }
}
