/*
 * Copyright 2013-2018 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.xvip.pcenter.controller;

import com.xvip.pcenter.controller.utils.CookieUtil;
import com.xvip.pcenter.controller.utils.IPUtil;
import com.xvip.pcenter.controller.utils.UserUtils;
import com.xvip.pcenter.intf.DO.PayBizInfoDO;
import com.xvip.pcenter.intf.DO.ResponseDO;
import com.xvip.pcenter.intf.UserService;
import com.xvip.pcenter.intf.VipOrderService;
import com.xvip.pcenter.intf.constants.CookieConstant;
import com.xvip.pcenter.intf.constants.KeyConstant;
import com.xvip.pcenter.intf.entity.PayOrder;
import com.xvip.pcenter.intf.entity.User;
import com.xvip.pcenter.intf.entity.VipOrder;
import com.xvip.pcenter.intf.enums.BizEnum;
import com.xvip.pcenter.intf.enums.OrderStatusEnum;
import com.xvip.pcenter.intf.enums.PlatformEnum;
import com.xvip.pcenter.intf.utils.HttpClientUtils;
import com.xvip.pcenter.intf.utils.JsonUtils;
import com.xvip.pcenter.intf.utils.security.MD5Signature;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.client.RestTemplate;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.util.Map;

@RequestMapping("/vip/order")
@Controller
@Slf4j
public class VipOrderController extends BaseController {

    @Resource
    private VipOrderService vipOrderService;


    @GetMapping("/toPay")
    public String showLogin( Model model, HttpServletRequest request) throws Exception {
        log.info("to pay vip order" );

        //2 判断用户有没有登录
        int userId = UserUtils.dealuser(DOMAIN ,request);

        if(userId == 0){
            return "redirect:" + "/u/login?callback=/vip/order/toPay";
        }

        model.addAttribute("goods" ,"498超值会员卡");
        model.addAttribute("amount" ,"498");
        return "vipOrder";
    }

    @RequestMapping("/ajax/toPay")
    @ResponseBody
    public ResponseDO payOrder(BigDecimal amount ,HttpServletRequest request) throws Exception {
        log.info("amount =:" + amount.toString());

        //1 校验参数
        int userId = UserUtils.dealuser(DOMAIN, request);
        if(userId == 0){
            return ResponseDO.fail(NOT_LOGIN);
        }
        //1 insert vip order
        VipOrder vipOrder = new VipOrder();
        vipOrder.setUserId(userId);
        vipOrder.setStatus(OrderStatusEnum.NotPay.getId());
        vipOrder.setAmount(amount);
        vipOrderService.insert(vipOrder);

        //3 调用Pay order ,返回的payOrderId, http请求
        PayOrder order = new PayOrder();
        order.setUserId(userId);
        order.setAmount(vipOrder.getAmount());
        order.setBizId(BizEnum.VIP.getId());
        order.setBizOrderId(vipOrder.getId());
        order.setStatus(OrderStatusEnum.NotPay.getId());
        order.setCallbackUrl("/vip/order/orderCallback");
        order.setReturnUrl("/vip/order/toPay");
        order.setPlatformId(PlatformEnum.PC.getId());
        order.setTitle("VIP订单" + vipOrder.getId());
        order.setMsg("发起支付");
        order.setUserIp(IPUtil.getRequestIP(request));

        String json = JsonUtils.toStr(order);
        Map<String ,String> map = JsonUtils.convert2Map(json);


        String ret = HttpClientUtils.executePostHttpClientUTF("http://127.0.0.1:8080/pay/order/create", map);
        log.info("to pay order ,ret =:" + ret );


        return (ResponseDO) JsonUtils.convert(ret, ResponseDO.class);
    }


    @PostMapping("/orderCallback")
    @ResponseBody
    public boolean callback(PayBizInfoDO infoDO, HttpServletRequest request){
        VipOrder order = vipOrderService.loadById(infoDO.getBizOrderId());
        //
        if(order == null){
            return false;
        }
        if( order.getStatus() != OrderStatusEnum.PaySuccess.getId()){
            //更新
            order.setStatus(OrderStatusEnum.PaySuccess.getId());
            vipOrderService.update(order);
        }

        return  true;

    }



}
