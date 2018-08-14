package com.us.example.common.clientment;


import com.alibaba.fastjson.JSON;

/**
 * Date: 2017/9/19
 * Time: 15:46
 *
 * @author luob
 */
public class RequestResult {
    private String secret;
    private String result;

    public RequestResult() {
    }

    public RequestResult(String secret, String result) {
        this.secret = secret;
        this.result = result;
    }

    public String getSecret() {
        return secret;
    }

    public void setSecret(String secret) {
        this.secret = secret;
    }

    public String getResult() {
        return result;
    }

    public void setResult(String result) {
        this.result = result;
    }

    @Override
    public String toString() {
        return JSON.toJSONString(this);
    }
}
