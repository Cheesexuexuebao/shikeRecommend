package com.meituan.recommend.modules.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.meituan.recommend.common.exception.BusinessException;
import com.meituan.recommend.modules.user.dto.LoginRequest;
import com.meituan.recommend.modules.user.dto.RegisterRequest;
import com.meituan.recommend.modules.user.entity.User;
import com.meituan.recommend.modules.user.mapper.UserMapper;
import com.meituan.recommend.modules.user.service.UserService;
import com.meituan.recommend.modules.user.vo.LoginUserVO;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private final RedisTemplate<String, Object> redisTemplate;

    public UserServiceImpl(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    public LoginUserVO register(RegisterRequest request) {
        long count = this.count(new LambdaQueryWrapper<User>().eq(User::getUsername, request.getUsername()));
        if (count > 0) {
            throw new BusinessException("用户名已存在");
        }
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(request.getPassword());
        user.setNickname(request.getNickname());
        user.setPhone(request.getPhone());
        user.setStatus(1);
        this.save(user);
        return buildLoginUser(user);
    }

    @Override
    public LoginUserVO login(LoginRequest request) {
        User user = this.getOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, request.getUsername())
                .last("limit 1"));
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        if (!StringUtils.equals(user.getPassword(), request.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new BusinessException("账号已被禁用");
        }
        return buildLoginUser(user);
    }

    private LoginUserVO buildLoginUser(User user) {
        LoginUserVO loginUserVO = new LoginUserVO();
        loginUserVO.setId(user.getId());
        loginUserVO.setUsername(user.getUsername());
        loginUserVO.setNickname(user.getNickname());
        loginUserVO.setPhone(user.getPhone());
        String token = UUID.randomUUID().toString().replace("-", "");
        loginUserVO.setToken(token);
        redisTemplate.opsForValue().set("login:token:" + token, user.getId(), 7, TimeUnit.DAYS);
        return loginUserVO;
    }
}
