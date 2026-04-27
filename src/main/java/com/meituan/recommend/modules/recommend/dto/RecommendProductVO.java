package com.meituan.recommend.modules.recommend.dto;

import com.meituan.recommend.modules.product.entity.Product;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class RecommendProductVO extends Product {

    private Double score;
}
