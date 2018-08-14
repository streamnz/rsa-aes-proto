package com.zmlearn.rsa.utils;
import org.apache.log4j.Logger;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URL;
import java.security.SecureRandom;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.KeyManager;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSession;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;

public class HttpsClient {
    private static final String BOUNDARY = "LamfireFormBoundaryucJiylDzwZWyoOSF";
    private static final Logger LOGGER = Logger.getLogger(HttpsClient.class.getName());
    private HttpsURLConnection conn;
    private String charset = "UTF-8";
    private String contentType = "application/x-www-form-urlencoded";
    private String method = "GET";
    private final Map<String, String> requestHeaderMap = new HashMap();
    private int connectTimeOut = 30000;
    private int readTimeOut = 30000;
    private StringBuffer queryBuffer;
    private InputStream _inputStream;
    private OutputStream _outputStream;

    public HttpsClient() {
    }

    public void setCharset(String charset) {
        this.charset = charset;
    }

    public void setMethod(String method) {
        this.method = method.toUpperCase();
    }

    public String getMethod() {
        return this.method;
    }

    public void setContentType(String contentType) {
        this.contentType = contentType;
    }

    public void addPostParameter(String name, String value) {
        if (this.queryBuffer == null) {
            this.queryBuffer = new StringBuffer();
            this.queryBuffer.append(name + "=" + URLUtils.encode(value, this.charset));
        } else {
            this.queryBuffer.append("&");
            this.queryBuffer.append(name + "=" + URLUtils.encode(value, this.charset));
        }
    }

    public void post() throws IOException {
        if (this.queryBuffer == null) {
            throw new RuntimeException("The post parameter is empty.please first invoke 'addPostParameter(String name,String value)' try again.");
        } else {
            this.post(this.queryBuffer.toString().getBytes());
        }
    }

    public void post(byte[] bytes) throws IOException {
        OutputStream output = this.getOutputStream();
        if (output == null) {
            throw new RuntimeException("method [" + this.method + "] output stream has not opened.");
        } else {
            output.write(bytes);
            output.flush();
        }
    }

    public void setRequestHeader(String key, String value) {
        this.requestHeaderMap.put(key, value);
    }

    public void setConnectTimeout(int millis) {
        this.connectTimeOut = millis;
    }

    public void setReadTimeout(int millis) {
        this.readTimeOut = millis;
    }

    public void open(String url) throws Exception {
        this.open(new URL(url));
    }

    public void open(URL url) throws Exception {
        SSLContext sc = SSLContext.getInstance("SSL");
        sc.init((KeyManager[])null, new TrustManager[]{new HttpsClient.TrustAnyTrustManager()}, new SecureRandom());
        this.conn = (HttpsURLConnection)url.openConnection();
        this.conn.setSSLSocketFactory(sc.getSocketFactory());
        this.conn.setHostnameVerifier(new HttpsClient.TrustAnyHostnameVerifier());
        this.conn.setRequestMethod(this.method);
        this.conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 6.1; WOW64) AppleWebKit/535.2 (KHTML, like Gecko) Chrome/15.0.874.120 Safari/535.2");
        this.conn.setReadTimeout(this.readTimeOut);
        this.conn.setConnectTimeout(this.connectTimeOut);
        this.conn.setUseCaches(false);
        this.conn.setDoInput(true);
        boolean isGetMethod = "GET".equalsIgnoreCase(this.method);
        if (isGetMethod) {
            this.conn.setDoOutput(false);
            this.conn.setInstanceFollowRedirects(false);
        } else {
            this.conn.setDoOutput(true);
            this.conn.setInstanceFollowRedirects(true);
            this.conn.setRequestProperty("Connection", "Keep-Alive");
            this.conn.setRequestProperty("Charset", this.charset);
            this.conn.setRequestProperty("Content-Type", this.contentType);
        }

        Iterator var4 = this.requestHeaderMap.entrySet().iterator();

        while(var4.hasNext()) {
            Entry<String, String> entry = (Entry)var4.next();
            this.conn.setRequestProperty((String)entry.getKey(), (String)entry.getValue());
        }

