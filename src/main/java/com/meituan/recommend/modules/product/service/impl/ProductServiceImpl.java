package com.meituan.recommend.modules.product.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.meituan.recommend.modules.product.entity.Product;
import com.meituan.recommend.modules.product.mapper.ProductMapper;
import com.meituan.recommend.modules.product.service.ProductService;
import org.springframework.stereotype.Service;

@Service
public class ProductServiceImpl extends ServiceImpl<ProductMapper, Product> implements ProductService {
}
