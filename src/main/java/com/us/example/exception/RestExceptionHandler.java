package com.us.example.exception;

import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import com.us.example.bean.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

@ControllerAdvice(annotations = RestController.class)
@Slf4j
public class RestExceptionHandler {

    @ExceptionHandler(EncryptException.class)
    @ResponseBody
    private Result authExceptionHandler(EncryptException e, HttpServletRequest request) {
        log.error(String.format("身份验证失败，登录账号：%s，登录密码：%s", request.getHeader("mobile"), request.getHeader("password")));
        return Result.errorMessage(e.getMsg());
    }

    @ExceptionHandler(Exception.class)
    @ResponseBody
    private Result serviceExceptionHandler(Exception e, HttpServletRequest request) {
        log.error("系统出现异常", e, request);
        return Result.error();
    }

    public void logError(String msg, Exception ex, HttpServletRequest request) {
        Map<String, String> map = Maps.newHashMap();
        map.put("message", ex.getMessage());
        map.put("from", request.getRemoteAddr());
        String queryString = request.getQueryString();
        map.put("path", queryString != null ? (request.getRequestURI() + "?" + queryString) : request.getRequestURI());
        map.put("method", request.getMethod());

        log.error(JSON.toJSONString(map), ex);
    }
}