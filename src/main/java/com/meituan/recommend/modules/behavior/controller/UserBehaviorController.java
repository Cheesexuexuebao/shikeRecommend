package com.meituan.recommend.modules.behavior.controller;

import com.meituan.recommend.common.result.Result;
import com.meituan.recommend.modules.behavior.dto.BehaviorRequest;
import com.meituan.recommend.modules.behavior.entity.UserBehavior;
import com.meituan.recommend.modules.behavior.service.UserBehaviorService;
import com.meituan.recommend.modules.behavior.vo.BehaviorRecordVO;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/behaviors")
public class UserBehaviorController {

    private final UserBehaviorService userBehaviorService;

    public UserBehaviorController(UserBehaviorService userBehaviorService) {
        this.userBehaviorService = userBehaviorService;
    }

    @PostMapping
    public Result<BehaviorRecordVO> save(@Validated @RequestBody BehaviorRequest request) {
        return Result.success(userBehaviorService.saveBehavior(request));
    }

    @PostMapping("/click")
    public Result<BehaviorRecordVO> click(@RequestParam Long userId, @RequestParam Long itemId) {
        return Result.success(userBehaviorService.recordClick(userId, itemId));
    }

    @PostMapping("/cart")
    public Result<BehaviorRecordVO> cart(@RequestParam Long userId, @RequestParam Long itemId) {
        return Result.success(userBehaviorService.recordCart(userId, itemId));
    }

    @PostMapping("/buy")
    public Result<BehaviorRecordVO> buy(@RequestParam Long userId, @RequestParam Long itemId) {
        return Result.success(userBehaviorService.recordBuy(userId, itemId));
    }

    @PostMapping("/like")
    public Result<BehaviorRecordVO> like(@RequestParam Long userId, @RequestParam Long itemId) {
        return Result.success(userBehaviorService.recordLike(userId, itemId));
    }

    @GetMapping("/user/{userId}")
    public Result<List<UserBehavior>> listByUser(@PathVariable Long userId) {
        return Result.success(userBehaviorService.listByUserId(userId));
    }
}
