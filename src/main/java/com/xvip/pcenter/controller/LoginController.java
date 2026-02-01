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
import com.xvip.pcenter.controller.utils.UserUtils;
import com.xvip.pcenter.intf.DO.ResponseDO;
import com.xvip.pcenter.intf.UserService;
import com.xvip.pcenter.intf.constants.CookieConstant;
import com.xvip.pcenter.intf.constants.KeyConstant;
import com.xvip.pcenter.intf.entity.User;
import com.xvip.pcenter.intf.utils.security.MD5Signature;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Base64;

@RequestMapping("/u/login")
@Controller
@Slf4j
public class LoginController extends BaseController {

    @Resource
    private UserService userService;



    @GetMapping("")
    public String showLogin(String callback, Model model, HttpServletRequest request) throws Exception {
        log.info("callbakck =:" + callback);

        //校验参数
        String call = StringUtils.isEmpty(callback)?INDEX_PAGE : callback;

        //2 判断用户有没有登录，已经登录-》callback
        int userId = UserUtils.dealuser(DOMAIN ,request);

        if(userId != 0){
            return "redirect:" + call;
        }

        model.addAttribute("callback" ,call);
        return "login";
    }

    @RequestMapping("/verify")
    @ResponseBody
    public ResponseDO verify(String userName, String password , HttpServletResponse response) throws Exception {
        log.info("userName = :" + userName + " password=:" + password);
        //1 校验参数

        //2 判断存不存在
        User user = userService.loadByUserName(userName);
        if(user == null){
            return ResponseDO.fail("用户不存在");
        }
        //3 password 验签
        if(MD5Signature.verify(password , user.getPassword(), KeyConstant.MD5_KEY)){
            //4 生成token给前端
            String token = user.getId() + "_" + MD5Signature.sign(user.getId() + "", KeyConstant.MD5_KEY);
            //前端 ->token
            CookieUtil.addCookie(CookieConstant.LOGIN_TOKEN, token, DOMAIN, response);
            return ResponseDO.success(token);
        }else{
            return ResponseDO.fail("用户名或者密码不正确");
        }

    }

}
