package com.us.example.common;

import org.springframework.util.StringUtils;

import java.math.BigInteger;

/**
 * RSA秘钥资源
 */
public class RSAResource {

    private BigInteger bigPrivateKey;
    private BigInteger bigPublicKey;
    private BigInteger bigModule;
    private int size;

    public RSAResource() {
        this.bigPrivateKey = new BigInteger("286498a4d8b4efbd7580a7d63e210e6fa088398f1f2f87e150193c026a7d0ce35180be3ad629af63fc68c06960724c6e337a57d0231a01d925d318e5f299bde574b2c4b7f31fb4f14090a82d37aa3ce4fb8448a1d3f42cd3faec58b61692161b473fbeceac8938aabc14464c5ebf047bbb68bbff43240eebb126ea9d80088481", 16);
        this.bigPublicKey = new BigInteger("10001", 16);
        this.bigModule = new BigInteger("980d6ceba3cd305a6b6e3681c7596161975cdf7e7f154eae09dc1f9457dd49f7aee47fcd7b6f46570bbeaaa8a3eae5cdf2118458449ca49d9fc78461ec2c972742c8b803e7608efbce5f4f6864920a9d456847b8c8197eb642d18781ba63782771854eb55e75d85fc3a0e3e9fdae2ff98d4014423553ab26e0a6d08172731793", 16);
        System.out.println();
        this.size = 1024;
    }

    public RSAResource(String privateKey, String publicKey, String module, int size) throws Exception {
        if (StringUtils.isEmpty(privateKey) || StringUtils.isEmpty(publicKey) || StringUtils.isEmpty(module))
            throw new Exception("Construct param is error");

        this.bigPrivateKey = new BigInteger(privateKey, 16);
        this.bigPublicKey = new BigInteger(publicKey, 16);
        this.bigModule = new BigInteger(module, 16);
        this.size = size;
    }


    public int getSize() {
        return size;
    }

    public BigInteger getBigPrivateKey() {
        return bigPrivateKey;
    }

    public BigInteger getBigPublicKey() {
        return bigPublicKey;
    }

    public BigInteger getBigModule() {
        return bigModule;
    }
}

