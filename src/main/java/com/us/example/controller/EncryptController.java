package com.us.example.controller;

import com.alibaba.fastjson.JSON;
import com.us.example.common.CommonAction;
import com.us.example.constent.HttpResponseEnum;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping(value = "/encrypt")
@Api(value = "decrypt encrypt",description = "接口的加密解密操作")
public class EncryptController extends CommonAction {

    private static final Logger log = LoggerFactory.getLogger(EncryptController.class);

    @RequestMapping(value = "/param",method = RequestMethod.POST)
    @ApiOperation(nickname = "param",value = "string",notes = "")
    public void decodeString(HttpServletRequest request){
        try {
            //get params in Jsonform,cast to the type u need
            String params = (String) request.getAttribute("params");

            String bodyString = params;
            Map<String,Object> par = new HashMap<>();
            par.put("getFromClient",bodyString);
            par.put("add in server randomly ",20030300);
            String msgBeforeEncrypt =  JSON.toJSONString(par);

            request.setAttribute("code", HttpResponseEnum.SUCCESS_TO_DECRYPT.getVal());
            request.setAttribute("message",msgBeforeEncrypt);
        } catch (Throwable throwable) {
            log.error("======decode error======");
            request.setAttribute("code",HttpResponseEnum.UNKNOWN_EXCEPTION_IN_SERVER.getVal());
            request.setAttribute("message",HttpResponseEnum.UNKNOWN_EXCEPTION_IN_SERVER.getDesc()+"ACTION");
        }
    }
}
