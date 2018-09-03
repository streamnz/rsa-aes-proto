package com.us.example.bean;

import com.us.example.constent.CodeConstants;
import com.us.example.exception.BizException;
import org.springframework.util.StringUtils;

import java.io.Serializable;

public class Result<T> implements Serializable {
    private static final long serialVersionUID = -3032015199552656978L;
    private String code;
    private String message;
    private T data;

    public static <T> Result<T> create(String code, String message) {
        return new Result(code, message, (Object) null);
    }

    public static <T> Result<T> create(String code, String message, T data) {
        return new Result(code, message, data);
    }

    /**
     * @param message
     * @param data
     * @param <T>
     * @return
     */
    public static <T> Result<T> successData(String message, T data) {
        return create(CodeConstants.SUCCESS, message, data);
    }

    public static <T> Result<T> successMessage(String message) {
        return successData(message, (T) null);
    }

    public static <T> Result<T> successData(T data) {
        return successData((String) null, data);
    }

    public static <T> Result<T> success() {
        return successMessage((String) null);
    }

    public static <T> Result<T> errorData(String message, T data) {
        return create(CodeConstants.ERROR, message, data);
    }

    public static <T> Result<T> error() {
        return errorMessage((String) null);
    }

    public static <T> Result<T> errorData(T data) {
        return errorData((String) null, data);
    }

    public static <T> Result<T> errorMessage(String message) {
        return errorData(message, (T) null);
    }

    public static <T> Result<T> selectiveMessage(boolean success, String successMessage, String errorMessage) {
        return success ? successMessage(successMessage) : errorMessage(errorMessage);
    }

    public static <T> Result<T> selectiveMessage(boolean success, String successMessage, String errorMessage, T data) {
        return success ? successData(successMessage, data) : errorMessage(errorMessage);
    }

    public static <T> Result<T> error(Error e) {
        return e == null ? null : create(CodeConstants.ERROR, e.getMessage());
    }

    public static <T> Result<T> error(Exception e) {
        return e == null ? null : create(CodeConstants.ERROR, e.getMessage());
    }

    public static <T> Result<T> error(BizException e) {
        if (e == null) {
            return null;
        } else {
            String code = e.getCode();
            code = StringUtils.isEmpty(code) ? CodeConstants.ERROR : code;
            return create(e.getCode(), e.getMessage());
        }
    }

    public Result() {
        this.setMessage("");
    }

    Result(String code, String message, T data) {
        this.setCode(code);
        this.setMessage(message);
        this.setData(data);
    }

    public String getCode() {
        return this.code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public T getData() {
        return this.data;
    }

    public void setData(T data) {
        this.data = data;
    }

    public String getMessage() {
        return this.message;
    }

    public void setMessage(String message) {
        this.message = StringUtils.isEmpty(message) ? "" : message;
    }
}