        this.conn.connect();
    }

    public byte[] read() throws IOException {
        InputStream input = this.getInputStream();
        ByteArrayOutputStream result = new ByteArrayOutputStream();
        IOUtils.copy(input, result);
        return result.toByteArray();
    }

    public synchronized InputStream getInputStream() {
        if (this._inputStream != null) {
            return this._inputStream;
        } else {
            try {
                this._inputStream = this.conn.getInputStream();
                return this._inputStream;
            } catch (Exception var2) {
                throw new RuntimeException(var2);
            }
        }
    }

    public synchronized OutputStream getOutputStream() {
        if (this._outputStream != null) {
            return this._outputStream;
        } else {
            try {
                this._outputStream = this.conn.getOutputStream();
                return this._outputStream;
            } catch (Exception var2) {
                throw new RuntimeException(var2);
            }
        }
    }

    public String readAsString() throws IOException {
        return this.readAsString(this.charset);
    }

    public String readAsString(String encoding) throws IOException {
        byte[] content = this.read();
        return content == null ? null : new String(content, encoding);
    }

    public String getResponseHeader(String key) {
        return this.conn.getHeaderField(key);
    }

    public Map<String, List<String>> getResponseHeaders() {
        return this.conn.getHeaderFields();
    }

    public String getContentEncoding() {
        return this.conn.getContentEncoding();
    }

    public int getContentLength() {
        return this.conn.getContentLength();
    }

    public int getResponseCode() throws IOException {
        return this.conn.getResponseCode();
    }

    public String getResponseMessage() throws IOException {
        return this.conn.getResponseMessage();
    }

    public void sendMultipartFormItem(String formItemName, String value) throws IOException {
        StringBuffer buffer = new StringBuffer();
        buffer.append("\r\n--LamfireFormBoundaryucJiylDzwZWyoOSF\r\n");
        buffer.append("Content-Disposition: form-data; name=\"" + formItemName + "\"\r\n");
        buffer.append("Content-Type: text/plain;charset=" + this.charset + "\r\n\r\n");
        buffer.append(value);
        OutputStream output = this.getOutputStream();
        output.write(buffer.toString().getBytes());
        output.flush();
    }

    public void sendMultipartFileAsByteArray(String formItemName, String fileName, byte[] bytes) throws IOException {
        StringBuffer buffer = new StringBuffer();
        buffer.append("\r\n--LamfireFormBoundaryucJiylDzwZWyoOSF\r\n");
        buffer.append("Content-Disposition: form-data; name=\"" + formItemName + "\"; filename=\"" + fileName + "\"\r\n");
        buffer.append("Content-Type: application/octet-stream\r\n\r\n");
        OutputStream output = this.getOutputStream();
        output.write(buffer.toString().getBytes());
        output.write(bytes);
        output.flush();
    }

    public void sendMultipartFile(String formItemName, File file) throws IOException {
        FileInputStream fis = null;

        try {
            fis = new FileInputStream(file);
            this.sendMultipartFileAsStream(formItemName, file.getName(), fis);
        } catch (IOException var8) {
            throw var8;
        } finally {
            IOUtils.closeQuietly(fis);
        }

    }

    public void sendMultipartFileAsStream(String formItemName, String fileName, InputStream input) throws IOException {
        StringBuffer buffer = new StringBuffer();
        buffer.append("\r\n--LamfireFormBoundaryucJiylDzwZWyoOSF\r\n");
        buffer.append("Content-Disposition: form-data; name=\"" + formItemName + "\"; filename=\"" + fileName + "\"\r\n");
        buffer.append("Content-Type: application/octet-stream\r\n\r\n");
        OutputStream output = this.getOutputStream();
        output.write(buffer.toString().getBytes());
        IOUtils.copy(input, output);
        output.flush();
    }

    public void sendMultipartFinish() {
        String endstr = "\r\n--LamfireFormBoundaryucJiylDzwZWyoOSF--\r\n";
        byte[] endbytes = endstr.getBytes();

        try {
            OutputStream output = this.getOutputStream();
            output.write(endbytes);
        } catch (IOException var4) {
            LOGGER.error(var4.getMessage(), var4);
        }

    }

    public void close() {
        try {
            IOUtils.closeQuietly(this._outputStream);
            this._outputStream = null;
        } catch (Exception var3) {
            ;
        }

        try {
            IOUtils.closeQuietly(this._inputStream);
            this._inputStream = null;
        } catch (Exception var2) {
            ;
        }

        if (this.conn != null) {
            this.conn.disconnect();
        }

    }

    public static class ContentType {
        public static final String multipart_form_data = "multipart/form-data; boundary=LamfireFormBoundaryucJiylDzwZWyoOSF";
        public static final String application_x_www_form_urlencoded = "application/x-www-form-urlencoded";

        public ContentType() {
        }
    }

    private static class TrustAnyHostnameVerifier implements HostnameVerifier {
        private TrustAnyHostnameVerifier() {
        }

        public boolean verify(String hostname, SSLSession session) {
            return true;
        }
    }

    private static class TrustAnyTrustManager implements X509TrustManager {
        private TrustAnyTrustManager() {
        }

        public void checkClientTrusted(X509Certificate[] chain, String authType) throws CertificateException {
        }

        public void checkServerTrusted(X509Certificate[] chain, String authType) throws CertificateException {
        }

        public X509Certificate[] getAcceptedIssuers() {
            return new X509Certificate[0];
        }
    }
}
