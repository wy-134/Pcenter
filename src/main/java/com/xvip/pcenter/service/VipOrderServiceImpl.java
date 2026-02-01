package com.xvip.pcenter.service;


import com.xvip.pcenter.intf.VipOrderService;
import com.xvip.pcenter.intf.entity.VipOrder;
import com.xvip.pcenter.intf.mapper.VipOrderMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Service
public class VipOrderServiceImpl implements VipOrderService {

    @Resource
    private VipOrderMapper vipOrderMapper;

    @Override
    public VipOrder loadById(int id) {
        return vipOrderMapper.loadById(id);
    }

    @Override
    public int insert(VipOrder vipOrder) {
        return vipOrderMapper.insert(vipOrder);
    }

    @Override
    public int update(VipOrder vipOrder) {
        return vipOrderMapper.update(vipOrder);
    }
}
