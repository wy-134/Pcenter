package com.xvip.pcenter.intf;


import com.xvip.pcenter.intf.entity.PayChannelAudit;
import com.xvip.pcenter.intf.enums.PaySourceEnum;

public interface PayChannelService {

    PayChannelAudit loadById(int id);

    int insert(PayChannelAudit payChannel);

    PayChannelAudit loadByTradeNoAndSource(String tradeNo, PaySourceEnum paySourceEnum);


}
