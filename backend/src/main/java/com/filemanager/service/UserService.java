package com.filemanager.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.filemanager.entity.User;

import java.util.Map;

public interface UserService extends IService<User> {
    /**
     * 用户登录
     */
    Map<String, Object> login(String username, String password);

    /**
     * 用户注册
     */
    boolean register(User user);

    /**
     * 根据用户名查询用户
     */
    User getByUsername(String username);
}