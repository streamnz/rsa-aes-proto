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

//        this.bigPrivateKey = new BigInteger("1b81bf97d97754922ceeb946c6ed45e9269214e8087a81a218bfd675e2e0de8d9d40dee57b1ee7b47b425c2ec3861883795baa410f6c84f68da5dadacc83a003e09330a9f170dee26051e4c92c9c4ff6a8b258c47cde1e9c6c04c8f77bb2cb7c24c8036382e46a0f446bd886b236ef98ce8d4e82e11446480553317d55977787", 16);
//        this.bigPublicKey = new BigInteger("a9d0c4094000744e8474162a84efbd46d0130413bdc4e6dc8939e54d0c450cc4f134d1c8a0928ea823a921c61417ef18dcfbef3e4133346cd58a14e9c9f0caf7", 16);
//        this.bigModule = new BigInteger("1dfc299452ee9d1edafecfa828878d78915243ce54929cf6430705a47e0d39f5b94ed5b9659a9e18e9bb134f65db3c6005de8e88deea458fad0c80411a015398a73d11f78fc56c241fbe7804bb6e11449ca5017f84b781f4a75f336d69080d982c499b0612d72a8c90d4f8c201ef06811ff93a3d69904727faf62761763c986b", 16);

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

