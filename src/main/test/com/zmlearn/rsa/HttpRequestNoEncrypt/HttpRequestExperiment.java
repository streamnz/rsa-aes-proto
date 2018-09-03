package com.zmlearn.rsa.HttpRequestNoEncrypt;

import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Map;

@Slf4j
public class HttpRequestExperiment implements Runnable {

    private Map<String,Object> par = new HashMap<>();
    private String url;
    private GetEntity getEntity;

    @Override
    public void run() {
        try{
            GetEntity resp = new GetEntity(url,par).invoke();
//			HttpUtils.GetEntity resp = new HttpUtils.GetEntity("http://127.0.0.1:8082/alias/5a17d35b6bebf533e380bc91" , null).invoke();
            String resp1 = resp.getResp();
            log.info(resp1);
        }catch (Exception e){
            log.error("Exception",e);
        }
    }

//    public static void main(String[] args) {
//        String mobile = "18874075848";
//        String password = "qinghualaoshi1dui1";
//        String url = "http://127.0.0.1:8080/api/examPaper";
//        ExamPaperSearchDTO e = new ExamPaperSearchDTO();
//        e.setPageIndex(1);
//        e.setPageSize(10);
//        HttpRequestExperiment h = new HttpRequestExperiment(e,password,mobile,url);
//        h.run();
//
//    }
}
