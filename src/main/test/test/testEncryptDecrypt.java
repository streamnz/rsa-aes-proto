package test;

import com.us.example.bean.Person;
import com.zmlearn.rsa.utils.RandomUtils;
import org.junit.Before;
import org.junit.Test;

import java.nio.charset.Charset;

public class testEncryptDecrypt {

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
    public void testEncryptDecrypt(){

    }

}
