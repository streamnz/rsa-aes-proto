package com.us.example.exception;

import com.us.example.constent.HttpResponseEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EncryptException extends RuntimeException {

    private HttpResponseEnum code;

    private String msg;
}
