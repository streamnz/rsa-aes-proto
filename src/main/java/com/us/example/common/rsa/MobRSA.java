package com.us.example.common.rsa;

import com.us.example.constent.HttpResponseEnum;
import com.us.example.exception.EncryptException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.math.BigInteger;
import java.security.SecureRandom;

public class MobRSA {
    private static final Logger log = LoggerFactory.getLogger(MobRSA.class);
    
    private int keySize;

    public MobRSA(int keySize) {
        this.keySize = keySize;
    }

    public BigInteger[] genKeys() throws Exception {
        SecureRandom random = new SecureRandom();
        BigInteger p = BigInteger.probablePrime(keySize / 2 - 1, random);
        BigInteger q = BigInteger.probablePrime(keySize / 2 - 1, random);
        BigInteger e = BigInteger.probablePrime(keySize / 2, random);
//        BigInteger e = BigInteger.valueOf(1001);
        return genKeys(p, q, e);
    }

    public BigInteger[] genKeys(BigInteger p, BigInteger q, BigInteger e) throws Exception {
        if (e.compareTo(BigInteger.ONE) <= 0) {
            throw new Exception("e must be larger than 1");
        }

        BigInteger[] keys = new BigInteger[3];

        // 计算模数p*q
        BigInteger n = p.multiply(q);

        // 计算(p-1)*(q-1) = n-p-q+1
        BigInteger f = n.subtract(p).subtract(q).add(BigInteger.ONE); // (p.subtract(BigInteger.ONE)).multiply(q.subtract(BigInteger.ONE));
        if (e.compareTo(f) >= 0) {
            throw new Exception("e must be smaller than (p-1)*(q-1)");
        }

        if (f.gcd(e).compareTo(BigInteger.ONE) != 0) {
            throw new Exception("e must be coprime with (p-1)*(q-1)");
        }

        // 计算出d，即e的模n逆
        BigInteger d = e.modInverse(f);

        // 公钥
        keys[0] = e;
        System.out.println("e: "+ e);

        // 私钥
        keys[1] = d;

        // 模数
        keys[2] = n;
        System.out.println("n: "+ n);

        return keys;
    }

    public byte[] encode(byte[] source, BigInteger key, BigInteger modulus) throws EncryptException  {
        int blockSize = keySize / 8;
        int inBlockSize = blockSize - 11;
        int offSet = 0;

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        DataOutputStream dos = new DataOutputStream(baos);
        try{
            while (source.length > offSet) {
                int inputLen = Math.min(source.length - offSet, inBlockSize);
                byte[] cache = encodeBlock(source, offSet, inputLen, key, modulus, blockSize);
                dos.writeInt(cache.length);
                dos.write(cache);
                offSet += inputLen;
            }
            dos.close();
        }catch (EncryptException e){
            log.error(e.getMsg());
        } catch (IOException e){
            log.error(e.getMessage());
        }
        return baos.toByteArray();
    }

    public byte[] encodeByPrivate(byte[] source, BigInteger key, BigInteger modulus) throws EncryptException  {

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        DataOutputStream dos = new DataOutputStream(baos);
        try{
            BigInteger message = new BigInteger(source);
            if(message.compareTo(modulus) > 0){
                throw new EncryptException(HttpResponseEnum.MOBRSA_ENCODEBLOCK,"the message must be smaller than the modulue");
            }

            // 加密，计算 (message ^ key) % modulus
            BigInteger encrypt = message.modPow(key, modulus);
            byte[] encodeBytes = encrypt.toByteArray();
            dos.write(encodeBytes);
            dos.close();
        }catch (EncryptException e){
            log.error(e.getMsg());
        } catch (IOException e){
            log.error(e.getMessage());
        }
        return baos.toByteArray();
    }


    public byte[] encodeByPubKeyNoPadding(byte[] source, BigInteger key, BigInteger modulus){
        BigInteger message = new BigInteger(source);
        if(message.compareTo(modulus) > 0){
            throw new EncryptException(HttpResponseEnum.MOBRSA_ENCODEBLOCK,"the message must be smaller than the modulue");
        }

        // 加密，计算 (message ^ key) % modulus
        BigInteger encrypt = message.modPow(key, modulus);
        return encrypt.toByteArray();
    }


