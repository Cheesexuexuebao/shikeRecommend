package com.meituan.recommend;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@MapperScan(value = "com.meituan.recommend.modules", markerInterface = BaseMapper.class)
@SpringBootApplication
public class MeituanRecommendApplication {

    public static void main(String[] args) {
        SpringApplication.run(MeituanRecommendApplication.class, args);
    }
}
