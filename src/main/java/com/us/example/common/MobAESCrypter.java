package com.us.example.common;



import com.us.example.common.code.AES;

import java.io.UnsupportedEncodingException;

/**
 * Mob AES加解密工具
 * Date: 2017/8/3
 * Time: 11:20
 *
 * @author linrb
 */
public class MobAESCrypter {
    /**
     * 通过AES秘钥解密密文
     * @param aesKey
     * @param decrypData
     * @return
     * @throws UnsupportedEncodingException
     */
    public static byte[] decodeContent(byte[] aesKey, byte[] decrypData) throws UnsupportedEncodingException {
        AES aes = new AES(aesKey);
        byte[] decode = aes.decode(decrypData);
        return decode;
    }

    public static byte[] encodeContent(byte[] aesKey, byte[] encrypData) throws UnsupportedEncodingException {
        AES aes = new AES(aesKey);
        byte[] encode = aes.encode(encrypData);
        return encode;
    }
}
