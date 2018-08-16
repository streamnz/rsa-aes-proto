package com.us.example.controller;

import com.alibaba.fastjson.JSON;
import com.us.example.common.CommonAction;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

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
    @ResponseBody
    public String decodeString(@RequestParam String param, HttpServletRequest request){
        String encryptBody = null;
        Map<String,String> result = new HashMap<>();
        String sign = request.getHeader("sign");
        String zipStr = request.getHeader("zip");
        Integer zip = 0;
        try {
            byte[] bodyData= param.getBytes("utf-8");
            log.info("param"+param);
            if (!StringUtils.isEmpty(zipStr) && 1 == Integer.parseInt(zipStr)){
                zip = 1 ;
            }
            String bodyString = decodeBody(bodyData,zip);
            String checkSign = sign(bodyString);
            if (StringUtils.isEmpty(sign) || StringUtils.isEmpty(checkSign) || !sign.equals(checkSign) ){
                result.put("code","501");
                result.put("message","签名错误");
                return  JSON.toJSONString(result);
            }
            log.info("decodeBodyString"+bodyString);
            Map<String,Object> par = new HashMap<>();
            par.put("getFromClient",bodyString);
            par.put("add in server randomly ",200);
            JSON json = (JSON) JSON.toJSON(par);
            encryptBody = buildResponse(json,zip);
            result.put("code","200");
            result.put("message",encryptBody);
           log.info("response json: "+JSON.toJSONString(result));
        } catch (Throwable throwable) {
            log.error("======decode error======");
            result.put("code","200");
            result.put("message",encryptBody);
        }
        return  JSON.toJSONString(result);
    }
}
