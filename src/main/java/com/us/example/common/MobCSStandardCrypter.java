package com.us.example.common;

import com.us.example.common.code.AES;
import com.us.example.common.code.Base64;
import com.us.example.common.code.Hex;
import com.us.example.common.rsa.MobRSACrypter;
import com.us.example.common.utils.ZipUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.StringUtils;

import java.io.UnsupportedEncodingException;
import java.nio.ByteBuffer;
import java.nio.charset.Charset;

/**
 * Mob 客户端服务端标准加密工具
 * 1、客户端使用RSA加密AES秘钥，通过AES秘钥再加密文本
 * 2、服务端使用客户端的秘钥加密文本
 * Date: 2017/8/2
 * Time: 18:25
 *
 * @author linrb
 */
public class MobCSStandardCrypter {

    private static final Logger log = LoggerFactory.getLogger(MobCSStandardCrypter.class);
    //默认RSA秘钥加解密工具
    private static MobRSACrypter defRsaCrypter = new MobRSACrypter();

    /**
     * 设置rsa加解密类
     * @param rsaCrypter
     */
    public static void  setRSACrypter(MobRSACrypter rsaCrypter) {
        defRsaCrypter = rsaCrypter;
    }

    /**
     * 数据解密
     * 1、先读取AES秘钥密文的长度(int)，然后读取AES秘钥密文，通过RSA解密得到AES秘钥
     * 2、读取AES密文长度，然后通过上一步得到的AES秘钥解密AES密文
     * @param base64
     * @return
     * @throws Exception
     */
    public static StandardCrypterDTO decodeData(String base64, boolean isGzip) throws Exception {
        if(StringUtils.isEmpty(base64))
            return null;
        byte[] bytes = Base64.decode(base64);
        if(bytes == null) {
            return null;
        }
        try {
            StandardCrypterDTO dto = new StandardCrypterDTO(base64, isGzip);
            //解密获取AES秘钥
            byte[] secretKeyLenBytes = new byte[4];
            System.arraycopy(bytes, 0, secretKeyLenBytes, 0, 4);
            int secretKeyLen = Bytes.toInt(secretKeyLenBytes);
            if(secretKeyLen < 0 || secretKeyLen >= bytes.length) {
                return null;
            }
            byte[] secretKeyBytes = new byte[secretKeyLen];
            System.arraycopy(bytes, 4, secretKeyBytes, 0, secretKeyLen);
            secretKeyBytes = defRsaCrypter.decodeByPrivateKey(secretKeyBytes);

            //解密AES密文
            byte[] dataLenBytes = new byte[4];
            System.arraycopy(bytes, 4 + secretKeyLen, dataLenBytes, 0, 4);
            int dataLen = Bytes.toInt(dataLenBytes);
            if(dataLen < 0 || dataLen >= bytes.length) {
                return null;
            }
            byte[] data = new byte[dataLen];
            System.arraycopy(bytes, 8 + secretKeyLen, data, 0, dataLen);

            AES aes = new AES(secretKeyBytes);
            bytes = aes.decode(data);
            if(isGzip) {
                bytes = ZipUtils.ungzip(bytes);
            }

            String result= new String(bytes, Charset.forName("utf-8"));
            result = result.trim();
            log.debug("[MobCSStandardCrypter DECODE DATA]:" +result);
            //构建DTO
            dto.setAesKeyByteLength(secretKeyLen);
            dto.setAesKey(secretKeyBytes);
            dto.setResText(result);
            dto.setTextByteLength(dataLen);
            return dto;
        } catch (Exception e) {
            throw e;
        }
    }

    /**
     * 通过AES秘钥加密明文文本
     * @param aesKey
     * @param data
     * @return
     * @throws UnsupportedEncodingException
     */
    public static String encodeData(byte[] aesKey, String data) throws UnsupportedEncodingException {
        AES aes = new AES(aesKey);
        byte[] encode = aes.encode(data.getBytes("UTF-8"));
        return Base64.encodeBytes(encode);
    }

    /**
     * MobCSStandardCrypter DTO
     */
    public static class StandardCrypterDTO {
        private String srcBase64;
        private String resText;
        private byte[] aesKey;
        private int aesKeyByteLength;
        private int textByteLength;
        private boolean isGzip;

        public StandardCrypterDTO() {
        }

        public StandardCrypterDTO(String srcBase64, boolean isGzip) {
            this.srcBase64 = srcBase64;
            this.isGzip = isGzip;
        }

        public String getSrcBase64() {
            return srcBase64;
        }

        public void setSrcBase64(String srcBase64) {
            this.srcBase64 = srcBase64;
        }

        public String getResText() {
            return resText;
        }

        public void setResText(String resText) {
            this.resText = resText;
        }

        public byte[] getAesKey() {
            return aesKey;
        }

        public void setAesKey(byte[] aesKey) {
            this.aesKey = aesKey;
        }

        public int getAesKeyByteLength() {
            return aesKeyByteLength;
        }

        public void setAesKeyByteLength(int aesKeyByteLength) {
            this.aesKeyByteLength = aesKeyByteLength;
        }

        public int getTextByteLength() {
            return textByteLength;
        }

        public void setTextByteLength(int textByteLength) {
            this.textByteLength = textByteLength;
        }

        public boolean isGzip() {
            return isGzip;
        }

        public void setGzip(boolean gzip) {
            isGzip = gzip;
        }

        @Override
        public String toString() {
            return String.format("{\"srcBase64\": %s, \"resText\": %s, \"isGzip\": %s, \"aesKeyByteLength\": %s, \"textByteLength\": %s, \"aesKey\": %s}",
                    srcBase64, resText, isGzip, aesKeyByteLength, textByteLength, Hex.encode(aesKey));
        }
    }

    public static void main(String[] args) throws Exception {
        String text = "31a177a8   增加错误日志类";
        byte[] aesKey =  "19779ABVCDECSa4a".getBytes();
        AES aes = new AES(aesKey);
        byte[] data = aes.encode(text.getBytes());
        String retStr = "";
        try {
            byte[] aesKeyRSA = defRsaCrypter.encodeByPublicKey(aesKey);
            System.out.println("aesKeyRSA Len: " + aesKeyRSA.length);
            byte[] mBytes = new byte[8 + data.length + aesKeyRSA.length];
            ByteBuffer b = ByteBuffer.allocate(4);
            b.putInt(aesKeyRSA.length);
            System.arraycopy(b.array(), 0, mBytes, 0, 4);
            System.arraycopy(aesKeyRSA, 0, mBytes, 4, aesKeyRSA.length);
            b = ByteBuffer.allocate(4);
            b.putInt(data.length);
            System.arraycopy(b.array(), 0, mBytes, 4 + aesKeyRSA.length, 4);
            System.arraycopy(data, 0, mBytes, 8 + aesKeyRSA.length, data.length);
            retStr = Base64.encode(mBytes).replaceAll("\n", "");
            System.out.println("encrypt success!=====" + retStr);
        } catch (Throwable throwable) {
            throwable.printStackTrace();
        }

        //解密
        System.out.println("decrypt success!=====" + decodeData(retStr, false));
    }
}

