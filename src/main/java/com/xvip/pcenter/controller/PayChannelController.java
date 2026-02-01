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

import com.xvip.pcenter.controller.utils.UserUtils;
import com.xvip.pcenter.intf.DO.PayChannelDO;
import com.xvip.pcenter.intf.DO.PayUnipayDO;
import com.xvip.pcenter.intf.DO.ResponseDO;
import com.xvip.pcenter.intf.PayOrderService;
import com.xvip.pcenter.intf.PayStrategy;
import com.xvip.pcenter.intf.PayUnipayService;
import com.xvip.pcenter.intf.entity.PayOrder;
import com.xvip.pcenter.intf.entity.PayUnipay;
import com.xvip.pcenter.intf.enums.OrderStatusEnum;
import com.xvip.pcenter.intf.enums.PayChannelEnum;
import com.xvip.pcenter.intf.enums.PayMethodEnum;
import com.xvip.pcenter.service.PayStrategyFactory;
import freemarker.cache.StrongCacheStorage;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;

@RequestMapping("/pay/channel")
@Controller
@Slf4j
public class PayChannelController extends BaseController {

    @Resource
    private PayStrategyFactory payStrategyFactory;


    /***
     *
     * @param
     * @param request
     * @return
     * @throws Exception
     */
    @PostMapping("/ajax/toPay")
    @ResponseBody
    public ResponseDO pay(PayChannelDO channelDO, HttpServletRequest request) {
        log.info("to pay channel , channel =:" +  channelDO );

        //1 参数检验
       PayStrategy strategy =  payStrategyFactory.getStrategy(PayChannelEnum.getById(channelDO.getPayChannel()) , PayMethodEnum.getById(channelDO.getPayMethod()));

       String url = strategy.pay(channelDO);

       return ResponseDO.success(url);

    }





}
