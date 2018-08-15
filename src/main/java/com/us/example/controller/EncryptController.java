package com.us.example.controller;

import com.alibaba.fastjson.JSON;
import com.us.example.bean.Person;
import com.us.example.common.CommonAction;
import com.us.example.service.DemoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping(value = "/encrypt")
@Api(value = "decrypt encrypt",description = "接口的加密解密操作")
public class EncryptController extends CommonAction {

    private static final Logger log = LoggerFactory.getLogger(EncryptController.class);

    @Autowired
    private DemoService demoService;

    @RequestMapping(value = "/param",method = RequestMethod.POST)
    @ApiOperation(nickname = "param",value = "string",notes = "")
    @ResponseBody
    public String decodeString(@RequestParam String param){
        String encryptBody = null;
        Map<String,String> result = new HashMap<>();
        try {
            byte[] bodyData= param.getBytes("utf-8");
            log.info("param"+param);
            String bodyString = decodeBody(bodyData,0);
            log.info("decodeBodyString"+bodyString);
            Map<String,Object> par = new HashMap<>();
            par.put("getFromClient",bodyString);
            par.put("response",200);
            JSON json = (JSON) JSON.toJSON(par);
            encryptBody = buildResponse(json,0);
            result.put("result",encryptBody);
            log.info("response json: "+JSON.toJSONString(result));
        } catch (Throwable throwable) {
            log.error("======decode error======");
        }
        return  JSON.toJSONString(result);
    }
}
