package com.xvip.pcenter.service;


import com.xvip.pcenter.intf.DO.PayCallbackDO;
import com.xvip.pcenter.intf.PayOrderService;
import com.xvip.pcenter.intf.PayUnipayService;
import com.xvip.pcenter.intf.entity.PayUnipay;
import com.xvip.pcenter.intf.enums.OrderStatusEnum;
import com.xvip.pcenter.intf.mapper.PayUnipayMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Service
@Slf4j
public class PayUnipayServiceImpl implements PayUnipayService {


    @Resource
    private PayUnipayMapper payUnipayMapper;
    @Resource
    private PayOrderService payOrderService;

    @Override
    public PayUnipay loadById(int id) {
        return payUnipayMapper.loadById(id);
    }

    @Override
    public int insert(PayUnipay payUnipay) {
        return payUnipayMapper.insert(payUnipay);
    }

    @Override
    public int update(PayUnipay payUnipay) {
        return payUnipayMapper.update(payUnipay);
    }

    @Override
    public boolean orderCallback(PayCallbackDO callbackDO) {
        log.info("123243256657");
        //1 keyId -> 有没有订单
        PayUnipay unipay = loadById(callbackDO.getKeyId());
        //2 判读一下状态
        if(unipay == null || unipay.getStatus() == OrderStatusEnum.PaySuccess.getId()){
            log.info("unipay callback failed");
            return true;
        }

        //3 update status
        unipay.setStatus(OrderStatusEnum.PaySuccess.getId());
        update(unipay);

        //4 回调payOrder
        callbackDO.setKeyId(unipay.getOrderId());
        return payOrderService.orderCallback(callbackDO);

    }


}
