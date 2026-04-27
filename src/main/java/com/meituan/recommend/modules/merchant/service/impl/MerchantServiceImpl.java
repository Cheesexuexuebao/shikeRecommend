package com.meituan.recommend.modules.merchant.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.meituan.recommend.modules.merchant.entity.Merchant;
import com.meituan.recommend.modules.merchant.mapper.MerchantMapper;
import com.meituan.recommend.modules.merchant.service.MerchantService;
import org.springframework.stereotype.Service;

@Service
public class MerchantServiceImpl extends ServiceImpl<MerchantMapper, Merchant> implements MerchantService {
}
