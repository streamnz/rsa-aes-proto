package test;

import com.alibaba.fastjson.JSON;
import com.us.example.bean.Person;
import com.us.example.common.CommonAction;
import com.us.example.common.EncryptToDecrypt;
import com.us.example.common.code.AES;
import com.us.example.common.code.Base64;
import com.us.example.common.utils.RandomUtils;
import org.junit.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.ByteBuffer;
import java.nio.charset.Charset;

public class testEncryptDemo extends CommonAction {
    private static final Logger log = LoggerFactory.getLogger(testEncryptDemo.class);

    protected String aesKey;
    protected byte[] aesKeyBytes;

    @Test
    public void testEncryptProcess() throws Throwable {
        Person person = new Person(11,"hao",29,"to be++++++ or not to #$%%%^^^&&*&be!");
        JSON json = (JSON) JSON.toJSON(person);
        aesKey = RandomUtils.randomText(16, 16).toLowerCase();
        aesKeyBytes = aesKey.getBytes(Charset.forName("UTF-8"));

        AES aes = new AES(aesKeyBytes);
        String jsonStr = JSON.toJSONString(json);
        byte[] body=jsonStr.getBytes("UTF-8");
//        if (zip == 1) {
//            body = ZipUtils.zip(body);
//        }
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
        String result = Base64.encode(data).replaceAll("\n", "");
        byte[] decrypt = result.getBytes(Charset.forName("UTF-8"));
        int length = decrypt.length;
        String tranform = new String(decrypt,"utf-8");

        String getTranform = tranform;

        byte[] decodeTranform = getTranform.getBytes("utf-8");
        byte[] bodyData = decodeTranform;

        String bodyString = decodeBody(bodyData,0);
        log.info("decodeBodyString:"+bodyString);

    }

    protected byte[] encode(byte[] data) {
        try {
            return EncryptToDecrypt.rsaEncodeByPublicKey(data);
        } catch (Throwable throwable) {
            log.error("Throwable",throwable);
            return null;
        }
    }

    protected byte[] rsaDecode(byte[] data) {
        try {
            return EncryptToDecrypt.rsaDecodeByPublicKey(data);
        } catch (Throwable throwable) {
            log.error("Throwable",throwable);
            return null;
        }
    }
}
