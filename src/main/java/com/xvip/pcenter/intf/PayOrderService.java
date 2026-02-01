package com.xvip.pcenter.intf;


import com.xvip.pcenter.intf.DO.PayCallbackDO;
import com.xvip.pcenter.intf.entity.PayOrder;
import com.xvip.pcenter.intf.enums.BizEnum;

public interface PayOrderService {

    PayOrder loadById(int id);

    int insert(PayOrder order);

    int update(PayOrder order);

    PayOrder loadByBizIdAndBizOrderId(BizEnum bizEnum , int bizOrderId);

    boolean orderCallback(PayCallbackDO callbackDO);

}
