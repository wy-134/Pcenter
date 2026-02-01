package com.xvip.pcenter.service;

import com.xvip.pcenter.intf.PayStrategy;
import com.xvip.pcenter.intf.enums.PayChannelEnum;
import com.xvip.pcenter.intf.enums.PayMethodEnum;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.beans.factory.BeanFactoryAware;
import org.springframework.stereotype.Service;

@Service
public class PayStrategyFactory implements BeanFactoryAware {

    private BeanFactory beanFactory;

    @Override
    public void setBeanFactory(BeanFactory beanFactory) throws BeansException {
        this.beanFactory = beanFactory;
    }

    public PayStrategy getStrategy(PayChannelEnum channelEnum, PayMethodEnum methodEnum){
         if(channelEnum == PayChannelEnum.Alipay && methodEnum == PayMethodEnum.DirectPay){
             return (AlipayPagePayStrategy) beanFactory.getBean("alipayPagePayStrategy");
         }

        if(channelEnum == PayChannelEnum.WeiXin && methodEnum == PayMethodEnum.AccountPay){
            return (WeixinH5PayStrategy) beanFactory.getBean("weixinH5PayStrategy");
        }

        return null;
    }
}
