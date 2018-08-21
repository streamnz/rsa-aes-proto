package com.us.example.controller;

import com.alibaba.fastjson.JSON;
import com.us.example.bean.Person;
import com.us.example.common.CommonAction;
import com.us.example.common.EncryptToDecrypt;
import com.us.example.common.RSAUtils.RSAUtils;
import com.us.example.common.RSAUtils.RSAUtils1;
import com.us.example.common.code.Base64;
import com.us.example.common.rsa.MobRSACrypter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import java.io.UnsupportedEncodingException;
import java.math.BigInteger;
import java.net.URLDecoder;
import java.nio.charset.Charset;
import java.security.PrivateKey;
import java.security.interfaces.RSAPrivateKey;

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
    public String testEncrypt(HttpServletRequest request){
        String param = request.getParameter("param");
        log.info("param: "+param);
        String bodyString = null;
        try {
//            BigInteger c = new BigInteger(param,16);
//            log.info("c: "+c);
//            byte[] bodyData = new BigInteger(param, 16).toByteArray();
//            byte[] bodyData= param.getBytes("utf-8");
            byte[] bodyData = RSAUtils1.hexStringToBytes(param);
//            byte[] bodyData = c.toByteArray();
//            log.info("param.getBytes: "+bodyData1);
//            log.info("param.BigInteger: "+bodyData);

//            bodyData = Base64.decode(bodyData, 0, bodyData.length, 0);
//            bodyData = MobRSACrypter.decodeByPrivateKey(bodyData);
//            bodyData = EncryptToDecrypt.rsaDecodeByPrivateKey(bodyData);
//            byte[] private_exponent = new BigInteger("286498a4d8b4efbd7580a7d63e210e6fa088398f1f2f87e150193c026a7d0ce35180be3ad629af63fc68c06960724c6e337a57d0231a01d925d318e5f299bde574b2c4b7f31fb4f14090a82d37aa3ce4fb8448a1d3f42cd3faec58b61692161b473fbeceac8938aabc14464c5ebf047bbb68bbff43240eebb126ea9d80088481",16).toByteArray();
//            byte[] module_exponent = new BigInteger("286498a4d8b4efbd7580a7d63e210e6fa088398f1f2f87e150193c026a7d0ce35180be3ad629af63fc68c06960724c6e337a57d0231a01d925d318e5f299bde574b2c4b7f31fb4f14090a82d37aa3ce4fb8448a1d3f42cd3faec58b61692161b473fbeceac8938aabc14464c5ebf047bbb68bbff43240eebb126ea9d80088481",16).toByteArray();
            RSAPrivateKey privateKey = RSAUtils1.generateRSAPrivateKey("286498a4d8b4efbd7580a7d63e210e6fa088398f1f2f87e150193c026a7d0ce35180be3ad629af63fc68c06960724c6e337a57d0231a01d925d318e5f299bde574b2c4b7f31fb4f14090a82d37aa3ce4fb8448a1d3f42cd3faec58b61692161b473fbeceac8938aabc14464c5ebf047bbb68bbff43240eebb126ea9d80088481",
                    "286498a4d8b4efbd7580a7d63e210e6fa088398f1f2f87e150193c026a7d0ce35180be3ad629af63fc68c06960724c6e337a57d0231a01d925d318e5f299bde574b2c4b7f31fb4f14090a82d37aa3ce4fb8448a1d3f42cd3faec58b61692161b473fbeceac8938aabc14464c5ebf047bbb68bbff43240eebb126ea9d80088481");
//                        RSAPrivateKey privateKey = RSAUtils.getPrivateKey("286498a4d8b4efbd7580a7d63e210e6fa088398f1f2f87e150193c026a7d0ce35180be3ad629af63fc68c06960724c6e337a57d0231a01d925d318e5f299bde574b2c4b7f31fb4f14090a82d37aa3ce4fb8448a1d3f42cd3faec58b61692161b473fbeceac8938aabc14464c5ebf047bbb68bbff43240eebb126ea9d80088481","286498a4d8b4efbd7580a7d63e210e6fa088398f1f2f87e150193c026a7d0ce35180be3ad629af63fc68c06960724c6e337a57d0231a01d925d318e5f299bde574b2c4b7f31fb4f14090a82d37aa3ce4fb8448a1d3f42cd3faec58b61692161b473fbeceac8938aabc14464c5ebf047bbb68bbff43240eebb126ea9d80088481");
            byte[] de_result = RSAUtils1.decrypt(privateKey,bodyData);
//            byte[] one = new byte[4];
//            System.arraycopy(de_result,0,one,0,4);
            log.info("还原密文：");
            StringBuffer sb = new StringBuffer();
            sb.append(new String(de_result));
            bodyString = sb.reverse().toString();
            log.info(bodyString);
//            bodyString =new String(one,"utf-8");
//            byte[] de_result = RSAUtils.decryptByPrivateKey(bodyData,privateKey);
            bodyString = new String(bodyData, Charset.forName("UTF-8"));
            log.info(bodyString);
        } catch (Exception e) {
            e.printStackTrace();
            return JSON.toJSONString(new Person(1," DecryptString is null!",29,"hola"));
        }
        if (StringUtils.isEmpty(bodyString)){
            return JSON.toJSONString(new Person(1," DecryptString is null!",29,"hola"));
        }
        return bodyString;
    }
}
