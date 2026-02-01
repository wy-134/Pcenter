package com.xvip.pcenter.controller;


import com.xvip.pcenter.controller.utils.IPUtil;
import com.xvip.pcenter.intf.DO.PayChannelDO;
import com.xvip.pcenter.intf.DO.PayUnipayDO;
import com.xvip.pcenter.intf.DO.ResponseDO;
import com.xvip.pcenter.intf.PayChannelService;
import com.xvip.pcenter.intf.PayEngineService;
import com.xvip.pcenter.intf.PayOrderService;
import com.xvip.pcenter.intf.entity.Coupon;
import com.xvip.pcenter.intf.entity.PayEngine;
import com.xvip.pcenter.intf.enums.EngineStatusEnum;
import com.xvip.pcenter.intf.enums.EngineTypeEnum;
import com.xvip.pcenter.intf.enums.OrderStatusEnum;
import com.xvip.pcenter.intf.utils.HttpClientUtils;
import com.xvip.pcenter.intf.utils.JsonUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.Map;

@Controller
@RequestMapping("/pay/engine")
@Slf4j
public class PayEngineController extends BaseController {

    @Resource
    private PayOrderService payOrderService;

    @Resource
    private PayEngineService payEngineService;
    @Resource
    private PayChannelService payChannelService;

    @PostMapping("/ajax/toPay")
    @ResponseBody
    public ResponseDO toPay(PayUnipayDO unipayDO, HttpServletRequest request){

        String userIP = IPUtil.getRequestIP(request);

        //1 插主指令
        PayEngine totalPayEngine = generatePayEngine(unipayDO ,userIP, unipayDO.getAmount(), EngineTypeEnum.TotalCommand, null,  OrderStatusEnum.NotPay, 0);
        payEngineService.insert(totalPayEngine);
        //2 判断支付是否完成,略

        //3 子指令的生成和余额
        Coupon couponDO = null;
        return parse(unipayDO, userIP, couponDO, totalPayEngine);

    }

    //处理生成子指令
    private ResponseDO parse(PayUnipayDO unipayDO, String userIp,
                             Coupon couponDO, PayEngine totalPayEngine){
        //券：
        ResponseDO responseDO = parseCouponPay(unipayDO, userIp, couponDO, totalPayEngine);
        if(responseDO.isSuccess()){
            return responseDO;
        }
        //余额：


        //如果支付没有完成，需要第三方
        PayEngine thirdPayEngine = generatePayEngine(unipayDO, userIp,unipayDO.getAmount(), EngineTypeEnum.ThirdPartPayCommand,
                EngineStatusEnum.ThirdPartPayStart, OrderStatusEnum.NotPay, totalPayEngine.getId());
        payEngineService.insert(thirdPayEngine);

        //调用 payChannel
        PayChannelDO channelDO = new PayChannelDO();
        channelDO.setAmount(unipayDO.getAmount());
        channelDO.setOrderId(unipayDO.getOrderId());
        channelDO.setPayChannel(unipayDO.getPayChannel());
        channelDO.setPayMethod(unipayDO.getPayMethod());
        channelDO.setUserId(unipayDO.getUserId());
        channelDO.setUnipayId(totalPayEngine.getId());


        //调用的channel
        String json = JsonUtils.toStr(channelDO);
        Map<String, String> map = JsonUtils.convert2Map(json);


        String url = HttpClientUtils.executePostHttpClientUTF("http://127.0.0.1:8080/pay/channel/ajax/toPay", map);

        log.info("ret1 = :" + url);

        return (ResponseDO) JsonUtils.convert(url, ResponseDO.class);
    }


    private ResponseDO parseCouponPay(PayUnipayDO unipayDO, String userIp,
                                      Coupon couponDO, PayEngine totalPayEngine) {
        if(StringUtils.isEmpty(unipayDO.getCouponNum()) || couponDO == null){
            return new ResponseDO(false, "不使用券支付", null);
        }
        couponDO.setStatus(1);
        // couponService.update(couponDO);

        PayEngine couponPayEngine = generatePayEngine(unipayDO, userIp, couponDO.getAmount(),EngineTypeEnum.CouponCommand,
                EngineStatusEnum.CouponUsed,OrderStatusEnum.NotPay,totalPayEngine.getId());
        payEngineService.insert(couponPayEngine);
        //判断券支付金额是否满足
        if(unipayDO.getAmount().compareTo(couponDO.getAmount())<=0){
            unipayDO.setAmount(BigDecimal.ZERO);
            return new ResponseDO(true,SUCCESS, totalPayEngine);
        }else{
            unipayDO.setAmount(unipayDO.getAmount().subtract(couponDO.getAmount()));
        }
        return new ResponseDO(false, "成功使用券支付", null);
    }


    private PayEngine generatePayEngine(PayUnipayDO unipayDO, String userIp,
                                        BigDecimal amount, EngineTypeEnum engineTypeEnum, EngineStatusEnum engineStatusEnum,
                                        OrderStatusEnum orderStatusEnum, int mainEngineId) {
        String desc = orderStatusEnum.getName();
        if(engineStatusEnum!=null){
            desc = String.format(engineStatusEnum.getName(),amount);
        }
        PayEngine payEngine = new PayEngine();
        payEngine.setAmount(amount);
        payEngine.setDesc(desc);
        payEngine.setEngineType(engineTypeEnum.getId());
        payEngine.setMainEngineId(mainEngineId);
        payEngine.setOrderId(unipayDO.getOrderId());
        payEngine.setUnipayId(unipayDO.getUnipayId());
        payEngine.setStatus(engineTypeEnum == EngineTypeEnum.CouponCommand? 1:orderStatusEnum.getId());//若使用券，则把券的状态设为已用
        payEngine.setUserId(unipayDO.getUserId());
        payEngine.setUserIp(userIp);
        return payEngine;
    }


}
