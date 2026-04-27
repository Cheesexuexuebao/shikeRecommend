package com.meituan.recommend.modules.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.meituan.recommend.modules.user.dto.LoginRequest;
import com.meituan.recommend.modules.user.dto.RegisterRequest;
import com.meituan.recommend.modules.user.entity.User;
import com.meituan.recommend.modules.user.vo.LoginUserVO;

public interface UserService extends IService<User> {

    LoginUserVO register(RegisterRequest request);

    LoginUserVO login(LoginRequest request);
}
