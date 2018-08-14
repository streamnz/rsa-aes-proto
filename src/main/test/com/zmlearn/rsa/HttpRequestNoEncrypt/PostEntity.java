package com.zmlearn.rsa.HttpRequestNoEncrypt;

import com.zmlearn.rsa.code.MD5;
import org.apache.http.Header;
import org.apache.http.HttpEntity;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.ByteArrayEntity;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.Charset;
import java.util.zip.GZIPOutputStream;

public class PostEntity {

    private String httpUrl;
    private String data;
    private int statusCode;
    private String resp;

    private String fullRequest;
    private String fullResponse;

    public PostEntity(String httpUrl,String data) {
        this.httpUrl = httpUrl;
        this.data=data;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public String getResp() {
        return resp;
    }

    protected String serverSign(String decodeData,String appSecret) {
        return MD5.hash(decodeData + appSecret, Charset.forName("UTF-8"));
    }

    public PostEntity invoke(boolean useGzip) {
        RequestConfig requestConfig = RequestConfig.custom()
                .setSocketTimeout(30000)
                .setConnectTimeout(30000)
                .setConnectionRequestTimeout(30000)
                .build();

        HttpPost httpPost = new HttpPost(httpUrl);// 创建get请求

        httpPost.setHeader("User-Agent","Mozilla/5.0 (Macintosh; Intel Mac OS X 10_12_2) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/59.0.3071.109 Safari/537.36");

        //完整请求报文
        fullRequest = this.httpUrl + "\n\n"+this.data+"\n\n"+ joinHeaders(httpPost.getAllHeaders());

        CloseableHttpClient httpClient = null;
        CloseableHttpResponse response = null;
        HttpEntity entity = null;
        try {
            // 创建默认的httpClient实例.
            try{
                httpClient = HttpClients.createDefault();
            }catch(Exception ex){
                ex.printStackTrace();
            }
            httpPost.setConfig(requestConfig);

            if(!useGzip) {
                httpPost.setEntity(new StringEntity(this.data, "UTF-8"));
            }else {
                httpPost.setHeader("Content-Encoding", "gzip");
//                httpPost.setHeader("Transfer-Encoding", "chunked");
                ByteArrayOutputStream originalContent = new ByteArrayOutputStream();
                originalContent
                        .write(this.data.getBytes(Charset.forName("UTF-8")));

                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                GZIPOutputStream gzipOut = new GZIPOutputStream(baos);
                originalContent.writeTo(gzipOut);
                gzipOut.finish();

                httpPost.setEntity((new ByteArrayEntity(baos
                        .toByteArray(), org.apache.http.entity.ContentType.TEXT_PLAIN)));

            }

            // 执行请求
            response = httpClient.execute(httpPost);
            entity = response.getEntity();
            resp = EntityUtils.toString(entity, "UTF-8");

            statusCode = response.getStatusLine().getStatusCode();

            //完整响应报文
            fullResponse = response.getStatusLine().toString() + "\n" + resp + "\n\n" + joinHeaders(response.getAllHeaders());

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            // 关闭连接,释放资源
            if (response != null) {
                try {
                    response.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
            if (httpClient != null) {
                try {
                    httpClient.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
        return this;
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


    @Override
    public String toString() {
        return "request:"+this.fullRequest+"\nresponse:"+this.fullResponse;
    }

    public String fullResponseStr() {
        return this.fullResponse;
    }
}

