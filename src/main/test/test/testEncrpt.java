package test;

import com.alibaba.fastjson.JSON;
import com.us.example.bean.Person;
import com.zmlearn.rsa.HttpRequestNoEncrypt.HttpUtils;
import com.zmlearn.rsa.HttpRequestNoEncrypt.PostEntity;
import com.zmlearn.rsa.code.AES;
import com.zmlearn.rsa.code.Base64;
import com.zmlearn.rsa.rsa.EncryptToDecrypt;
import com.zmlearn.rsa.utils.RandomUtils;
import com.zmlearn.rsa.utils.ZipUtils;
import org.junit.Before;
import org.junit.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URLEncoder;
import java.nio.ByteBuffer;
import java.nio.charset.Charset;
import java.util.HashMap;
import java.util.Map;

public class testEncrpt  {
    private static final Logger log = LoggerFactory.getLogger(testEncrpt.class);

    Person person = null;
    String aesKey = null;
    byte[] aesKeyBytes = null;
    Integer zip = 0;
    @Before
    public void before(){
        person = new Person(11,"hao",29,"to be or not to be++++++++++!");
        aesKey = RandomUtils.randomText(16, 16).toLowerCase();
        aesKeyBytes = aesKey.getBytes(Charset.forName("UTF-8"));
    }

    @Test
    public void NoEncryptParam(){
        String url = "http://localhost:8080/put";
        Map<String,String> par = new HashMap<>();
        par.put("param",JSON.toJSONString(person));
        PostEntity resp = new PostEntity(url,JSON.toJSONString(person)).invoke(false);
//			HttpUtils.GetEntity resp = new HttpUtils.GetEntity("http://127.0.0.82/alias/5a17d35b6bebf533e380bc91" , null).invoke();
        String resp1 = resp.getResp();
        log.info("resp1: "+resp1);
    }

    @Test
    public void testNoEncryptParam2(){
        String url = "http://localhost:8080/put";
        Map<String,String> par = new HashMap<>();
        par.put("param",JSON.toJSONString(person));
        String r = HttpUtils.doPost(url,par, "utf-8");
        log.info("==========");
        log.info("resp1: "+r);
        log.info("==========");
    }

    @Test
    public void testEncryptParam() throws Exception {
        String url = "http://localhost:8080/string";
        Map<String,String> par = new HashMap<>();
        String buildBody = buildBody((JSON) JSON.toJSON(person));
        log.info(buildBody);
        par.put("param",buildBody);
        String r = HttpUtils.doPost(url,par, "utf-8");
        log.info("==========");
        log.info("resp: "+r);
        log.info("==========");
    }

    protected String buildBody(JSON json) throws Exception {
        //LOGGER.info("Request aes key:[" + aesKey + "]");
        AES aes = new AES(aesKeyBytes);

        String jsonStr = JSON.toJSONString(json);
        byte[] body=jsonStr.getBytes("UTF-8");

        if (zip == 1) {
            body = ZipUtils.zip(body);
        }
        body = aes.encode(body);
        int bodyLen = body.length;

        byte[] encodeAesKeyBytes = encode(aesKeyBytes);
        int encodeAesKeyLen = encodeAesKeyBytes.length;

        byte[] data = new byte[8 + encodeAesKeyLen + bodyLen];

        ByteBuffer b = ByteBuffer.allocate(4);
        b.putInt(encodeAesKeyLen);
        System.arraycopy(b.array(), 0, data, 0, 4);

        System.arraycopy(encodeAesKeyBytes, 0, data, 4, encodeAesKeyLen);

        b = ByteBuffer.allocate(4);
        b.putInt(bodyLen);
        System.arraycopy(b.array(), 0, data, 4 + encodeAesKeyLen, 4);

        System.arraycopy(body, 0, data, 8 + encodeAesKeyLen, body.length);
        int length = data.length;
        String result = Base64.encode(data).replaceAll("\n","");
        String result2 = URLEncoder.encode(result,"UTF-8");
        return result2;
    }
    protected byte[] encode(byte[] data) {
        try {
            return EncryptToDecrypt.rsaEncodeByPublicKey(data);
        } catch (Throwable throwable) {
            log.error("Throwable:",throwable);
        }
        return null;
    }


}
