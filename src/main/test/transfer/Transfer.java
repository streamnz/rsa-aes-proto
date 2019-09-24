package transfer;

import org.junit.Test;

import java.io.UnsupportedEncodingException;

public class Transfer {

    @Test
    public void test() throws UnsupportedEncodingException {

        String a = new String("\\u5546\\u57ce\\u6298\\u6263".getBytes(),"utf-8");
        System.out.println(a);
        System.out.println("\\u5546");

    }
}
