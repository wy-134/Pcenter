package com.xvip.pcenter.intf;

import com.xvip.pcenter.intf.entity.VipOrder;

public interface VipOrderService {

    VipOrder loadById(int id);

    int insert(VipOrder vipOrder);

    int update(VipOrder vipOrder);
}
