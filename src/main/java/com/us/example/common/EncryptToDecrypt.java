package com.us.example.common;

import com.us.example.common.rsa.MobRSA;
import com.us.example.common.utils.RandomUtils;
import com.us.example.exception.EncryptException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.StringUtils;

import java.nio.charset.Charset;

/**
 * 加密解密
 *
 */
public class EncryptToDecrypt {
    private static final Logger log = LoggerFactory.getLogger(EncryptToDecrypt.class);

    private static RSAResource rsaResource;
    private static MobRSA mobRSA;
    static {
        rsaResource = new RSAResource();
        mobRSA = new MobRSA(rsaResource.getSize());
    }

    /**
     * RSA私钥解密
     *
     * @param source
     * @return 解密后的 byte[]
     * @throws Throwable
     */
    public static byte[] rsaDecodeByPrivateKey(byte[] source) throws EncryptException {
        log.info("e: "+rsaResource.getBigPublicKey());
        log.info("n: "+rsaResource.getBigModule());
        return mobRSA.decode(source, rsaResource.getBigPrivateKey(), rsaResource.getBigModule());
    }

    /**
     * RSA私钥加密
     *
     * @param source
     * @return 加密后的 byte[]
     * @throws Throwable
     */
    public static byte[] rsaEncodeByPrivateKey(byte[] source) throws Throwable {
        return mobRSA.encode(source, rsaResource.getBigPrivateKey(), rsaResource.getBigModule());
    }

    public static byte[] rsaEncodeByPrivateKeyNoPadding(byte[] source) {
        return mobRSA.encodeByPrivate(source,rsaResource.getBigPrivateKey(),rsaResource.getBigModule());
    }

    /**
     * RSA公钥解密
     *
     * @param source
     * @return 解密后的 byte[]
     * @throws Throwable
     */
    public static byte[] rsaDecodeByPublicKey(byte[] source) throws EncryptException {
        return mobRSA.decode(source, rsaResource.getBigPublicKey(), rsaResource.getBigModule());
    }

    /**
     * RSA公钥加密
     *
     * @param source
     * @return 解密后的 byte[]
     * @throws Throwable
     */
    public static byte[] rsaEncodeByPublicKey(byte[] source) throws EncryptException {
        return mobRSA.encodeWithNoPadding(source, rsaResource.getBigPublicKey(), rsaResource.getBigModule());
    }




    /**
     * bytes to hexString
     * @param
     * @throws Throwable
     */
    public static  String bytesToHexString( byte[] b) {
        String a = "";
        for (int i = 0; i < b.length; i++) {
            String hex = Integer.toHexString(b[i] & 0xFF);
            if (hex.length() == 1) {
                hex = '0' + hex;
            }

            a = a+hex;
        }
        return a;
    }

    public static byte[] hexStringToBytes(String hexString){
        if (StringUtils.isEmpty(hexString) || "".equals(hexString)||hexString ==null){
            return null;
        }
        hexString = hexString.toUpperCase();
        int length = hexString.length()/2;
        char[] hexChars = hexString.toCharArray();
        byte[] d = new byte[length];
        for (int i = 0;i<length;i++){
            int pos = i*2;
            d[i] = (byte) (charToByte(hexChars[pos])<<4| charToByte(hexChars[pos+1]));
        }
        return d;
    }
    private static byte charToByte(char c) {
        return (byte)"0123456789ABCDEF".indexOf(c);
    }



    public static void main(String[] args) throws Throwable {
        String aeskey1  = RandomUtils.randomText(16, 16).toLowerCase();;
        byte[] aeskeyBytes = aeskey1.getBytes(Charset.forName("UTF-8"));
        log.info(""+aeskeyBytes.length);
        byte[] encryptAes = EncryptToDecrypt.rsaEncodeByPublicKey(aeskeyBytes);
        byte[] encryptAesByPrivate = EncryptToDecrypt.rsaEncodeByPrivateKeyNoPadding(aeskeyBytes);
        int length = encryptAes.length;
        log.info(""+length);
        byte[] decryptAes = EncryptToDecrypt.rsaDecodeByPrivateKey(encryptAes);
        byte[] decrypteAesByPublic = EncryptToDecrypt.rsaDecodeByPublicKey(encryptAesByPrivate);
        String decryptAeskey = new String(decryptAes,"utf-8");
        String decrypPrivateToPublic = new String(decrypteAesByPublic,"utf-8");
        log.info("aesKey: "+aeskey1);

        log.info("encryptByPublicDecryptByPrivate: "+decryptAeskey);

        log.info("encryptByPrivateDecrypteByPub:"+decrypPrivateToPublic);


    }
}

