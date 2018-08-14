package com.us.example.service;

import com.us.example.bean.Person;

/**
 * Created by chenghao on 17/1/13.
 */
public  interface DemoService {
     Person save(Person person);

     void remove(Integer id);

     Person findOne(Person person);

}
