package test;

import com.zmlearn.rsa.code.Base64;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;

import java.io.UnsupportedEncodingException;

@Slf4j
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
            log.info("toDecodeBody: "+body);
            log.info("decodeBody  : "+tranformStr);
            if (body.equals(tranformStr)){
               log.info("body equals tranforms true");
            }
        } catch (UnsupportedEncodingException e) {
            log.error("testBase63 UnsupportedEncodingException:",e);
        }
    }

}
