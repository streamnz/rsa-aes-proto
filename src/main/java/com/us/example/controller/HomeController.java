package com.us.example.controller;

import com.alibaba.fastjson.JSON;
import com.us.example.bean.Person;
import com.us.example.common.CommonAction;
import com.us.example.common.EncryptToDecrypt;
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
import java.nio.charset.Charset;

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
//            byte[] bodyData = new BigInteger(param, 16).toByteArray();
            byte[] bodyData= param.getBytes("utf-8");
//            bodyData = Base64.decode(bodyData, 0, bodyData.length, 0);
//            bodyData = MobRSACrypter.decodeByPrivateKey(bodyData);
            bodyData = EncryptToDecrypt.rsaDecodeByPrivateKey(bodyData);
            bodyString = new String(bodyData, Charset.forName("UTF-8"));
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
