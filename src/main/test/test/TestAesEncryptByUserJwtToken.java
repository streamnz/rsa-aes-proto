package test;

import com.alibaba.fastjson.JSON;
import com.us.example.common.RSAUtils.RSAUtils;
import com.us.example.common.code.AESUtils;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

public class TestAesEncryptByUserJwtToken {



    @Test
    public void test(){

        String UserJwtToken = "eyJhbGciOiJSUzI1NiJ9.eyJzdWIiOiIxMjQwNTgwIiwiY2xhaW1zVHlwZSI6MSwibWF4dXNVc2VySWQiOjEyNDA1ODAsIm9wZW5JZCI6bnVsbCwid2VjaGF0TG9naW5PcGVuSWQiOm51bGwsInVzZXJOYW1lIjoi6ZmI5Lyf5bOwMDA3IiwiZXhwIjoxNTY3NTg0NTA0LCJjbGFzcyI6ImNvbS5zbWN2Lm1heHVzLmF1dGguZW50aXR5Lkp3dFVzZXJDbGFpbXMiLCJ1dWlkIjoiNjI3NzM4MjQ2M2Q3NGY2ZTgyMDUzZDAxNWUwNTY0YTEiLCJpYXQiOjE1NjY5Nzk3MDQsImp0aSI6IjNkZGQ4MTk3LTY2YjUtNGUyMy04MDRmLTUxMTgxNTIzOTFhNCJ9.U8J17B0S0RW3xGb7UdOqaDyd3_sfyK2QgqwNoYjxXPATbCBGgNdWaMpZ-m--QEASkzQ6siA7DQixbhfJWWWazfs2gbA5v6fYqJ3FbFBThN6anCzjvsN7GkfOgp8jw9ltIfAywmRPo3izMeA9ZsLo3peFpsAcnfZFViIi_HWhI1s";

        Map<String,String>  request = new HashMap<>();
        request.put("behaviorCode","329944001061744640test_behavior_reward");
        request.put("rewardType","2");
        request.put("uuid","f89924f7767c471296aeb95ab770b35b");
        String toEncrypt = JSON.toJSONString(request);

        try {
//            String aesKey = UserJwtToken.substring(0,16);
//            System.out.println("request:"+toEncrypt);
//            String a = AESUtils.aesEncrypt(toEncrypt,aesKey);
//            System.out.println("afterEncrypt:"+a);
//            String b = AESUtils.aesDecrypt(a,aesKey);
//            System.out.println("decrypt:"+b);

//            RSAUtils.encryptByPublicKey()

        } catch (Exception e) {
            e.printStackTrace();
        }


    }
}
