package com.us.example.dao;

import com.us.example.bean.Person;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Created by chenghao.
 */
public interface PersonRepository extends JpaRepository<Person, Integer> {

}
