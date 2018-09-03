package com.us.example.common.RSAUtils;

import com.us.example.common.code.Hex;
import lombok.extern.slf4j.Slf4j;

import javax.crypto.Cipher;
import java.io.ByteArrayOutputStream;
import java.math.BigInteger;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.RSAPrivateKeySpec;
import java.security.spec.RSAPublicKeySpec;
import java.security.spec.X509EncodedKeySpec;


@Slf4j
public class RSAUtils {
    private static final int MAX_ENCRYPT_BLOCK = 117; // RSA最大加密明文大小
    private static final int MAX_DECRYPT_BLOCK = 128; // RSA最大解密密文大小

//    static{
//        RSAUtils.getPrivateKey("1001","286498a4d8b4efbd7580a7d63e210e6fa088398f1f2f87e150193c026a7d0ce35180be3ad629af63fc68c06960724c6e337a57d0231a01d925d318e5f299bde574b2c4b7f31fb4f14090a82d37aa3ce4fb8448a1d3f42cd3faec58b61692161b473fbeceac8938aabc14464c5ebf047bbb68bbff43240eebb126ea9d80088481");
//        RSAUtils.getPublicKey("1001","980d6ceba3cd305a6b6e3681c7596161975cdf7e7f154eae09dc1f9457dd49f7aee47fcd7b6f46570bbeaaa8a3eae5cdf2118458449ca49d9fc78461ec2c972742c8b803e7608efbce5f4f6864920a9d456847b8c8197eb642d18781ba63782771854eb55e75d85fc3a0e3e9fdae2ff98d4014423553ab26e0a6d08172731793");
//    }

    /**
     * 生成公钥和私钥
     *
     * @throws NoSuchAlgorithmException
     */
    public static KeyPair genRSAKeyPair() throws NoSuchAlgorithmException {
        KeyPairGenerator keyPairGen = KeyPairGenerator.getInstance("RSA");
        keyPairGen.initialize(1024);
        return keyPairGen.generateKeyPair();
    }

