package com.xvip.pcenter.service;

import com.xvip.pcenter.intf.DO.PayChannelDO;
import com.xvip.pcenter.intf.PayStrategy;
import org.springframework.stereotype.Service;

@Service("weixinH5PayStrategy")
public class WeixinH5PayStrategy implements PayStrategy {

    @Override
    public String pay(PayChannelDO channelDO) {

        // 1 生成流水号 ，入库

        //2 组装报文， 进行签名

        return "http://baidu.com";

    }
}
