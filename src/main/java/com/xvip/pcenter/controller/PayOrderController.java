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

import com.xvip.pcenter.intf.DO.ResponseDO;
import com.xvip.pcenter.intf.PayOrderService;
import com.xvip.pcenter.intf.entity.PayOrder;
import com.xvip.pcenter.intf.enums.BizEnum;
import com.xvip.pcenter.intf.enums.OrderStatusEnum;
import com.xvip.pcenter.intf.enums.PlatformEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

@RequestMapping("/pay/order")
@Controller
@Slf4j
public class PayOrderController extends BaseController {

    @Resource
    private PayOrderService payOrderService;

    @RequestMapping("/create")
    @ResponseBody
    public ResponseDO payOrder(PayOrder order, HttpServletRequest request) throws Exception {
        log.info("to pay order , order =" + order);

        //1 用户登录的判断
        //int usrId = UserUtils.dealuser(DOMAIN, request);


        //2 校验参数
        String ret = verifyParams(order);
        if(! StringUtils.equals(ret, SUCCESS)){
            log.info("valid params ");
            return ResponseDO.fail(ret);
        }

        //3 判断 是否存在老订单 -》 支付状态 -》没支付成功 -》场景
        PayOrder tempOrder = payOrderService.loadByBizIdAndBizOrderId(BizEnum.getById(order.getBizId()), order.getBizOrderId());
        if(tempOrder != null){
            if(tempOrder.getStatus() == OrderStatusEnum.PaySuccess.getId()){
                return ResponseDO.fail("订单已支付成功");
            }
            if(tempOrder.getAmount().compareTo(order.getAmount()) != 0){
                tempOrder.setAmount(order.getAmount());
                payOrderService.update(tempOrder);
                return ResponseDO.success(tempOrder.getId());
            }
        }
        //不存在，就插入
        payOrderService.insert(order);

        return ResponseDO.success(order.getId());
    }

    @GetMapping("/{orderId}")
    public String toPay(@PathVariable int orderId , Model model, HttpServletRequest request) throws Exception {
        log.info("to pay vip order" );
        if(orderId <=0 ){
            return "redirect:/";
        }

        PayOrder payOrder = payOrderService.loadById(orderId);

        //如果是null，或者是订单状态不是未支付
        return "redirect:/pay/unipay/" + orderId;

    }


    private String verifyParams(PayOrder order){
        if(order == null){
            log.warn("");
            return "订单异常";
        }

        if(BizEnum.getById(order.getBizId()) == null || order.getBizOrderId() <=0){
            return "订单异常";
        }

        if(PlatformEnum.getById(order.getPlatformId()) == null){
            return "访问平台不正确";
        }

        if(StringUtils.isEmpty(order.getCallbackUrl())  || StringUtils.isEmpty(order.getReturnUrl())){
            return "回调参数不能为空";
        }

        return SUCCESS;
    }



}
