package com.xvip.pcenter.service;


import com.xvip.pcenter.intf.PayChannelService;
import com.xvip.pcenter.intf.entity.PayChannelAudit;
import com.xvip.pcenter.intf.enums.PaySourceEnum;
import com.xvip.pcenter.intf.mapper.PayChannelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Service
public class PayChannelServiceImpl implements PayChannelService {
    private static final Logger log =  LoggerFactory.getLogger(PayChannelServiceImpl.class);

    @Resource
    private PayChannelMapper payChannelMapper;



    @Override
    public PayChannelAudit loadById(int id) {
        return payChannelMapper.loadById(id);
    }

    @Override
    public int insert( PayChannelAudit payChannelAudit) {
        return payChannelMapper.insert(payChannelAudit);
    }

    @Override
    public PayChannelAudit loadByTradeNoAndSource(String tradeNo, PaySourceEnum paySourceEnum) {
        return payChannelMapper.loadByTradeNoAndSource(tradeNo ,paySourceEnum.getId());
    }


}
