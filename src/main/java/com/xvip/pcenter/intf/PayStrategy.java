package com.xvip.pcenter.intf;

import com.xvip.pcenter.intf.DO.PayChannelDO;

public interface PayStrategy {

    String pay(PayChannelDO channelDO);

}
