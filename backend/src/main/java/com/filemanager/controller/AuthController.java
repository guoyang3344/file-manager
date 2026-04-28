package com.filemanager.controller;

import com.filemanager.common.Result;
import com.filemanager.entity.User;
import com.filemanager.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    /**
     * 登录接口
     */
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody User loginUser) {
        Map<String, Object> result = userService.login(loginUser.getUsername(), loginUser.getPassword());
        if (result == null) {
            return Result.error("用户名或密码错误");
        }
        return Result.success("登录成功", result);
    }

    /**
     * 注册接口
     */
    @PostMapping("/register")
    public Result<Void> register(@RequestBody User user) {
        boolean success = userService.register(user);
        if (!success) {
            return Result.error("用户名已存在");
        }
        return Result.success();
    }
}