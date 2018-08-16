package com.us.example.common;

import com.alibaba.fastjson.JSON;
import com.us.example.common.code.AES;
import com.us.example.common.code.Base64;
import com.us.example.common.code.MD5;
import com.us.example.common.utils.RandomUtils;
import com.us.example.common.utils.ZipUtils;
import com.us.example.constent.HttpResponseEnum;
import com.us.example.exception.EncryptException;
import io.swagger.models.auth.In;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.StringUtils;

import java.net.URLEncoder;
import java.nio.ByteBuffer;
import java.nio.charset.Charset;

public class CommonAction {

    private static final Logger log = LoggerFactory.getLogger(CommonAction.class);


    public String decodeBody(byte[] bodyData,Integer zip) throws EncryptException {
        String aesKey = RandomUtils.randomText(16, 16).toLowerCase();
        byte[] secretKeyBytes = aesKey.getBytes(Charset.forName("UTF-8"));
        String bodyString;
        if (bodyData == null || bodyData.length < 1) {
            throw new EncryptException(HttpResponseEnum.DECRYPT_BODYSTRING_NULL,"Decode bodyString data is null");
        }

        bodyData = Base64.decode(bodyData, 0, bodyData.length, 0);

        if (bodyData == null) {
            throw new EncryptException(HttpResponseEnum.DECRYPT_BASE64_BODYDATA_NULL,"Base64 decode bodyData is null.");
        }

        byte[] secretKeyLenBytes = new byte[4];
        System.arraycopy(bodyData, 0, secretKeyLenBytes, 0, 4);
        int secretKeyLen = Bytes.toInt(secretKeyLenBytes);
        if (secretKeyLen < 0) {
            throw new EncryptException(HttpResponseEnum.DECRYPT_AES_KEYLENGTH_BELOW_ZERO,"AES secret key length less than 0.");
        }

        if (secretKeyLen >= bodyData.length) {
            throw new EncryptException(HttpResponseEnum.DECRYPT_AES_KEYLENGTH_TOO_LARGE,"AES secret key length greater than bytes length.");
        }

        secretKeyBytes = new byte[secretKeyLen];
        System.arraycopy(bodyData, 4, secretKeyBytes, 0, secretKeyLen);
        secretKeyBytes = EncryptToDecrypt.rsaDecodeByPrivateKey(secretKeyBytes);
        if (secretKeyBytes != null && secretKeyBytes.length > 0){
            aesKey = new String(secretKeyBytes, Charset.forName("UTF-8"));
        }

        byte[] dataLenBytes = new byte[4];
        System.arraycopy(bodyData, 4 + secretKeyLen, dataLenBytes, 0, 4);
        int dataLen = Bytes.toInt(dataLenBytes);
        if (dataLen < 0) {
            throw new EncryptException(HttpResponseEnum.DECRYPT_DATALENGTH_TOO_SMALL,"Data length less than 0.");
        }

        if (dataLen >= bodyData.length) {
            throw new EncryptException(HttpResponseEnum.DECRYPT_DATALENGTH_TOO_LARGE,"Data length greater than bytes length.");
        }

        byte[] data = new byte[dataLen];
        System.arraycopy(bodyData, 8 + secretKeyLen, data, 0, dataLen);
        AES aes = new AES(secretKeyBytes);
        bodyData = aes.decode(data);
        if (bodyData == null || bodyData.length < 1) {
            throw new EncryptException(HttpResponseEnum.DECRYPT_DATA_RESULT_NULL,"Decode data result is null.");
        }
        if (zip != null && zip == 1) {
            bodyData = ZipUtils.unzip(bodyData);
        }
        if (bodyData == null || bodyData.length < 1) {
            throw new EncryptException(HttpResponseEnum.UNZZIP_DATA_NULL,"ungzip data result is null.");
        }
        bodyString = new String(bodyData, Charset.forName("UTF-8")).trim();
        return bodyString;
    }

    public String sign(String resultData) {
        if (StringUtils.isEmpty(resultData)) return null;
        return MD5.hash(resultData, Charset.forName("UTF-8"));
    }

