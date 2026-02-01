package com.xvip.pcenter.intf;


import com.xvip.pcenter.intf.DO.PayCallbackDO;
import com.xvip.pcenter.intf.entity.PayUnipay;

public interface PayUnipayService {

     PayUnipay loadById(int id);

     int insert(PayUnipay payUnipay);

     int update(PayUnipay payUnipay);

     boolean orderCallback(PayCallbackDO callbackDO);

}
