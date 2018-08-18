package com.zmlearn.rsa.rsa;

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
//        this.bigPrivateKey = new BigInteger("af237246ab83fe9c2fc304427c7e40e190cf463926a85a239ffcd044e90e0e8ede05b2ee0777d5e640ee904e0a8745df459c4692e29671cec525e829c7b64069", 16);
//        this.bigPublicKey = new BigInteger("b8e799f67a1eef8cc6f0969195b29293fa2c6a62c5f8b8e40b43fc11899b4949bb9807c977fd9826da4694aa36d46fac191d47587d21207d0495511e065d4df75a34b3852aa4f6c527d34abb45ecec3ed01386cb29a763bdacbc28ee00f605e5dda70ce50ab168529a04d6909411375770554227922a45eb6900298840163d9", 16);
//        this.bigModule = new BigInteger("2de0c7cd6bbd0fbd03ca237ca2dd104d0e97de1a5bd57dde6c855efab8001fa8e9ee5ea90a8132738095e2c0d7b13d7f5d928d1e005396234b332d1868da8458142f29472f3ff5b832f583ce2f1d7533b5f222e29d59bff3c9c8345e27b8dcc13fb2b71b4509dc3e31cfbde25c9c0c3af3729ed98235f1ef4d9366d6fb64f4b7", 16);
        this.bigPrivateKey = new BigInteger("286498a4d8b4efbd7580a7d63e210e6fa088398f1f2f87e150193c026a7d0ce35180be3ad629af63fc68c06960724c6e337a57d0231a01d925d318e5f299bde574b2c4b7f31fb4f14090a82d37aa3ce4fb8448a1d3f42cd3faec58b61692161b473fbeceac8938aabc14464c5ebf047bbb68bbff43240eebb126ea9d80088481", 16);
        this.bigPublicKey = new BigInteger("10001", 16);
        this.bigModule = new BigInteger("980d6ceba3cd305a6b6e3681c7596161975cdf7e7f154eae09dc1f9457dd49f7aee47fcd7b6f46570bbeaaa8a3eae5cdf2118458449ca49d9fc78461ec2c972742c8b803e7608efbce5f4f6864920a9d456847b8c8197eb642d18781ba63782771854eb55e75d85fc3a0e3e9fdae2ff98d4014423553ab26e0a6d08172731793", 16);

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