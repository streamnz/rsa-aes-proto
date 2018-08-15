package com.zmlearn.rsa.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 常用正则表达式工具类
 * Date: 2017/8/23
 * Time: 22:23
 *
 * @author luob
 */
public class PatternUtils {

    private static final Logger log = LoggerFactory.getLogger(PatternUtils.class);

    // 正则表达式枚举类
    public enum PatternEnum {
        EMAIL, PASSWORD, NUMBER, DATE, IP, USER_IDENTITY, MOBILE, HTTP, HTTPS;
    }

    /**
     * @param patternType 正则表达式枚举类
     * @param value       源字符串
     * @return true/false
     */
    public static boolean matches(PatternEnum patternType, String value) {
        boolean result = false;
        Pattern p = null;
        switch (patternType) {
            case EMAIL:
                p = Pattern.compile("\\w+@\\w+\\.(com|cn)");
                result = p.matcher(value).matches();
                break;
            case PASSWORD:
                p = Pattern.compile("[a-zA-Z0-9\\.,/<>\\?;:'\"\\[\\]\\{\\}`~!@#\\$%\\^&\\*\\(\\)\\-_=\\+\\\\\\|]+");
                result = p.matcher(value).matches();
                break;
            case NUMBER:
                p = Pattern.compile("\\d+");
                result = p.matcher(value).matches();
                break;
            case DATE:
                p = Pattern.compile("20\\d{2}-((0[1-9])|(1[0-2]))-((0[1-9])|([1-2][0-9])|(3[0-1]))");
                result = p.matcher(value).matches();
                break;
            case IP:
                p = Pattern.compile("((25[0-5]|2[0-4]\\d|((1\\d{2})|([1-9]?\\d)))\\.){3}(25[0-5]|2[0-4]\\d|((1\\d{2})|([1-9]?\\d)))");
                result = p.matcher(value).matches();
                break;
            case USER_IDENTITY:
                p = Pattern.compile("(.+\\/.+)\\s(CLV\\/\\d{5})([\\s\\S.]*\\/\\d{5})+(\\s((?i)Android|iOS)\\/[0-9.]+)(\\s(.+\\/.+))+");
                result = p.matcher(value).matches();
                break;
            case MOBILE:
                p = Pattern.compile("^0{0,1}(13[0-9]|15[3-9]|15[0-2]|18[0-9]|17[5-8]|14[0-9]|170|171)[0-9]{8}$");
                result = p.matcher(value).matches();
                break;
            case HTTP:
                p = Pattern.compile("^(http://).*");
                result = p.matcher(value).matches();
                break;
            case HTTPS:
                p = Pattern.compile("^(https://).*");
                result = p.matcher(value).matches();
                break;
            default:
                break;
        }
        return result;
    }

    /**
     * 校验字符串的前几位不包含特殊字符
     *
     * @param res    字符串
     * @param length 前几位包含特殊字符
     * @return 不包含返回true， 包含返回false
     */
    public static boolean prefixNotSpecial(String res, int length) {
        Pattern pattern = Pattern.compile("^[A-Za-z0-9]{" + length + "}.*$");
        return pattern.matcher(res).matches();
    }

    /**
     * 检验字符串是否以特殊字符结尾
     *
     * @param res 字符串
     * @return 以特殊字符结尾，返回true， 不以特殊字符结尾返回false
     */
    public static boolean suffixContainsSpecial(String res) {
        Pattern pattern = Pattern.compile(".*[^A-Za-z0-9]$");
        return pattern.matcher(res).matches();
    }

    /**
     * 字母匹配，不区分大小
     *
     * @param res
     * @param format
     * @return true/false
     */
    public static boolean letterMatchesIgnoreCase(String format, String res) {
        Pattern p = Pattern.compile(format, Pattern.CASE_INSENSITIVE);
        return p.matcher(res).matches();
    }

    /**
     * 匹配URL地址，并且返回匹配的结果
     *
     * @param value
     * @return 返回url列表
     */
    public static List<String> genPatternUrl(String value) {
        List<String> urlList = new ArrayList<String>();
        // Pattern.compile("(http://|https://){1}[\\w\\.\\-/:\\?&%=]+", Pattern.CASE_INSENSITIVE);
        Pattern p = Pattern.compile("(http://|https://){1}[\\w\\.\\-/:\\?&%=,;\\[\\]\\{\\}`~!@#\\$\\^\\*\\(\\)_\\+\\\\\\|]+");
        // "你很http://t.cn/zj8IhAp 不值钱 我在:http://t.cn/zj8IhAp"
        Matcher m = p.matcher(value);
        while (m.find()) {
            urlList.add(m.group());
        }
        return urlList;
    }

    /**
     * 自定义正则表达式匹配
     *
     * @param patternFormat
     * @param value
     * @return true/false
     */
    public static boolean customMatches(String patternFormat, String value) {
        if (StringUtils.isEmpty(patternFormat) || StringUtils.isEmpty(value)) return false;
        Pattern p = Pattern.compile(patternFormat);
        return p.matcher(value).matches();
    }

    /**
     * 去除\n,\r,\t字符
     *
     * @param source
     * @return 返回无换行符的字符串
     */
    public static String filterSpecial(String source) {
        if (StringUtils.isEmpty(source)) return null;
        Pattern p = Pattern.compile("\\s*|t|r|n");
        Matcher m = p.matcher(source);
        return m.replaceAll("");
    }

