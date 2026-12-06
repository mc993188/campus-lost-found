package org.example.springboottext;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

// 项目启动类
@EnableScheduling
@MapperScan("org.example.springboottext.lostfound.mapper")
@SpringBootApplication
public class SpringBootTextApplication {

    public static void main(String[] args) {
        SpringApplication.run(SpringBootTextApplication.class, args);
    }
}
