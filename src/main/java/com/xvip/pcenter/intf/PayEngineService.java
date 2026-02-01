package com.xvip.pcenter.intf;

import com.xvip.pcenter.intf.DO.PayCallbackDO;
import com.xvip.pcenter.intf.entity.PayEngine;
import com.xvip.pcenter.intf.enums.OrderStatusEnum;

import java.util.List;

public interface PayEngineService {

    public int insert(PayEngine payEngine);

    public PayEngine loadById(int id);

    public int update(PayEngine payEngine);

    public boolean orderCallback(PayCallbackDO callbackDO);

    public List<PayEngine> getSubEngineList(int mainEngineId);

    /*****
     *  通过主engindId，更新所有的子指令和主指令
     * @param engineId
     * @param orderStatusEnum
     * @param userIp
     * @return
     */
    public int updateStatusByMainEngineId(int engineId, OrderStatusEnum orderStatusEnum, String userIp);


}
