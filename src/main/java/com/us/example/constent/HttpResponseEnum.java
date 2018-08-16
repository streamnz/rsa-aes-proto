package com.us.example.constent;



public enum  HttpResponseEnum {

    SUCCESS_TO_DECRYPT("200","请求成功 对message进行解密操作"),
    SUCCESS_NOT_DECRYPT("201","请求成功 对message进行解密操作"),
    SIGN_NOT_CORRECT("501","签名错误"),
    DECRYPT_BODYSTRING_NULL("502","解密bodyString为空"),
    DECRYPT_BASE64_BODYDATA_NULL("503","解密bodyData为空"),
    DECRYPT_AES_KEYLENGTH_BELOW_ZERO("504","解密aeskey长度小于0"),
    DECRYPT_AES_KEYLENGTH_TOO_LARGE("505","解密aeskey长度大于字节数组长度"),
    DECRYPT_DATALENGTH_TOO_SMALL("506","解密后数据长度太小"),
    DECRYPT_DATALENGTH_TOO_LARGE("507","解密后数据长度太大"),
    DECRYPT_DATA_RESULT_NULL("508","解密后数据结果为空"),

    UNZIP_EXCEPTION("509","解压数据异常"),
    UNZIP_IO_EXCEPTION("510","解压IO异常"),
    UNZIP_DATA_NULL("511","解压后数据为空异常"),

    MOBRSA_DECODE("512","MOBRsa decode 方法异常"),
    MOBRSA_ENCODEBLOCK("513","MOBRsa encode 方法异常"),
    MOBRSA_PADDINGBLOCK("514","MOBRsa paddingblock 异常"),




    UNKNOWN_EXCEPTION_IN_SERVER("50111","服务器端未知异常"),

    ;

    HttpResponseEnum(String val, String desc) {
        this.val = val;
        this.desc = desc;
    }

    private String val;
    private String desc;

    public String getVal() {
        return val;
    }

    public void setVal(String val) {
        this.val = val;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }
}
