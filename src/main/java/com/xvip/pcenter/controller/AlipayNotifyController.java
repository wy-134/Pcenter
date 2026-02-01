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

import com.xvip.pcenter.controller.utils.IPUtil;
import com.xvip.pcenter.intf.DO.PayCallbackDO;
import com.xvip.pcenter.intf.DO.PayChannelDO;
import com.xvip.pcenter.intf.DO.ResponseDO;
import com.xvip.pcenter.intf.PayChannelService;
import com.xvip.pcenter.intf.PayEngineService;
import com.xvip.pcenter.intf.PayStrategy;
import com.xvip.pcenter.intf.PayUnipayService;
import com.xvip.pcenter.intf.entity.PayChannelAudit;
import com.xvip.pcenter.intf.enums.PayChannelEnum;
import com.xvip.pcenter.intf.enums.PayMethodEnum;
import com.xvip.pcenter.intf.enums.PaySourceEnum;
import com.xvip.pcenter.intf.utils.HttpClientUtils;
import com.xvip.pcenter.service.PayStrategyFactory;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.context.PayloadApplicationEvent;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

@RequestMapping("/pay/notify")
@Controller
@Slf4j
public class AlipayNotifyController extends BaseController {

    @Resource
    private PayChannelService payChannelService;

    @Resource
    private PayEngineService payEngineService;

    @PostMapping("alipay")
    @ResponseBody
    public String notify( HttpServletRequest request) {

        log.info("alipay notify" );

        //1 接收参数，重点单独放出来
        Map<String ,String> params = getRequestMap(request.getParameterMap());

        //对方的流程号
        String outTradeNo = params.get("trade_no");
        String tradeNo = params.get("out_trade_no");
        String sign = params.get("sign");
        String status = params.get("trade_status");
        BigDecimal amount = new BigDecimal(params.get("total_fee"));

        //2 验签，不做

        //3 订单成功
        if(!StringUtils.equalsIgnoreCase(status ,"TRADE_SUCCESS")){
            return SUCCESS;
        }
        //4 非严格幂等 非主键并发条件的（这个tradeNo， 有没有已经回调回来的流水）
        PayChannelAudit audit = payChannelService.loadByTradeNoAndSource(tradeNo , PaySourceEnum.AsynIn);

        if(audit !=null){
            log.info("tradeNo payed");
            return SUCCESS;
        }

        //5 业务判断 插入流水
        PayChannelAudit auditOut = payChannelService.loadByTradeNoAndSource(tradeNo , PaySourceEnum.Out);
        if(auditOut ==null){
            log.info("tradeNo no out");
            return SUCCESS;
        }
        //判断金额

        auditOut.setSource(PaySourceEnum.AsynIn.getId());
        auditOut.setOutTradeNo(outTradeNo);
        auditOut.setUserIp(IPUtil.getRequestIP(request));
        payChannelService.insert(auditOut);

        //6 回调unipay
        PayCallbackDO callbackDO = new PayCallbackDO();
        callbackDO.setOrderId(auditOut.getOrderId());
        callbackDO.setKeyId(auditOut.getEngineId());
        callbackDO.setPayed(true);

        String ret = payEngineService.orderCallback(callbackDO)?SUCCESS:FAIL;
        System.out.println("sfsdfdsfsfsfs");
        log.info("ret123");
        return ret;

    }

    public Map<String, String> getRequestMap(Map<String, String[]> parameterMap) {
        Iterator<String> iter = parameterMap.keySet().iterator();
        Map<String, String> tempMap = new HashMap<String, String>();
        while (iter.hasNext()) {
            String key = (String) iter.next();
            Object value = parameterMap.get(key);
            if (value != null && value.getClass().isArray()) {
                Object[] objs = (Object[]) value;
                if (objs.length > 0) {
                    try {
                        tempMap.put(key, objs[0].toString());
                    } catch (Exception e) {
                        log.error("111",e);
                        return tempMap;
                    }
                }
            } else {
                try {
                    tempMap.put(key, value.toString());
                } catch (Exception e) {
                    log.error("111",e);
                    return tempMap;
                }
            }
        }
        return tempMap;
    }


    public static void main(String[] args) {
        Map<String, String> map = new HashMap<String, String>();
        map.put("total_fee", "498.00");
        map.put("out_trade_no", "202502152101431176498");
        map.put("trade_no", "test");
        map.put("buyer_id", "28");
        map.put("use_coupon", "N");
        map.put("notify_time", "2016-03-10 18:01:47");
        map.put("subject", "订单号:1");
        map.put("sign_type", "MD5");
        map.put("is_total_fee_adjust", "N") ;
        map.put("notify_type", "trade_status_sync");
        map.put("gmt_payment", "2016-03-10 18:01:46");
        map.put("trade_status", "TRADE_SUCCESS");
        map.put("discount", "0.00");
        map.put("sign", "da913f731836df2c4df46eb3edd49767");
        map.put("buyer_email", "15996213405");
        map.put("gmt_create", "2016-03-10 18:01:42");
        map.put("price", "30");
        map.put("quantity", "1");
        map.put("seller_id", "1320328101");
        map.put("notify_id", "61c8ce2e99c1419d3474099cb6e40dakee");
        map.put("seller_email", "liuwei@ijiangke.com");
        map.put("payment_type", "1");

        String ret = HttpClientUtils.executePostHttpClient("http://127.0.0.1:8080/pay/notify/alipay", map, "utf-8");
        System.out.println(ret);
    }




}