    private byte[] encodeBlock(byte[] bytes, int offset, int len, BigInteger key, BigInteger modulus,
                               int blockSize) throws EncryptException {
        byte[] source = bytes;
        if(bytes.length != len || offset != 0) {
            source = new byte[len];
            System.arraycopy(bytes, offset, source, 0, len);
        }

        byte[] padding = paddingBlock(source, blockSize);
        BigInteger message = new BigInteger(padding);
        if(message.compareTo(modulus) > 0){
            throw new EncryptException(HttpResponseEnum.MOBRSA_ENCODEBLOCK,"the message must be smaller than the modulue");
        }

        // 加密，计算 (message ^ key) % modulus
        BigInteger encrypt = message.modPow(key, modulus);
        return encrypt.toByteArray();
    }



    private byte[] paddingBlock(byte[] source, int blockSize) throws EncryptException {
        if(source.length > (blockSize - 1)) {
            throw new EncryptException(HttpResponseEnum.MOBRSA_PADDINGBLOCK,"Message too large");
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

    public byte[] decode(byte[] source, BigInteger key, BigInteger modulus) throws EncryptException {
        ByteArrayInputStream bais = new ByteArrayInputStream(source);
        DataInputStream dis = new DataInputStream(bais);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try{
//            while (dis.available() > 0) {
//                int blockSize = dis.readInt();
//                byte[] en = new byte[blockSize];
//                dis.readFully(en);
                byte[] cache = decodeBlock(source, key, modulus);
                baos.write(cache);
//            }
            dis.close();
            baos.close();
        }catch (Exception e){
            throw new EncryptException(HttpResponseEnum.MOBRSA_DECODE,""+e);
        }
        return baos.toByteArray();
    }

    private byte[] decodeBlock(byte[] source, BigInteger key, BigInteger modulus) throws Exception {
        BigInteger cipherMessage = new BigInteger(source);
        // 解密， 计算(cipher ^ key) % modulus
        BigInteger sourceMessage = cipherMessage.modPow(key, modulus);
        byte[] decodeBytes =  sourceMessage.toByteArray();
//        return recoveryPaddingBlock(decodeBytes);
        return decodeBytes;
    }

    private byte[] recoveryPaddingBlock(byte[] padding) throws Exception {
        if(padding[0] != 1){
            throw new Exception("Not RSA Block");
        }
        int len = ((padding[1] & 0xff) << 24) + ((padding[2] & 0xff) << 16) + ((padding[3] & 0xff) << 8) + (padding[4] & 0xff);
        byte[] data = new byte[len];
        System.arraycopy(padding, padding.length - len, data, 0, len);
        return data;
    }

    public byte[] encodeWithNoPadding(byte[] source,BigInteger key,BigInteger modulus){
        BigInteger message = new BigInteger(source);
        if(message.compareTo(modulus) > 0){
            throw new EncryptException(HttpResponseEnum.MOBRSA_ENCODEBLOCK,"the message must be smaller than the modulue");
        }

        // 加密，计算 (message ^ key) % modulus
        BigInteger encrypt = message.modPow(key, modulus);
        return encrypt.toByteArray();
    }



    public static void main(String[] args) {
        MobRSA smrsa = new MobRSA(1024);
        try {
            BigInteger[] bigIntegers =  smrsa.genKeys();
            BigInteger _public = bigIntegers[0];
            BigInteger _private = bigIntegers[1];
            BigInteger _modules = bigIntegers[2];

            log.info("public=="+_public.toString(10));
            log.info("private=="+_private.toString(10));
            log.info("modules=="+_modules.toString(10));
            byte[] bytes = new String("19779ABVCDECSa4a").getBytes();
            byte[] encode1 = smrsa.encodeByPrivate(bytes,_private,_modules);
            byte[] decode = smrsa.decode(encode1, _public, _modules);
            log.info(new String(decode));
        } catch (Throwable throwable) {
            throwable.printStackTrace();
            log.error("Throwable",throwable);
        }
    }


}

