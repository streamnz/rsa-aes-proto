package com.us.example.controller;

import com.alibaba.fastjson.JSON;
import com.us.example.bean.Person;
import com.us.example.common.CommonAction;
import com.us.example.common.RSAUtils.RSAUtils1;
import lombok.extern.slf4j.Slf4j;
import org.bouncycastle.util.encoders.Base64;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import java.io.UnsupportedEncodingException;
import java.nio.charset.Charset;
import java.security.interfaces.RSAPrivateKey;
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
    public String testEncrypt(HttpServletRequest request, @RequestBody String body) throws UnsupportedEncodingException {
        request.setCharacterEncoding("utf8");
//        Map<String,String> paramMap = new HashMap<>();
//        Gson gson = new Gson();
//        paramMap = gson.fromJson(body,  new HashMap<String,String>().getClass());
//        String param = request.getParameter("param");
//        if (paramMap != null){
//            param = paramMap.get("param");
//        }
//        log.info("param: "+param);
//        if (StringUtils.isEmpty(param)){
//            return "param is null";
//        }
        String param = request.getParameter("param");
        if (StringUtils.isEmpty(param)){
            return null;
        }
        String bodyString = null;
        Map<String,String>  result = new HashMap<>();
        try {
//            BigInteger c = new BigInteger(param,16);
//            log.info("c: "+c);
//            byte[] bodyData = new BigInteger(param, 16).toByteArray();
//
//            byte[] bodyData= param.getBytes("utf-8");
//            log.info("bodyData.length: "+bodyData.length);
            byte[] bodyData = RSAUtils1.hexStringToBytes(param);
//            log.info(bodyData.toString());
//            log.info("bodyData.length: "+bodyData.length);

//            byte[] bodyData = c.toByteArray();
//            log.info("param.getBytes: "+bodyData1);
//            log.info("param.BigInteger: "+bodyData);

//            byte[] bodyData = Base64.decode(param);
            log.info("bodyData.length: "+bodyData.length);
//            byte[] de_result = EncryptToDecrypt.rsaDecodeByPrivateKey(bodyData);
//            byte[] private_exponent = new BigInteger("286498a4d8b4efbd7580a7d63e210e6fa088398f1f2f87e150193c026a7d0ce35180be3ad629af63fc68c06960724c6e337a57d0231a01d925d318e5f299bde574b2c4b7f31fb4f14090a82d37aa3ce4fb8448a1d3f42cd3faec58b61692161b473fbeceac8938aabc14464c5ebf047bbb68bbff43240eebb126ea9d80088481",16).toByteArray();
//            byte[] module_exponent = new BigInteger("286498a4d8b4efbd7580a7d63e210e6fa088398f1f2f87e150193c026a7d0ce35180be3ad629af63fc68c06960724c6e337a57d0231a01d925d318e5f299bde574b2c4b7f31fb4f14090a82d37aa3ce4fb8448a1d3f42cd3faec58b61692161b473fbeceac8938aabc14464c5ebf047bbb68bbff43240eebb126ea9d80088481",16).toByteArray();
            RSAPrivateKey privateKey = RSAUtils1.generateRSAPrivateKey("980d6ceba3cd305a6b6e3681c7596161975cdf7e7f154eae09dc1f9457dd49f7aee47fcd7b6f46570bbeaaa8a3eae5cdf2118458449ca49d9fc78461ec2c972742c8b803e7608efbce5f4f6864920a9d456847b8c8197eb642d18781ba63782771854eb55e75d85fc3a0e3e9fdae2ff98d4014423553ab26e0a6d08172731793",
                    "286498a4d8b4efbd7580a7d63e210e6fa088398f1f2f87e150193c026a7d0ce35180be3ad629af63fc68c06960724c6e337a57d0231a01d925d318e5f299bde574b2c4b7f31fb4f14090a82d37aa3ce4fb8448a1d3f42cd3faec58b61692161b473fbeceac8938aabc14464c5ebf047bbb68bbff43240eebb126ea9d80088481");
            byte[] de_result = RSAUtils1.decrypt(privateKey,bodyData);
            log.info("de_result.length: "+de_result.length);

//            String decryptStr = Base64.encodeBase64String(de_result);
//            log.info("decryptStr: "+decryptStr);
//
//            byte[] debase64 = Base64.decodeBase64(de_result);
//            log.info("debase64.length: "+debase64.length);


            bodyString = new String(de_result, Charset.forName("UTF-8"));
            log.info(bodyString);
        } catch (Exception e) {
            e.printStackTrace();
            return JSON.toJSONString(new Person(1," DecryptString is null!",29,"hola"));
        }
         if (StringUtils.isEmpty(bodyString)){
            return JSON.toJSONString(new Person(1," DecryptString is null!",29,"hola"));
        }
        result.put("body",""+bodyString);
        return JSON.toJSONString(result);
    }


}
