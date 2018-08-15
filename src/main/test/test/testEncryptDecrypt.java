package test;

import com.alibaba.fastjson.JSON;
import com.google.gson.Gson;
import com.us.example.bean.Person;
import com.us.example.common.CommonAction;
import com.zmlearn.rsa.HttpRequestNoEncrypt.HttpUtils;
import com.zmlearn.rsa.utils.RandomUtils;
import org.junit.Before;
import org.junit.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.charset.Charset;
import java.util.HashMap;
import java.util.Map;

public class testEncryptDecrypt extends CommonAction {

    private static final Logger log = LoggerFactory.getLogger(testEncryptDecrypt.class);

    Person person = null;
    String aesKey = null;
    byte[] aesKeyBytes = null;
    Integer zip = 0;

    @Before
    public void before(){
        person = new Person(11,"hao",29,"to be or not to be++++++++++!");
        aesKey = RandomUtils.randomText(16, 16).toLowerCase();
        aesKeyBytes = aesKey.getBytes(Charset.forName("UTF-8"));
        zip =0;
    }

    @Test
    public void testEncryptDecrypt(){
        String url = "http://localhost:8080/encrypt/param";
        Map<String,String> par = new HashMap<>();
        par.put("key1","value1");
        par.put("key2","value2");
        par.put("key3", JSON.toJSONString(person));
        JSON json = (JSON) JSON.toJSON(par);
        String encryptBody = null;
        Map<String,String> map = new HashMap<>();
        try {
            encryptBody = buildBody(json,0);
            log.info(encryptBody);
            par.put("param",encryptBody);
            log.info("param:"+par);
            String r = HttpUtils.doPost(url,par, "utf-8");
            Gson gson = new Gson();
            map = gson.fromJson(r,map.getClass());
            String result = map.get("result");
            byte[] bodyData = result.getBytes(Charset.forName("UTF-8"));
            String bodyString = decodeByPublicKey(bodyData,0);
            log.info(bodyString);
        } catch (Exception e) {
            log.error("Exception",e);
        } catch (Throwable throwable) {
            log.error("Throwable",throwable);
        }
    }

}