    /**
     * 从UserAgent获取SDK的版本号
     *
     * @param userAgent
     * @return sdk的版本号
     */
    public static String getVersionForAgent(String userAgent) {
        try {
            Pattern pattern = Pattern.compile("(?<=/).*?(?=\\()", Pattern.CASE_INSENSITIVE);
            Matcher matcher = pattern.matcher(userAgent);
            boolean flag = matcher.find();
            if (flag) return matcher.group(0);
            return null;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * 从UserAgent中获取SDK的平台
     *
     * @param userAgent
     * @return 返回sdk的平台
     */
    public static String getPlatForAgent(String userAgent) {
        try {
            Pattern pattern = Pattern.compile("(?<=\\().*?(?=;)", Pattern.CASE_INSENSITIVE);
            Matcher matcher = pattern.matcher(userAgent);
            boolean flag = matcher.find();
            if (flag) return matcher.group(0);
            return null;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * 提取字符串中的数字
     *
     * @param source
     * @return 数字
     */
    public static String filterNumber(String source) {
        if (StringUtils.isEmpty(source)) return null;
        Pattern p = Pattern.compile("[^0-9]");
        Matcher m = p.matcher(source);
        return m.replaceAll("");
    }

    /***
     * 判断字符串是否是乱码
     *
     * @param strName
     * @return true/false
     */
    public static boolean isMessyCode(String strName) {
        if (StringUtils.isEmpty(strName)) return false;
        Pattern p = Pattern.compile("\\s*|\t*|\r*|\n*");
        Matcher m = p.matcher(strName);
        String after = m.replaceAll("");
        String temp = after.replaceAll("\\p{P}", "");
        char[] ch = temp.trim().toCharArray();
        float chLength = ch.length;
        float count = 0;
        for (int i = 0; i < ch.length; i++) {
            char c = ch[i];
            if (!Character.isLetterOrDigit(c)) {
                if (!isChinese(c)) count = count + 1;
            }
        }
        float result = count / chLength;
        return result > 0.4;
    }

    /**
     * 判断字符串是否存在中文
     *
     * @param c
     * @return true/false
     */
    public static boolean isChinese(char c) {
        Character.UnicodeBlock ub = Character.UnicodeBlock.of(c);
        if (ub == Character.UnicodeBlock.CJK_UNIFIED_IDEOGRAPHS || ub == Character.UnicodeBlock.CJK_COMPATIBILITY_IDEOGRAPHS || ub == Character.UnicodeBlock.CJK_UNIFIED_IDEOGRAPHS_EXTENSION_A || ub == Character.UnicodeBlock.GENERAL_PUNCTUATION || ub == Character.UnicodeBlock.CJK_SYMBOLS_AND_PUNCTUATION || ub == Character.UnicodeBlock.HALFWIDTH_AND_FULLWIDTH_FORMS) {
            return true;
        }
        return false;
    }

    /**
     * 判断字符串中是否包含中文
     *
     * @param str
     * @return boolean
     */
    public static boolean isContainChinese(String str) {
        Pattern p = Pattern.compile("[\u4e00-\u9fa5]");
        Matcher m = p.matcher(str);
        if (m.find()) {
            return true;
        }
        return false;
    }

    /**
     * 判断字符串是否包含中文
     *
     * @param strName
     * @return true/false
     */
    public static boolean containsChinese(String strName) {
        char[] ch = strName.toCharArray();
        for (int i = 0; i < ch.length; i++) {
            char c = ch[i];
            if (isChinese(c)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 密码必须包含：大写英文，小写英文，数字，特殊符号中的3种
     *
     * @param password
     * @return true/false
     */
    public static boolean checkCLPassword(String password) {
        String[] regexArray = new String[]{".*(?=[^A-Za-z0-9]).*", ".*(?=[A-Z]).*", ".*(?=[a-z]).*", ".*(?=[0-9]).*"};
        int i = 0;
        for (String regex : regexArray) {
            Pattern pattern = Pattern.compile(regex, Pattern.MULTILINE);
            boolean result = pattern.matcher(password).matches();
            if (result) i++;
        }
        if (i > 2) return true;
        return false;
    }

    public static String filterUri(String uri) {
        if (StringUtils.isEmpty(uri)) return null;
        Pattern p = Pattern.compile("(/[A-Za-z0-9_]+(/[A-Za-z0-9_]+)+)");
        Matcher m = p.matcher(uri);
        while (m.find()) {
            return m.group();
        }
        return uri;
    }

    /**
     * 判断是否纯数字
     * 2017年6月14日 上午9:56:10
     *
     * @param str
     * @return boolean
     */
    public static boolean isNumeric(String str) {
        Pattern pattern = Pattern.compile("[0-9]*");
        Matcher isNum = pattern.matcher(str);
        if (!isNum.matches()) {
            return false;
        }
        return true;
    }

    public static void main(String[] args) {
        String line = "com.mob.sdk.demo/1.0.0 CLV/20001 IMSDK/10000 iOS/10.1 Asia/Shanghai Lang/zh-CN";
        //Pattern pattern = Pattern.compile("(.+\\/.+)\\s(CLV\\/\\d{5})([\\s\\S.]*\\/\\d{5})+(\\s((?i)Android|iOS)\\/\\d+)(\\s(.+\\/.+))+");
        //boolean matches = pattern.matcher(line).matches();
        log.info(matches(PatternEnum.USER_IDENTITY, line)+"");

    }
}
