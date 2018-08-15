package com.us.example.controller;

import com.alibaba.fastjson.JSON;
import com.us.example.bean.Person;
import com.us.example.common.Bytes;
import com.us.example.common.EncryptToDecrypt;
import com.us.example.common.code.AES;
import com.us.example.common.code.Base64;
import com.us.example.common.utils.ZipUtils;
import com.us.example.service.DemoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;

/**
 * Created by chenghao on 17/1/13.
 */
@RestController
@Api(value = "cache", description = "操作缓存接口")
public class CacheController{

    private static final Logger log = LoggerFactory.getLogger(CacheController.class);

    @Autowired
    private DemoService demoService;

    //http://localhost:8080/put?name=abel&age=23&address=shanghai
    @RequestMapping(value = "/put",method = RequestMethod.POST)
    @ApiOperation(nickname = "put", value = "添加缓存", notes = "")
    public Person put(@RequestParam String param){
        if (param == null){
            return null;
        }
        Person person = JSON.parseObject(param,Person.class);
        return demoService.save(person);
    }

    //http://localhost:8080/able?id=1
    @RequestMapping(value = "/able",method = RequestMethod.POST)
    @ApiOperation(nickname = "findone", value = "findone", notes = "")
    public Person cacheable(Person person){
        return demoService.findOne(person);

    }

    //http://localhost:8080/evit?id=1
    @RequestMapping(value = "/evit",method = RequestMethod.POST)
    @ApiOperation(nickname = "remove", value = "remove", notes = "")
    @ResponseBody
    public String  evit(Integer id){
        demoService.remove(id);
        return "ok";

    }


    @RequestMapping(value = "/string",method = RequestMethod.POST)
    @ApiOperation(nickname = "string",value = "string",notes = "")
    public String decodeString(@RequestParam String param,HttpServletRequest request){
        try {
            request.setCharacterEncoding("UTF-8");
            byte[] bytes = param.getBytes("utf-8");
//            byte[] bytes = Base64.getDecoder().decode(param);
            System.out.println("param: "+param);
            System.out.println(bytes);
            String bodyString =decodeBody(bytes);
            System.out.println("decodeBodyString:"+bodyString);
        } catch (Throwable throwable) {
            log.error("======decode error======");
        }
        return "ok";
    }


    @RequestMapping(value = "/bytes",method = RequestMethod.POST)
    @ApiOperation(nickname = "bytes",value = "bytes",notes = "")
    @ResponseBody
    public String decodeBytes(@RequestParam byte[] param){
        try {
            byte[] bytes = param;
//            byte[] bytes = Base64.getDecoder().decode(param);
            System.out.println("param: "+param);
            System.out.println(bytes);
            String bodyString =decodeBody(bytes);
            System.out.println("decodeBodyString:"+bodyString);
        } catch (Throwable throwable) {
            log.error("======decode error======");
        }
        return "ok";
    }

    protected String decodeBody(byte[] bodyData) throws Throwable {
        String sign;
        Integer zip = 0;
        int contentLength;

        byte[] secretKeyBytes = null;
        String secretKey = null;
        if (bodyData == null || bodyData.length < 1) throw new Exception("Decode bodyString data is null");

        bodyData = Base64.decode(bodyData, 0, bodyData.length, 0);

        if (bodyData == null) {
            throw new Exception("Base64 decode is null.");
        }

        byte[] secretKeyLenBytes = new byte[4];
        System.arraycopy(bodyData, 0, secretKeyLenBytes, 0, 4);
        int secretKeyLen = Bytes.toInt(secretKeyLenBytes);
        if (secretKeyLen < 0) {
            throw new Exception("AES secret key length less than 0.");
        }

        if (secretKeyLen >= bodyData.length) {
            throw new Exception("AES secret key length greater than bytes length.");
        }

        secretKeyBytes = new byte[secretKeyLen];
        System.arraycopy(bodyData, 4, secretKeyBytes, 0, secretKeyLen);
        secretKeyBytes = EncryptToDecrypt.rsaDecodeByPrivateKey(secretKeyBytes);
        if (secretKeyBytes != null && secretKeyBytes.length > 0){
            secretKey = new String(secretKeyBytes, Charset.forName("UTF-8"));
        }

        byte[] dataLenBytes = new byte[4];
        System.arraycopy(bodyData, 4 + secretKeyLen, dataLenBytes, 0, 4);
        int dataLen = Bytes.toInt(dataLenBytes);
        if (dataLen < 0) {
            throw new Exception("Data length less than 0.");
        }

        if (dataLen >= bodyData.length) {
            throw new Exception("Data length greater than bytes length.");
        }

        byte[] data = new byte[dataLen];
        System.arraycopy(bodyData, 8 + secretKeyLen, data, 0, dataLen);
        AES aes = new AES(secretKeyBytes);
        bodyData = aes.decode(data);
        if (bodyData == null || bodyData.length < 1) {
            throw new Exception("Decode data result is null.");
        }
        if (zip != null && zip == 1) {
            bodyData = ZipUtils.unzip(bodyData);
        }
        if (bodyData == null || bodyData.length < 1) {
            throw new Exception("ungzip data result is null.");
        }
        String bodyString = new String(bodyData, Charset.forName("UTF-8")).trim();
        return bodyString;
    }

    /***
     * Get request query string, form method : post
     *
     * @param request
     * @return byte[]
     * @throws IOException
     */
    public static byte[] getRequestPostBytes(HttpServletRequest request) throws IOException {
        int contentLength = request.getContentLength();
        /*当无请求参数时，request.getContentLength()返回-1 */
        InputStream is = request.getInputStream();
        if(contentLength<0){
            return null;
        }
        byte buffer[] = new byte[contentLength];
        for (int i = 0; i < contentLength;) {
            int readlen = is.read(buffer, i,contentLength - i);
            if (readlen == -1) {
                break;
            }
            i += readlen;
        }
        return buffer;
    }

    public static String getRequestPostStr(HttpServletRequest request)
            throws IOException {
        byte buffer[] = getRequestPostBytes(request);
        String charEncoding = request.getCharacterEncoding();
        if (charEncoding == null) {
            charEncoding = "UTF-8";
        }
        return new String(buffer, charEncoding);
    }

}