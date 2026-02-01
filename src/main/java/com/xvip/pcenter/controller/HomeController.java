package com.xvip.pcenter.controller;


import com.xvip.pcenter.intf.DO.ResponseDO;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

@Controller
@RequestMapping("")
public class HomeController {



    @GetMapping("")
    public String showHome(HttpServletRequest request){
        return "index";
    }


    @RequestMapping("/getUserListByGender")
    @ResponseBody
    public ResponseDO getUserListByGender(int gender) {

        //返回列表
        return ResponseDO.success("");
    }






}
