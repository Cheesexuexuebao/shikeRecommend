package com.meituan.recommend.modules.recommend.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class GorseItemRequest {

    private String ItemId;
    private Boolean IsHidden;
    private List<String> Categories;
    private String Timestamp;
    private Map<String, Object> Labels;
    private String Comment;
}
