package com.meituan.recommend.modules.product.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.meituan.recommend.common.result.Result;
import com.meituan.recommend.modules.product.entity.Product;
import com.meituan.recommend.modules.product.service.ProductService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 商品管理控制器
 * 提供菜品的新增、修改、删除与查询能力。
 */
@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    /**
     * 新增商品。
     */
    @PostMapping
    public Result<Boolean> save(@RequestBody Product product) {
        return Result.success(productService.save(product));
    }

    /**
     * 根据商品 ID 修改商品信息。
     */
    @PutMapping("/{id}")
    public Result<Boolean> update(@PathVariable Long id, @RequestBody Product product) {
        product.setId(id);
        return Result.success(productService.updateById(product));
    }

    /**
     * 根据商品 ID 删除商品。
     */
    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        return Result.success(productService.removeById(id));
    }

    /**
     * 根据商品 ID 查询商品详情。
     */
    @GetMapping("/{id}")
    public Result<Product> getById(@PathVariable Long id) {
        return Result.success(productService.getById(id));
    }

    /**
     * 查询商品列表，可按商户 ID 过滤。
     */
    @GetMapping
    public Result<List<Product>> list(@RequestParam(required = false) Long merchantId) {
        if (merchantId == null) {
            return Result.success(productService.list());
        }
        return Result.success(productService.list(
                new LambdaQueryWrapper<Product>().eq(Product::getMerchantId, merchantId)
        ));
    }
}
