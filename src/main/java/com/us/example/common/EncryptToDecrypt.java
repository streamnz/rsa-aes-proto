package com.us.example.common;

import com.us.example.common.rsa.MobRSA;
import com.us.example.exception.EncryptException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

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
        return mobRSA.encode(source, rsaResource.getBigPublicKey(), rsaResource.getBigModule());
    }


    public static void main(String[] args) throws Throwable {
        String aeskey1 ="adka1232kjkf1222";
        byte[] aeskeyBytes = aeskey1.getBytes(Charset.forName("UTF-8"));
        log.info(""+aeskeyBytes.length);
        byte[] encryptAes = EncryptToDecrypt.rsaEncodeByPublicKey(aeskeyBytes);
        int length = encryptAes.length;
        log.info(""+length);
        byte[] decryptAes = EncryptToDecrypt.rsaDecodeByPrivateKey(encryptAes);
        String decryptAeskey = new String(decryptAes,"utf-8");
        log.info(aeskey1);
        log.info(decryptAeskey);
    }
}

