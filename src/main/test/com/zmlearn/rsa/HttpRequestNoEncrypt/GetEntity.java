package com.zmlearn.rsa.HttpRequestNoEncrypt;

import com.zmlearn.rsa.code.MD5;
import org.apache.http.Header;
import org.apache.http.HttpEntity;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.nio.charset.Charset;
import java.util.*;

public class GetEntity {

    private String appSecret = "b89d2427a3bc7ad1aea1e1e8c1d36bf3";

    private String httpUrl;
    private int statusCode;
    private String resp;
    private String header_mobile;
    private String header_password;

    private Map<String, Object> par; //参数

    private String fullRequest;

    private String fullResponse;

    public GetEntity(String httpUrl ,Map<String, Object> par,String header_mobile,String header_password) {
        this.httpUrl = httpUrl;
        this.par = par;
        this.header_mobile = header_mobile;
        this.header_password = header_password;
    }

    public GetEntity(String httpUrl ,Map<String, Object> par) {
        this.httpUrl = httpUrl;
        this.par = par;
    }

    public String sort(){
        StringBuffer buffer = new StringBuffer();
        if(par == null){
            return null;
        }
        List<Map.Entry<String, Object>> keys = new ArrayList<Map.Entry<String, Object>>(par.entrySet());
        Collections.sort(keys, new Comparator<Map.Entry<String, Object>>() {
            public int compare(Map.Entry<String, Object> o1, Map.Entry<String, Object> o2) {
                return (o1.getKey()).toString().compareTo(o2.getKey());
            }
        });
        for(Map.Entry<String, Object> key : keys){
            buffer.append(key.getKey()+"="+ key.getValue() +"&");
        }
        if(buffer.length() > 0){
            return buffer.toString().substring(0,buffer.length() - 1);
        }

        return buffer.toString();
    }

    public int getStatusCode() {
        return statusCode;
    }

    public String getResp() {
        return resp;
    }

    public GetEntity invoke() {
        RequestConfig requestConfig = RequestConfig.custom()
                .setSocketTimeout(15000)
                .setConnectTimeout(15000)
                .setConnectionRequestTimeout(15000)
                .build();
        if(par != null){
            httpUrl = httpUrl+"?"+this.sort();
        }

        HttpGet httpGet = new HttpGet(httpUrl);// 创建get请求

        httpGet.setHeader("User-Agent","Mozilla/5.0 (Macintosh; Intel Mac OS X 10_12_2) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/59.0.3071.109 Safari/537.36");
        httpGet.setHeader("password",header_password);
        httpGet.setHeader("mobile",header_mobile);
        //完整请求报文
        fullRequest = this.httpUrl + "\n\n" + joinHeaders(httpGet.getAllHeaders());

        CloseableHttpClient httpClient = null;
        CloseableHttpResponse response = null;
        HttpEntity entity = null;
        try {
            // 创建默认的httpClient实例.
            httpClient = HttpClients.createDefault();
            httpGet.setConfig(requestConfig);
            // 执行请求
            response = httpClient.execute(httpGet);
            entity = response.getEntity();
            resp = EntityUtils.toString(entity, "UTF-8");

            statusCode = response.getStatusLine().getStatusCode();

            //完整响应报文
            fullResponse = response.getStatusLine().toString() + "\n" + resp + "\n\n" + joinHeaders(response.getAllHeaders());

        } catch (Exception e) {

            statusCode=-1;

            resp=fullResponse=e.toString();
        } finally {
            try {
                // 关闭连接,释放资源
                if (response != null) {
                    response.close();
                }
                if (httpClient != null) {
                    httpClient.close();
                }
            } catch (IOException e) {
            }
        }
        return this;
    }

    protected String serverSign(String decodeData,String appSecret) {
        if(StringUtils.isEmpty(decodeData)){
            return MD5.hash(appSecret, Charset.forName("UTF-8"));
        }
        return MD5.hash(decodeData + appSecret, Charset.forName("UTF-8"));
    }
    private String joinHeaders(Header[] headers) {
        String headerStr = "";
        for (Header header : headers) {
            headerStr += header.getName() + " : " + header.getValue() + "\n";
        }

        return headerStr;
    }


    public String fullRequestStr() {

        return this.fullRequest;
    }


    public String fullResponseStr() {
        return this.fullResponse;
    }
}
