package com.meituan.recommend.modules.recommend.dto;

import lombok.Data;

@Data
public class RecommendItemVO {

    private String itemId;
    private Double score;
}
