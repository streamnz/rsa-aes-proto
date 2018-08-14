package com.zmlearn.rsa.utils;

import com.google.common.collect.Lists;
import org.apache.log4j.Logger;
import org.springframework.util.StringUtils;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.UnsupportedEncodingException;
import java.net.InetAddress;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.net.UnknownHostException;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class URLUtils {
    private static final Logger logger = Logger.getLogger(URLUtils.class.getName());

    public URLUtils() {
    }

    public static String encode(String data, String charset) {
        try {
            return URLEncoder.encode(data, charset);
        } catch (UnsupportedEncodingException var3) {
            throw new RuntimeException(var3);
        }
    }

    public static String decode(String data, String charset) {
        try {
            return URLDecoder.decode(data, charset);
        } catch (UnsupportedEncodingException var3) {
            logger.warn(var3.getMessage(), var3);
            throw new RuntimeException(var3);
        }
    }

    public static String buildQueryString(Map<String, String> map, String charset) {
        if (map != null && !map.isEmpty()) {
            StringBuilder sb = new StringBuilder();
            int i = 0;

            for(Iterator var4 = map.entrySet().iterator(); var4.hasNext(); ++i) {
                Entry<String, String> entry = (Entry)var4.next();
                if (i > 0) {
                    sb.append("&");
                }

                sb.append((String)entry.getKey());
                sb.append("=");
                sb.append(encode((String)entry.getValue(), charset));
            }

            return sb.toString();
        } else {
            return "";
        }
    }

    public static boolean isUrl(String path) {
        Pattern pattern = Pattern.compile("^(http://|https://){1}[\\w\\.\\-/:]+");
        Matcher matcher = pattern.matcher(path);
        return matcher.find();
    }

    public static void downloadToFile(URL url, File saveAs) throws IOException {
        FileUtils.copyURLToFile(url, saveAs);
    }

    public static byte[] downloadToBytes(URL source) throws IOException {
        InputStream input = source.openStream();

        byte[] var3;
        try {
            ByteArrayOutputStream output = new ByteArrayOutputStream();

            try {
                IOUtils.copy(input, output);
            } finally {
                IOUtils.closeQuietly(output);
            }

            var3 = output.toByteArray();
        } finally {
            IOUtils.closeQuietly(input);
        }

        return var3;
    }

    public static List<String> extractAllUrl(String body) {
        List<String> list = Lists.newArrayList();
        Pattern pattern = Pattern.compile("(http://|https://){1}[\\w\\.\\-/:/?/=]+");
        Matcher matcher = pattern.matcher(body);

        while(matcher.find()) {
            list.add(matcher.group());
        }

        return list;
    }

    public static String extractUrl(String body) {
        List<String> list = Lists.newArrayList();
        Pattern pattern = Pattern.compile("(http://|https://){1}[\\w\\.\\-/:/?/=]+");
        Matcher matcher = pattern.matcher(body);
        return matcher.find() ? matcher.group() : null;
    }

    public static List<String> extractURL(String body, String domain) {
        List<String> list = Lists.newArrayList();
        Pattern pattern = Pattern.compile("(http://|https://){1}" + domain + "[\\w\\.\\-/:/?/=]+");
        Matcher matcher = pattern.matcher(body);

        while(matcher.find()) {
            list.add(matcher.group());
        }

        return list;
    }

    public static String getHostAddress(URL url) throws UnknownHostException {
        InetAddress addr = InetAddress.getByName(url.getHost());
        return addr.getHostAddress();
    }

    public static String getHostAddress(String url) throws UnknownHostException, MalformedURLException {
        return getHostAddress(new URL(url));
    }

    private static String switchToIPAddressUrl(String urlAddr) {
        try {
            URL url = new URL(urlAddr);
            InetAddress addr = InetAddress.getByName(url.getHost());
            String ipAddr = addr.getHostAddress();
            return StringUtils.replace(urlAddr, url.getHost(), ipAddr);
        } catch (Exception var4) {
            logger.error("[host name to host address failed] : " + var4.getMessage(), var4);
            return urlAddr;
        }
    }
}
