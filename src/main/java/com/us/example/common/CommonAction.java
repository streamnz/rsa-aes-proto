package com.us.example.common;

import com.alibaba.fastjson.JSON;
import com.us.example.common.code.AES;
import com.us.example.common.code.Base64;
import com.us.example.common.code.MD5;
import com.us.example.common.utils.ZipUtils;
import org.springframework.util.StringUtils;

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

    protected void decodeBody() throws Throwable {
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


}
