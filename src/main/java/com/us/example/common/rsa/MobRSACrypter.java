package com.us.example.common.rsa;

import com.us.example.common.code.Hex;
import com.us.example.interceptor.EncryptIntecepter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigInteger;

/**
 * 客户端服务端标准加解密工具
 *
 */
public class MobRSACrypter {
    private static final Logger log = LoggerFactory.getLogger(EncryptIntecepter.class);

//    private BigInteger defRsaModules = new BigInteger("1dfd1d615cb891ce9a76f42d036af7fce5f8b8efaa11b2f42590ecc4ea4cff28f5f6b0726aeb76254ab5b02a58c1d5b486c39d9da1a58fa6ba2f22196493b3a4cbc283dcf749bf63679ee24d185de70c8dfe05605886c9b53e9f569082eabdf98c4fb0dcf07eb9bb3e647903489ff0b5d933bd004af5be4a1022fdda41f347f1", 16);
//    private BigInteger defRsaPrivate= new BigInteger("0fd8d13dc0fbf50afc2541bd95374355a60493e2b2683893db05212bea23745dd32ebc995cf3b88535a0efa0b1e961b0f896d534c263ea5127df090069a179793dd3c0fcdffee4b3d56ad86f12237bf9f94f1af938e46872fbc2ecfd3c656b1a395ed43c49d68ba097eb77b6ca916eef39fba6dfea8a0f87a932b46224a86d93", 16);
//    private BigInteger defRsaPublic= new BigInteger("009cbd92ccef123be840deec0c6ed0547194c1e471d11b6f375e56038458fb18833e5bab2e1206b261495d7e2d1d9e5aa859e6d4b671a8ca5d78efede48e291a3f", 16);

    private static BigInteger defRsaPrivate = new BigInteger("286498a4d8b4efbd7580a7d63e210e6fa088398f1f2f87e150193c026a7d0ce35180be3ad629af63fc68c06960724c6e337a57d0231a01d925d318e5f299bde574b2c4b7f31fb4f14090a82d37aa3ce4fb8448a1d3f42cd3faec58b61692161b473fbeceac8938aabc14464c5ebf047bbb68bbff43240eebb126ea9d80088481", 16);
    private static BigInteger defRsaPublic = new BigInteger("10001", 16);
    private static BigInteger defRsaModules = new BigInteger("980d6ceba3cd305a6b6e3681c7596161975cdf7e7f154eae09dc1f9457dd49f7aee47fcd7b6f46570bbeaaa8a3eae5cdf2118458449ca49d9fc78461ec2c972742c8b803e7608efbce5f4f6864920a9d456847b8c8197eb642d18781ba63782771854eb55e75d85fc3a0e3e9fdae2ff98d4014423553ab26e0a6d08172731793", 16);

    private static int defRsaKeysize = 1024;

    /**
     * 创建默认对象
     */
    public MobRSACrypter() {
    }

    /**
     * 指定RSA的模数、秘钥、公钥、rsa位数长度等
     * @param rsaModules
     * @param rsaPrivate
     * @param rsaPublic
     * @param rsaKeysize
     */
    public MobRSACrypter(BigInteger rsaModules, BigInteger rsaPrivate, BigInteger rsaPublic, int rsaKeysize) {
        this.defRsaModules = rsaModules;
        this.defRsaPrivate = rsaPrivate;
        this.defRsaPublic = rsaPublic;
        this.defRsaKeysize = rsaKeysize;
    }

    /**
     * 通过私钥解密数据
     * @param source
     * @return
     * @throws Exception
     */
    public  static byte[] decodeByPrivateKey(byte[] source) throws Exception {
        MobRSA rsa = new MobRSA (defRsaKeysize);
        return rsa.decode(source, defRsaPrivate, defRsaModules);
    }

    /**
     * 通过公钥解密数据
     * @param source
     * @return
     * @throws Exception
     */
    public static byte[] decodeByPublicKey(byte[] source) throws Exception {
        MobRSA  rsa = new MobRSA (defRsaKeysize);
        return rsa.decode(source, defRsaPublic, defRsaModules);
    }

    /**
     * 通过私钥加密数据
     * @param source
     * @return
     * @throws Exception
     */
    public static byte[] encodeByPrivateKey(byte[] source) throws Exception {
        MobRSA  rsa = new MobRSA (defRsaKeysize);
        return rsa.encode(source, defRsaPrivate, defRsaModules);
    }

    /**
     * 通过公钥加密数据
     * @param source
     * @return
     * @throws Exception
     */
    public static byte[] encodeByPublicKey(byte[] source) throws Exception {
        MobRSA  rsa = new MobRSA (defRsaKeysize);
        return rsa.encode(source, defRsaPublic, defRsaModules);
    }

    public BigInteger getDefRsaModules() {
        return defRsaModules;
    }

    public BigInteger getDefRsaPrivate() {
        return defRsaPrivate;
    }

    public BigInteger getDefRsaPublic() {
        return defRsaPublic;
    }

    public int getDefRsaKeysize() {
        return defRsaKeysize;
    }

    public static void main(String[] args) throws Exception {
        MobRSACrypter rsa = new MobRSACrypter();
        String text = "测试加密内容字符串！@@#￥%…………&&***（（）——+";
        byte[] source = text.getBytes("UTF-8");
        byte[] cryptBytes = rsa.encodeByPublicKey(source);
        log.info(Hex.encode(cryptBytes));
        text = new String(rsa.decodeByPrivateKey(cryptBytes), "UTF-8");
        log.info(text);
        cryptBytes = rsa.encodeByPrivateKey(source);
        log.info(Hex.encode(cryptBytes));
        text = new String(rsa.decodeByPublicKey(cryptBytes), "UTF-8");
        log.info(text);
    }
}
