package com.us.example.common;


import org.apache.log4j.Logger;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.math.BigInteger;
import java.security.SecureRandom;

/**
 * RSA加密解密工具类
 * Date: 2017/8/23
 * Time: 21:49
 *
 * @author luob
 */
public class MobRSA {

    private static final Logger LOGGER = Logger.getLogger(MobRSA.class);

    private int keySize;

    public MobRSA(int keySize) {
        this.keySize = keySize;
    }

    public BigInteger[] genKeys() throws Throwable {
        SecureRandom random = new SecureRandom();
        BigInteger p = BigInteger.probablePrime(keySize / 2 - 1, random);
        BigInteger q = BigInteger.probablePrime(keySize / 2 - 1, random);
        BigInteger e = BigInteger.probablePrime(keySize / 2, random);
        return genKeys(p, q, e);
    }

    public BigInteger[] genKeys(BigInteger p, BigInteger q, BigInteger e) throws Throwable {
        if (e.compareTo(BigInteger.ONE) <= 0) {
            throw new Throwable("e must be larger than 1");
        }

        BigInteger[] keys = new BigInteger[3];

        // 计算模数p*q
        BigInteger n = p.multiply(q);

        // 计算(p-1)*(q-1) = n-p-q+1
        BigInteger f = n.subtract(p).subtract(q).add(BigInteger.ONE); // (p.subtract(BigInteger.ONE)).multiply(q.subtract(BigInteger.ONE));
        if (e.compareTo(f) >= 0) {
            throw new Throwable("e must be smaller than (p-1)*(q-1)");
        }

        if (f.gcd(e).compareTo(BigInteger.ONE) != 0) {
            throw new Throwable("e must be coprime with (p-1)*(q-1)");
        }

        // 计算出d，即e的模n逆
        BigInteger d = e.modInverse(f);

        // 公钥
        keys[0] = e;

        // 私钥
        keys[1] = d;

        // 模数
        keys[2] = n;

        return keys;
    }

    public byte[] encode(byte[] source, BigInteger key, BigInteger modulus) throws Throwable {
        int blockSize = keySize / 8;
        int inBlockSize = blockSize - 11;
        int offSet = 0;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        DataOutputStream dos = new DataOutputStream(baos);
        while (source.length > offSet) {
            int inputLen = Math.min(source.length - offSet, inBlockSize);
            byte[] cache = encodeBlock(source, offSet, inputLen, key, modulus, blockSize);
            dos.writeInt(cache.length);
            dos.write(cache);
            offSet += inputLen;
        }
        dos.close();
        return baos.toByteArray();
    }

    private byte[] encodeBlock(byte[] bytes, int offset, int len, BigInteger key, BigInteger modulus, int blockSize) throws Throwable {
        byte[] source = bytes;
        if (bytes.length != len || offset != 0) {
            source = new byte[len];
            System.arraycopy(bytes, offset, source, 0, len);
        }

        byte[] padding = paddingBlock(source, blockSize);
        BigInteger message = new BigInteger(padding);
        if (message.compareTo(modulus) > 0) {
            throw new Throwable("the message must be smaller than the modulue");
        }

        // 加密，计算 (message ^ key) % modulus
        BigInteger encrypt = message.modPow(key, modulus);
        return encrypt.toByteArray();
    }

    private byte[] paddingBlock(byte[] source, int blockSize) throws Throwable {
        if (source.length > (blockSize - 1)) {
            throw new Throwable("Message too large");
        }
        byte[] padding = new byte[blockSize];
        padding[0] = 1;
        int len = source.length;
        padding[1] = (byte) (len >> 24);
        padding[2] = (byte) (len >> 16);
        padding[3] = (byte) (len >> 8);
        padding[4] = (byte) len;
        System.arraycopy(source, 0, padding, blockSize - len, len);
        return padding;
    }

    public byte[] decode(byte[] source, BigInteger key, BigInteger modulus) throws Throwable {
        ByteArrayInputStream bais = new ByteArrayInputStream(source);
        DataInputStream dis = new DataInputStream(bais);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        while (dis.available() > 0) {
            int blockSize = dis.readInt();
            byte[] en = new byte[blockSize];
            dis.readFully(en);
            byte[] cache = decodeBlock(en, key, modulus);
            baos.write(cache);
        }
        dis.close();
        baos.close();
        return baos.toByteArray();
    }

    private byte[] decodeBlock(byte[] source, BigInteger key, BigInteger modulus) throws Throwable {
        BigInteger cipherMessage = new BigInteger(source);
        // 解密， 计算(cipher ^ key) % modulus
        BigInteger sourceMessage = cipherMessage.modPow(key, modulus);
        byte[] decodeBytes = sourceMessage.toByteArray();
        return recoveryPaddingBlock(decodeBytes);
    }

    private byte[] recoveryPaddingBlock(byte[] padding) throws Throwable {
        if (padding[0] != 1) {
            throw new Throwable("Not RSA Block");
        }
        int len = ((padding[1] & 0xff) << 24) + ((padding[2] & 0xff) << 16) + ((padding[3] & 0xff) << 8) + (padding[4] & 0xff);
        byte[] data = new byte[len];
        System.arraycopy(padding, padding.length - len, data, 0, len);
        return data;
    }

    public static void main(String[] args) {
        MobRSA mobRSA = new MobRSA(1024);
        try {
            BigInteger[] bigIntegers = mobRSA.genKeys();
            BigInteger _public = bigIntegers[0];
            BigInteger _private = bigIntegers[1];
            BigInteger _modules = bigIntegers[2];
            //
            //            byte[] bytes = "test".getBytes();
            ////            byte[] encode = smrsa.encode(bytes, _private, _modules);
            ////            byte[] decode = smrsa.decode(encode, _public, _modules);
            ////            log.info(new String(decode));
            //
            String publicKey = _public.toString(16);
            String privateKey = _private.toString(16);
            String modules = _modules.toString(16);
            //
            //            byte[] encode = smrsa.encode(bytes, new BigInteger(privateKey, 16), new BigInteger(modules, 16));
            //            byte[] decode = smrsa.decode(encode, new BigInteger(publicKey, 16), new BigInteger(modules, 16));
            LOGGER.info("publicKey: " + publicKey);
            LOGGER.info("privateKey: " + privateKey);
            LOGGER.info("modules: " + modules);
            //
            //            log.info(new String(decode));

            //            log.info(new BigInteger("c0639567f182bd26b1ef4bc13bba7a4d12cbb891302e2bf5da59da50e9b418621f45c6f528972f6b7410ea38f8eb3369f39c7fc35246b8dddd595b5698155b53", 16));

        } catch (Throwable throwable) {
            throwable.printStackTrace();
        }
    }
}
