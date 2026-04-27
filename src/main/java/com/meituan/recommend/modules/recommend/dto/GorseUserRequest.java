package com.meituan.recommend.modules.recommend.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.util.Map;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class GorseUserRequest {

    private String UserId;
    private Map<String, Object> Labels;
    private String Comment;
}