    public String buildBody(JSON json,Integer zip) throws Exception {
        //LOGGER.info("Request aes key:[" + aesKey + "]");
        String aesKey = RandomUtils.randomText(16, 16).toLowerCase();
        byte[] aesKeyBytes = aesKey.getBytes(Charset.forName("UTF-8"));
        AES aes = new AES(aesKeyBytes);

        String jsonStr = JSON.toJSONString(json);
        byte[] body=jsonStr.getBytes("UTF-8");

        if (zip != null && zip == 1) {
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

    public String buildResponse(JSON json,Integer zip) throws Exception {
        String aesKey = RandomUtils.randomText(16, 16).toLowerCase();
        byte[] aesKeyBytes = aesKey.getBytes(Charset.forName("UTF-8"));
        AES aes = new AES(aesKeyBytes);

        String jsonStr = JSON.toJSONString(json);
        byte[] body=jsonStr.getBytes("UTF-8");

        if (zip != null && zip == 1) {
            body = ZipUtils.zip(body);
        }
        body = aes.encode(body);
        int bodyLen = body.length;

        byte[] encodeAesKeyBytes = encodeByPrivateKey(aesKeyBytes);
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
        return result;
    }

    public String buildResponse(String jsonStr,Integer zip) throws Exception {
        String aesKey = RandomUtils.randomText(16, 16).toLowerCase();
        byte[] aesKeyBytes = aesKey.getBytes(Charset.forName("UTF-8"));
        AES aes = new AES(aesKeyBytes);

//        String jsonStr = JSON.toJSONString(json);
        byte[] body=jsonStr.getBytes("UTF-8");

        if (zip != null && zip == 1) {
            body = ZipUtils.zip(body);
        }
        body = aes.encode(body);
        int bodyLen = body.length;

        byte[] encodeAesKeyBytes = encodeByPrivateKey(aesKeyBytes);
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
        return result;
    }

    private byte[] encodeByPrivateKey(byte[] aesKeyBytes) {
        try {
            return EncryptToDecrypt.rsaEncodeByPrivateKey(aesKeyBytes);
        } catch (Throwable throwable) {
            log.info("Throwable",throwable);
        }
        return null;
    }

    protected byte[] encode(byte[] data) {
        try {
            return EncryptToDecrypt.rsaEncodeByPublicKey(data);
        } catch (Throwable throwable) {
            log.info("Throwable",throwable);
        }
        return null;
    }

    public String decodeByPublicKey(byte[] bytes, Integer zip) throws Throwable {
        String decodeStr = null;
        byte[] aesBytes = null;
        String aesKey = null;
        if (bytes == null || bytes.length < 1) throw new Exception("Decode bodyString data is null");

        bytes = Base64.decode(bytes, 0, bytes.length, 0);

        if (bytes == null) {
            throw new Exception("Base64 decode is null.");
        }

        byte[] secretKeyLenBytes = new byte[4];
        System.arraycopy(bytes, 0, secretKeyLenBytes, 0, 4);
        int secretKeyLen = Bytes.toInt(secretKeyLenBytes);
        if (secretKeyLen < 0) {
            throw new Exception("AES secret key length less than 0.");
        }

        if (secretKeyLen >= bytes.length) {
            throw new Exception("AES secret key length greater than bytes length.");
        }

        aesBytes = new byte[secretKeyLen];
        System.arraycopy(bytes, 4, aesBytes, 0, secretKeyLen);
        aesBytes = EncryptToDecrypt.rsaDecodeByPublicKey(aesBytes);
        if (aesBytes != null && aesBytes.length > 0){
            aesKey = new String(aesBytes, Charset.forName("UTF-8"));
        }

        byte[] dataLenBytes = new byte[4];
        System.arraycopy(bytes, 4 + secretKeyLen, dataLenBytes, 0, 4);
        int dataLen = Bytes.toInt(dataLenBytes);
        if (dataLen < 0) {
            throw new Exception("Data length less than 0.");
        }

        if (dataLen >= bytes.length) {
            throw new Exception("Data length greater than bytes length.");
        }

        byte[] data = new byte[dataLen];
        System.arraycopy(bytes, 8 + secretKeyLen, data, 0, dataLen);
        AES aes = new AES(aesBytes);
        bytes = aes.decode(data);
        if (bytes == null || bytes.length < 1) {
            throw new Exception("Decode data result is null.");
        }
        if (zip != null && zip == 1) {
            bytes = ZipUtils.unzip(bytes);
        }
        if (bytes == null || bytes.length < 1) {
            throw new Exception("ungzip data result is null.");
        }
        decodeStr = new String(bytes, Charset.forName("UTF-8")).trim();
        return decodeStr;
    }


}
