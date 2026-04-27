package com.meituan.recommend.modules.user.controller;

import com.meituan.recommend.common.result.Result;
import com.meituan.recommend.modules.user.dto.LoginRequest;
import com.meituan.recommend.modules.user.dto.RegisterRequest;
import com.meituan.recommend.modules.user.entity.User;
import com.meituan.recommend.modules.user.service.UserService;
import com.meituan.recommend.modules.user.vo.LoginUserVO;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户管理控制器
 * 负责用户注册、登录以及用户信息查询。
 */
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * 用户注册接口。
     */
    @PostMapping("/register")
    public Result<LoginUserVO> register(@Validated @RequestBody RegisterRequest request) {
        return Result.success(userService.register(request));
    }

    /**
     * 用户登录接口。
     */
    @PostMapping("/login")
    public Result<LoginUserVO> login(@Validated @RequestBody LoginRequest request) {
        return Result.success(userService.login(request));
    }

    /**
     * 查询全部用户列表。
     */
    @GetMapping
    public Result<List<User>> list() {
        return Result.success(userService.list());
    }
}
