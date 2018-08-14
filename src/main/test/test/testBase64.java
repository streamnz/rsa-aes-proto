package test;

import ch.qos.logback.core.net.SyslogOutputStream;
import com.zmlearn.rsa.code.Base64;
import org.junit.Test;

import java.io.UnsupportedEncodingException;

public class testBase64 {

    @Test
    public void EncodeToDecode(){

        String body ="AAAAhAAAAIAYiKfzfr9iyifnAYRhBXgCLptYB0D8tUbBNCbOaPcwX0MELV0jXT2qydxhW3MivMh3ELITh21MmtKvIanS+3pu2DHy5UjgXk6CGDp6gL3MTMH2sqkF+A6pXu0i692E3D5rnPoYwHSmTe6LGf7bknkYFIueQvvZILqOVLpmaw82GgAAAGBUXj2tj/OXYnv9bvtNVqpBK+8CSa5vJPHbAYMlhPHi06dQ+wJq+LX8UIpiPlWXrNwVtkSEpPhr81g7a5qhgHkzsikCF2RkUCIhVYqGZ1unCwe8C3S0UMq56iRTU7h5DKE=";
        try {
            byte[] bytes = body.getBytes("UTF-8");
            String encryptMsg = Base64.encode(bytes);
            String e = encryptMsg;

            byte[] tranforms = Base64.decode(e);
            String tranformStr = new String(tranforms,"utf-8");
            System.out.println(body);
            System.out.println(tranformStr);
            if (body.equals(tranformStr)){
                System.out.println("true");
            }
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
    }

}