    /**
     * 使用模和指数生成RSA公钥
     * 注意：【此代码用了默认补位方式，为RSA/None/PKCS1Padding，不同JDK默认的补位方式可能不同，如Android默认是RSA
     * /None/NoPadding】
     *
     * @param modulus  模
     * @param exponent 指数
     * @return
     */
    public static RSAPublicKey getPublicKey(String modulus, String exponent) {
        try {
            BigInteger b1 = new BigInteger(modulus, 16);
            BigInteger b2 = new BigInteger(exponent, 16);
            KeyFactory keyFactory = KeyFactory.getInstance("RSA", new org.bouncycastle.jce.provider.BouncyCastleProvider());
            RSAPublicKeySpec keySpec = new RSAPublicKeySpec(b1, b2);
            return (RSAPublicKey) keyFactory.generatePublic(keySpec);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * 使用模和指数生成RSA私钥
     * 注意：【此代码用了默认补位方式，为RSA/None/PKCS1Padding，不同JDK默认的补位方式可能不同，如Android默认是RSA
     * /None/NoPadding】
     *
     * @param modulus  模
     * @param exponent 指数
     * @return
     */
    public static RSAPrivateKey getPrivateKey(String modulus, String exponent) {
        try {
            BigInteger b1 = new BigInteger(modulus, 16);
            BigInteger b2 = new BigInteger(exponent, 16);
            KeyFactory keyFactory = KeyFactory.getInstance("RSA", new org.bouncycastle.jce.provider.BouncyCastleProvider());
//            KeyFactory keyFactory = KeyFactory.getInstance("PKCS1Padding");
            RSAPrivateKeySpec keySpec = new RSAPrivateKeySpec(b1, b2);
            return (RSAPrivateKey) keyFactory.generatePrivate(keySpec);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * 公钥加密
     */
    public static byte[] encryptByPublicKey(byte[] data, RSAPublicKey publicKey) throws Exception {
        Cipher cipher = Cipher.getInstance("RSA", new org.bouncycastle.jce.provider.BouncyCastleProvider());
        cipher.init(Cipher.ENCRYPT_MODE, publicKey);
        int inputLen = data.length;

        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            int offSet = 0;
            byte[] cache;
            int i = 0;
            // 对数据分段加密
            while (inputLen - offSet > 0) {
                if (inputLen - offSet > MAX_ENCRYPT_BLOCK) {
                    cache = cipher.doFinal(data, offSet, MAX_ENCRYPT_BLOCK);
                } else {
                    cache = cipher.doFinal(data, offSet, inputLen - offSet);
                }
                out.write(cache, 0, cache.length);
                i++;
                offSet = i * MAX_ENCRYPT_BLOCK;
            }
            return out.toByteArray();
        }
    }

    /**
     * 私钥解密
     */
    public static byte[] decryptByPrivateKey(byte[] encryptedData, RSAPrivateKey privateKey) throws Exception {
        Cipher cipher = Cipher.getInstance("RSA", new org.bouncycastle.jce.provider.BouncyCastleProvider());
//        Cipher cipher = Cipher.getInstance("RSA/None/PKCS1Padding");
        cipher.init(Cipher.DECRYPT_MODE, privateKey);
        int inputLen = encryptedData.length;

        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {

//            int offSet = 0;
//            byte[] cache;
//            int i = 0;
//
//            // 对数据分段解密
//            while (inputLen - offSet > 0) {
//                if (inputLen - offSet > MAX_DECRYPT_BLOCK) {
//                    cache = cipher.doFinal(encryptedData, offSet, MAX_DECRYPT_BLOCK);
//                } else {
//                    cache = cipher.doFinal(encryptedData, offSet, inputLen - offSet);
//                }
//                out.write(cache, 0, cache.length);
//                i++;
//                offSet = i * MAX_DECRYPT_BLOCK;
//            }
            byte[] cache = cipher.doFinal(encryptedData,0,encryptedData.length);
            out.write(cache);
            return out.toByteArray();
        }
    }

    /**
     * ASCII码转BCD码
     */
    public static byte[] ASCII_To_BCD(byte[] ascii, int asc_len) {
        byte[] bcd = new byte[asc_len / 2];
        int j = 0;
        for (int i = 0; i < (asc_len + 1) / 2; i++) {
            bcd[i] = asc_to_bcd(ascii[j++]);
            bcd[i] = (byte) (((j >= asc_len) ? 0x00 : asc_to_bcd(ascii[j++])) + (bcd[i] << 4));
        }
        return bcd;
    }

    public static byte asc_to_bcd(byte asc) {
        byte bcd;

        if ((asc >= '0') && (asc <= '9'))
            bcd = (byte) (asc - '0');
        else if ((asc >= 'A') && (asc <= 'F'))
            bcd = (byte) (asc - 'A' + 10);
        else if ((asc >= 'a') && (asc <= 'f'))
            bcd = (byte) (asc - 'a' + 10);
        else
            bcd = (byte) (asc - 48);
        return bcd;
    }

    /**
     * BCD转字符串
     */
    public static String bcd2Str(byte[] bytes) {
        char temp[] = new char[bytes.length * 2], val;

        for (int i = 0; i < bytes.length; i++) {
            val = (char) (((bytes[i] & 0xf0) >> 4) & 0x0f);
            temp[i * 2] = (char) (val > 9 ? val + 'A' - 10 : val + '0');

            val = (char) (bytes[i] & 0x0f);
            temp[i * 2 + 1] = (char) (val > 9 ? val + 'A' - 10 : val + '0');
        }
        return new String(temp);
    }

    /**
     * 拆分字符串
     */
    public static String[] splitString(String string, int len) {
        int x = string.length() / len;
        int y = string.length() % len;
        int z = 0;
        if (y != 0) {
            z = 1;
        }
        String[] strings = new String[x + z];
        String str = "";
        for (int i = 0; i < x + z; i++) {
            if (i == x + z - 1 && y != 0) {
                str = string.substring(i * len, i * len + y);
            } else {
                str = string.substring(i * len, i * len + len);
            }
            strings[i] = str;
        }
        return strings;
    }

    /**
     * 拆分数组
     */
    public static byte[][] splitArray(byte[] data, int len) {
        int x = data.length / len;
        int y = data.length % len;
        int z = 0;
        if (y != 0) {
            z = 1;
        }
        byte[][] arrays = new byte[x + z][];
        byte[] arr;
        for (int i = 0; i < x + z; i++) {
            arr = new byte[len];
            if (i == x + z - 1 && y != 0) {
                System.arraycopy(data, i * len, arr, 0, y);
            } else {
                System.arraycopy(data, i * len, arr, 0, len);
            }
            arrays[i] = arr;
        }
        return arrays;
    }

    public static void main(String[] args) throws Exception {
        KeyPair keyPair = genRSAKeyPair();

        //生成公钥和私钥
        RSAPublicKey publicKey = (RSAPublicKey) keyPair.getPublic();
        RSAPrivateKey privateKey = (RSAPrivateKey) keyPair.getPrivate();

        //模hex
        String modulus = publicKey.getModulus().toString(16);

        //公钥指数hex
        String public_exponent = publicKey.getPublicExponent().toString(16);

        //私钥指数hex
        String private_exponent = privateKey.getPrivateExponent().toString(16);


//        String public_exponent = "b8e799f67a1eef8cc6f0969195b29293fa2c6a62c5f8b8e40b43fc11899b4949bb9807c977fd9826da4694aa36d46fac191d47587d21207d0495511e065d4df75a34b3852aa4f6c527d34abb45ecec3ed01386cb29a763bdacbc28ee00f605e5dda70ce50ab168529a04d6909411375770554227922a45eb6900298840163d9";
//        String modulus = "2de0c7cd6bbd0fbd03ca237ca2dd104d0e97de1a5bd57dde6c855efab8001fa8e9ee5ea90a8132738095e2c0d7b13d7f5d928d1e005396234b332d1868da8458142f29472f3ff5b832f583ce2f1d7533b5f222e29d59bff3c9c8345e27b8dcc13fb2b71b4509dc3e31cfbde25c9c0c3af3729ed98235f1ef4d9366d6fb64f4b7";
//        String private_exponent = "af237246ab83fe9c2fc304427c7e40e190cf463926a85a239ffcd044e90e0e8ede05b2ee0777d5e640ee904e0a8745df459c4692e29671cec525e829c7b64069";

        System.err.println("public_modulus: " + modulus);
        System.err.println("public_exponent: " + public_exponent);
        System.err.println("private_exponent: " + private_exponent);

        //明文
        String plaintStr = "test就撒3242旦立刻反击啊是！@#￥#%……￥#%43";
        System.err.println("plaintStr: " + plaintStr);

        //使用模和指数生成公钥和私钥
        RSAPublicKey pubKey = getPublicKey(modulus, public_exponent);
        RSAPrivateKey priKey = getPrivateKey(modulus, private_exponent);

        System.out.println(pubKey);
        System.out.println(priKey);


        //公钥加密后的密文
        byte[] encryptStr = encryptByPublicKey(plaintStr.getBytes("utf-8"), pubKey);
        System.err.println("encryptStr: " + Hex.encode(encryptStr));

        //私钥解密后的明文
        byte[] decryptStr = decryptByPrivateKey(encryptStr, priKey);
        System.err.println("decryptStr: " + new String(decryptStr, "utf-8"));
    }


}
