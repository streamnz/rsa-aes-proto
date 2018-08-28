package com.us.example.controller;

import com.alibaba.fastjson.JSON;
import com.us.example.bean.Person;
import com.us.example.common.CommonAction;
import com.us.example.common.EncryptToDecrypt;
import com.us.example.common.code.AESUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import java.nio.charset.Charset;
import java.util.HashMap;
import java.util.Map;

@Controller
@Slf4j
public class HomeController extends CommonAction {

    @RequestMapping(value = "/",method = RequestMethod.GET)
    public String home(Model model){

        return "index";
    }

    @RequestMapping(value = "/ajax",method = RequestMethod.POST)
    @ResponseBody
    public String ajax(){
        Person person = new Person(1,"hello ajax",29,"this supporse to be a json");
        return JSON.toJSONString(person);
    }

    @RequestMapping(value = "/toencrypt",method =RequestMethod.POST)
    @ResponseBody
    public String testEncrypt(HttpServletRequest request, @RequestBody String body) throws Exception {
        request.setCharacterEncoding("utf8");
        String param = request.getParameter("param");
        String aesEncryptBody = request.getParameter("aesEncryptBody");
        if (StringUtils.isEmpty(param)){
            return null;
        }
        String aesKey = null;
        Map<String,String>  result = new HashMap<>();
        try {
            byte[] bodyData = EncryptToDecrypt.hexStringToBytes(param);
            log.info("bodyData.length: "+bodyData.length);

            byte[] de_result = EncryptToDecrypt.rsaDecodeByPrivateKey(bodyData);
            log.info("de_result.length: "+de_result.length);

            aesKey = new String(de_result, Charset.forName("UTF-8"));
            log.info("aesKey: "+aesKey);
        } catch (Exception e) {
            e.printStackTrace();
            return JSON.toJSONString(new Person(1," DecryptString is null!",29,"hola"));
        }
         if (StringUtils.isEmpty(aesKey)){
            return JSON.toJSONString(new Person(1," DecryptString is null!",29,"hola"));
        }
        String aesDecrBody = AESUtils.aesDecrypt(aesEncryptBody,aesKey);
        log.info("aes Decrypt body :"+aesDecrBody);

        String responseBody = "hello world";

        String aesEncryptResponse = AESUtils.aesEncrypt(responseBody,aesKey);

        String encryptHexStr = null;
         try {
             byte[] encrypt = EncryptToDecrypt.rsaEncodeByPrivateKeyNoPadding(aesEncryptResponse.getBytes("utf-8"));
            encryptHexStr = EncryptToDecrypt.bytesToHexString(encrypt);
        } catch (Throwable throwable) {
            throwable.printStackTrace();
        }
        log.info("return rsa encrypt body: "+ encryptHexStr);
        return JSON.toJSONString(encryptHexStr);
    }


}
