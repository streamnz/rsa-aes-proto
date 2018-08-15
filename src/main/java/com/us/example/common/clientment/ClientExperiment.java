package com.us.example.common.clientment;

import com.alibaba.fastjson.JSON;
import com.us.example.common.EncryptToDecrypt;
import com.us.example.common.code.AES;
import com.us.example.common.code.Base64;
import com.us.example.common.code.MD5;
import com.us.example.common.utils.HttpClient;
import com.us.example.common.utils.HttpsClient;
import com.us.example.common.utils.RandomUtils;
import com.us.example.common.utils.ZipUtils;
import org.apache.log4j.Logger;
import org.springframework.util.StringUtils;

import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.charset.Charset;

public class ClientExperiment {

    protected static final Logger LOGGER = Logger.getLogger(ClientExperiment.class);

    protected Integer zip = 0;
    private String path = "http://localhost"; //production  "http://api.im.mob.com"
    private int port = 8080;
    protected String aesKey;
    protected byte[] aesKeyBytes;


    protected RequestResult httpRequest(String url, JSON json) throws Throwable {
        HttpClient client = new HttpClient();
        RequestResult requestResult = new RequestResult();
        try {
            aesKey = RandomUtils.randomText(16, 16).toLowerCase();
            aesKeyBytes = aesKey.getBytes(Charset.forName("UTF-8"));
            requestResult.setSecret(aesKey);

            client.setMethod("post");
            client.setCharset("utf-8");
            client.setConnectTimeout(180000);
            client.setReadTimeout(180000);
            client.setRequestHeader("sign", sign(json));
            client.setRequestHeader("accept","text/plain");

            client.open(url);
            client.post(buildBody(json));

            int responseCode = client.getResponseCode();
            int contentLength = client.getContentLength();
            if (responseCode == 200) {
                String zip = client.getResponseHeader("zip");
                String result = client.readAsString();
                result = decodeData(result, StringUtils.isEmpty(zip) ? 0 : Integer.parseInt(zip));
                LOGGER.info("--success:[" + url + "]-->[" + responseCode + "][" + result + "]");
                requestResult.setResult(result);
                return requestResult;
            } else {
                InputStream inputStream = client.getInputStream();
                LOGGER.info("--failure:[" + url + "]-->[" + responseCode + "][" + client.getResponseMessage() + "]");
                return null;
            }
        } catch (Exception e) {
            LOGGER.error(e);
            return null;
        } finally {
            client.close();
        }
    }

    protected RequestResult httpsRequest(String url, JSON json) throws Throwable {
        RequestResult requestResult = new RequestResult();
        try {
            aesKey = RandomUtils.randomText(16, 16).toLowerCase();
            aesKeyBytes = aesKey.getBytes(Charset.forName("UTF-8"));
            requestResult.setSecret(aesKey);

            HttpsClient client = new HttpsClient();
            client.setMethod("POST");
            client.setCharset("utf-8");
            client.setConnectTimeout(180000);
            client.setReadTimeout(180000);

            client.setRequestHeader("sign", sign(json));

            client.open(url);
            client.post(buildBody(json));

            int responseCode = client.getResponseCode();
            if (responseCode == 200) {
                String zip = client.getResponseHeader("zip");
                String result = client.readAsString();
                result = decodeData(result, StringUtils.isEmpty(zip) ? 0 : Integer.parseInt(zip));
                LOGGER.info("--success:[" + url + "]-->[" + responseCode + "][" + result + "]");
                requestResult.setResult(result);
                return requestResult;
            } else {
                LOGGER.info("--failure:[" + url + "]-->[" + responseCode + "][" + client.getResponseMessage() + "]");
                return null;
            }
        } catch (Exception e) {
            LOGGER.error(e);
            return null;
        }
    }

    protected byte[] buildBody(JSON json) throws Exception {
        //LOGGER.info("Request aes key:[" + aesKey + "]");
        AES aes = new AES(aesKeyBytes);

        String jsonStr = JSON.toJSONString(json);
        byte[] body=jsonStr.getBytes("UTF-8");

        if (zip == 1) {
            body = ZipUtils.zip(body);
        }
        body = aes.encode(body);
        int bodyLen = body.length;

        byte[] encodeAesKeyBytes = encode(aesKeyBytes);
        int encodeAesKeyLen = encodeAesKeyBytes.length;

        byte[] data = new byte[8 + encodeAesKeyLen + bodyLen];

        ByteBuffer b = ByteBuffer.allocate(4);
        b.putInt(encodeAesKeyLen);
        System.arraycopy(b.array(), 0, data, 0, 4);

        System.arraycopy(encodeAesKeyBytes, 0, data, 4, encodeAesKeyLen);

        b = ByteBuffer.allocate(4);
        b.putInt(bodyLen);
        System.arraycopy(b.array(), 0, data, 4 + encodeAesKeyLen, 4);

        System.arraycopy(body, 0, data, 8 + encodeAesKeyLen, body.length);
        String result = Base64.encode(data).replaceAll("\n", "");
        byte[] decrypt = result.getBytes(Charset.forName("UTF-8"));
        int length = decrypt.length;
        return decrypt;
    }

    protected String decodeData(String result, Integer zip) throws Throwable {
        if (StringUtils.isEmpty(result)) return null;
        byte[] resultData = Base64.decode(result);

        if (resultData == null) {
            throw new Exception("Base64 decode is null.");
        }

        AES aes = new AES(aesKeyBytes);
        resultData = aes.decode(resultData);
        if (resultData == null || resultData.length < 1) {
            throw new Exception("Decode data result is null.");
        }
        if (zip != null && zip == 1) {
            resultData = ZipUtils.unzip(resultData);
        }
        if (resultData == null || resultData.length < 1) {
            throw new Exception("ungzip data result is null.");
        }
        return new String(resultData,Charset.forName("UTF-8")).trim();
    }

    protected String sign(JSON json) {
        return MD5.hash(json.toJSONString() , Charset.forName("UTF-8"));
    }

    protected byte[] encode(byte[] data) {
        try {
            return EncryptToDecrypt.rsaEncodeByPublicKey(data);
        } catch (Throwable throwable) {
            LOGGER.error(throwable);
            return null;
        }
    }

    protected byte[] rsaDecode(byte[] data) {
        try {
            return EncryptToDecrypt.rsaDecodeByPublicKey(data);
        } catch (Throwable throwable) {
            LOGGER.error(throwable);
            return null;
        }
    }
}
