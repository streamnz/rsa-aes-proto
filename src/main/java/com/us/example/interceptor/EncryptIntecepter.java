package com.us.example.interceptor;

import com.alibaba.fastjson.JSON;
import com.us.example.common.CommonAction;
import com.us.example.constent.HttpResponseEnum;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.HashMap;
import java.util.Map;

@Component
public class EncryptIntecepter extends CommonAction implements HandlerInterceptor  {

    private static final Logger log = LoggerFactory.getLogger(EncryptIntecepter.class);
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object o) throws Exception {
        String param = request.getParameter("param");
        Map<String,String> result = new HashMap<>();
        String sign = request.getHeader("sign");
        String zipStr = request.getHeader("zip");
        Integer zip = 0;
        log.info(param);
        try {
            byte[] bodyData= param.getBytes("utf-8");
            log.info("param"+param);
            if (!StringUtils.isEmpty(zipStr) && 1 == Integer.parseInt(zipStr)){
                zip = 1 ;
            }
            String bodyString = decodeBody(bodyData,zip);
            String checkSign = sign(bodyString);
            if (StringUtils.isEmpty(sign) || StringUtils.isEmpty(checkSign) || !sign.equals(checkSign) ){
                result.put("code", HttpResponseEnum.SIGN_NOT_CORRECT.getVal());
                result.put("message",HttpResponseEnum.SIGN_NOT_CORRECT.getDesc());
                String resStr =  JSON.toJSONString(result);
                respJson(response,resStr);
                return false;
            }
            request.setAttribute("params",bodyString);
        }  catch (Throwable throwable) {
            log.error(throwable.getMessage());
            result.put("code","5011");
            result.put("message","Unknown Exception in Server:Inteceptor");
            String respStr=  JSON.toJSONString(result);
            respJson(response,respStr);
            return false;
        }
        return true;
    }

    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response, Object o, ModelAndView modelAndView) throws Exception {
        Integer zip = 0;
        String encryptMessage = null;
        String respStr = null;
        Map<String,String> result = new HashMap<>();
        String zipStr = request.getHeader("zip");
        if (!StringUtils.isEmpty(zipStr) && 1 == Integer.parseInt(zipStr)){
            zip = 1 ;
        }
        String code = (String) request.getAttribute("code");
        String message = (String) request.getAttribute("message");
        if ("200".equals(code)){
            encryptMessage = buildResponse(message,zip);
            result.put("code",HttpResponseEnum.SUCCESS_TO_DECRYPT.getVal());
            result.put("message",encryptMessage);
            respStr = JSON.toJSONString(result);
        }else{
            result.put("code",code);
            result.put("message",message);
            respStr = JSON.toJSONString(result);
        }
       respJson(response,respStr);
    }

    private void respJson(HttpServletResponse response,String string) {
        PrintWriter writer = null;
        response.setCharacterEncoding("UTF-8");
        response.setContentType("text/html; charset=utf-8");
        try {
            writer = response.getWriter();
            writer.print(string);

        } catch (IOException e) {
            log.error("response error",e);
        } finally {
            if (writer != null)
                writer.close();
        }
    }
    @Override
    public void afterCompletion(HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse, Object o, Exception e) throws Exception {
//        log.info("Object o:"+JSON.toJSON(o));
    }
}
