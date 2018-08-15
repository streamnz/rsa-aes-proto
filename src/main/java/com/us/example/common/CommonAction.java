package com.us.example.common;

import com.alibaba.fastjson.JSON;
import com.us.example.common.code.AES;
import com.us.example.common.code.Base64;
import com.us.example.common.code.MD5;
import com.us.example.common.utils.RandomUtils;
import com.us.example.common.utils.ZipUtils;
import org.springframework.util.StringUtils;

import java.net.URLEncoder;
import java.nio.ByteBuffer;
import java.nio.charset.Charset;

public class CommonAction {
    /** 请求签名 */
    protected String sign;

    protected Integer zip;

    protected int contentLength;

    protected String secretKey;
    protected byte[] secretKeyBytes;

    /** 明文body的三种数据格式 */
    protected byte[] bodyData;
    protected String bodyString;
    protected JSON bodyJson;

    public void decodeBody() throws Throwable {
        if (bodyData == null || bodyData.length < 1) throw new Exception("Decode bodyString data is null");

        bodyData = Base64.decode(this.bodyData, 0, this.bodyData.length, 0);

        if (bodyData == null) {
            throw new Exception("Base64 decode is null.");
        }

        byte[] secretKeyLenBytes = new byte[4];
        System.arraycopy(bodyData, 0, secretKeyLenBytes, 0, 4);
        int secretKeyLen = Bytes.toInt(secretKeyLenBytes);
        if (secretKeyLen < 0) {
            throw new Exception("AES secret key length less than 0.");
        }

        if (secretKeyLen >= bodyData.length) {
            throw new Exception("AES secret key length greater than bytes length.");
        }

        secretKeyBytes = new byte[secretKeyLen];
        System.arraycopy(bodyData, 4, secretKeyBytes, 0, secretKeyLen);
        secretKeyBytes = EncryptToDecrypt.rsaDecodeByPrivateKey(secretKeyBytes);
        if (secretKeyBytes != null && secretKeyBytes.length > 0){
            secretKey = new String(secretKeyBytes, Charset.forName("UTF-8"));
        }

        byte[] dataLenBytes = new byte[4];
        System.arraycopy(bodyData, 4 + secretKeyLen, dataLenBytes, 0, 4);
        int dataLen = Bytes.toInt(dataLenBytes);
        if (dataLen < 0) {
            throw new Exception("Data length less than 0.");
        }

        if (dataLen >= bodyData.length) {
            throw new Exception("Data length greater than bytes length.");
        }

        byte[] data = new byte[dataLen];
        System.arraycopy(bodyData, 8 + secretKeyLen, data, 0, dataLen);
        AES aes = new AES(secretKeyBytes);
        bodyData = aes.decode(data);
        if (bodyData == null || bodyData.length < 1) {
            throw new Exception("Decode data result is null.");
        }
        if (zip != null && zip == 1) {
            bodyData = ZipUtils.unzip(bodyData);
        }
        if (bodyData == null || bodyData.length < 1) {
            throw new Exception("ungzip data result is null.");
        }
        bodyString = new String(bodyData, Charset.forName("UTF-8")).trim();
    }

    private String base64Result(byte[] bytes) throws Throwable {
        if (zip != null && zip == 1) {
            bytes = ZipUtils.gzip(bytes);
        }
        AES aes = new AES(secretKeyBytes);
        byte[] encodeBody = aes.encode(bytes);
        return Base64.encodeBytes(encodeBody);
    }

    private String serverSign(String appSecret) {
        return MD5.hash(bodyString + appSecret, Charset.forName("UTF-8"));
    }

    private String resultSign(String resultData, String appSecret) {
        if (StringUtils.isEmpty(resultData)) return null;
        return MD5.hash(resultData + appSecret, Charset.forName("UTF-8"));
    }

    public String buildBody(JSON json) throws Exception {
        //LOGGER.info("Request aes key:[" + aesKey + "]");
        String aesKey = RandomUtils.randomText(16, 16).toLowerCase();
        byte[] aesKeyBytes = aesKey.getBytes(Charset.forName("UTF-8"));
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
        int length = data.length;
        String result = Base64.encode(data).replaceAll("\n","");
        //deal with base64 "+"problem in url
        String result2 = URLEncoder.encode(result,"UTF-8");
        return result2;
    }
    protected byte[] encode(byte[] data) {
        try {
            return EncryptToDecrypt.rsaEncodeByPublicKey(data);
        } catch (Throwable throwable) {
            System.out.println(throwable);
        }
        return null;
    }


}
