package test;

import com.zmlearn.rsa.rsa.MobRSA;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;

import java.math.BigInteger;
import java.nio.charset.Charset;

@Slf4j
public class testUTFNumberByte {

    @Test
    public void testUTF(){
//        log.info("数字字节长度: "+"0".getBytes(Charset.forName("UTF-8")).length);
//        log.info("数字字节长度: "+"1".getBytes(Charset.forName("UTF-8")).length);
//        log.info("数字字节长度: "+"2".getBytes(Charset.forName("UTF-8")).length);
//        log.info("数字字节长度: "+"3".getBytes(Charset.forName("UTF-8")).length);
//        log.info("数字字节长度: "+"4".getBytes(Charset.forName("UTF-8")).length);
//        log.info("数字字节长度: "+"5".getBytes(Charset.forName("UTF-8")).length);
////        log.info("数字字节长度"+"6".getBytes(Charset.forName("UTF-8")).length);
////        log.info("数字字节长度"+"7".getBytes(Charset.forName("UTF-8")).length);
//        log.info("数字字节长度: "+"8".getBytes(Charset.forName("GBK")).length);
//        log.info("数字字节长度: "+"9".getBytes(Charset.forName("UTF-8")).length);
        log.info(""+"asdfasdfasdfasdf".getBytes(Charset.forName("UTF-8")).length);

    }

    @Test
    public void tranPubkey(){

        BigInteger bigPrivateKey = new BigInteger("A1E4D93618B8B240530853E87738403851E15BBB77421F9B2377FB0B4F1C6FC235EAEC92EA25BB76AC221DCE90173A2E232FE1511909C76B15251D4059B288E709C1EF86BCF692757AAD736882DD1E98BEDFED9311A3C22C40657C9A52880BDC4B9E539041D44D52CB26AD13AB086F7DC294D144D6633A62EF91CA1775EB9A09",16);
        BigInteger modules = new BigInteger("65537",16);

        MobRSA smrsa = new MobRSA(1024);
    }
}
