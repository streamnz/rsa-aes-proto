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
        try {
            bodyData= param.getBytes("utf-8");
            System.out.println("param: "+param);
            decodeBody();
            System.out.println("decodeBodyString:"+bodyString);
            Person person = JSON.parseObject(bodyString,Person.class);
            Map<String,Object> result = new HashMap<>();
            result.put("person",person);
            result.put("result","传回的加密参数");
            JSON json = (JSON) JSON.toJSON(result);
            encryptBody = buildBody(json);

        } catch (Throwable throwable) {
            log.error("======decode error======");
        }
        return encryptBody;
    }
}
