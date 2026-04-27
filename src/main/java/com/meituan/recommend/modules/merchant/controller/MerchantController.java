package com.meituan.recommend.modules.merchant.controller;

import com.meituan.recommend.common.result.Result;
import com.meituan.recommend.modules.merchant.entity.Merchant;
import com.meituan.recommend.modules.merchant.service.MerchantService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 商户管理控制器
 * 提供店铺的新增、修改、删除与查询能力。
 */
@RestController
@RequestMapping("/api/merchants")
public class MerchantController {

    private final MerchantService merchantService;

    public MerchantController(MerchantService merchantService) {
        this.merchantService = merchantService;
    }

    /**
     * 新增商户。
     */
    @PostMapping
    public Result<Boolean> save(@RequestBody Merchant merchant) {
        return Result.success(merchantService.save(merchant));
    }

    /**
     * 根据商户 ID 修改商户信息。
     */
    @PutMapping("/{id}")
    public Result<Boolean> update(@PathVariable Long id, @RequestBody Merchant merchant) {
        merchant.setId(id);
        return Result.success(merchantService.updateById(merchant));
    }

    /**
     * 根据商户 ID 删除商户。
     */
    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        return Result.success(merchantService.removeById(id));
    }

    /**
     * 根据商户 ID 查询商户详情。
     */
    @GetMapping("/{id}")
    public Result<Merchant> getById(@PathVariable Long id) {
        return Result.success(merchantService.getById(id));
    }

    /**
     * 查询全部商户列表。
     */
    @GetMapping
    public Result<List<Merchant>> list() {
        return Result.success(merchantService.list());
    }
}
