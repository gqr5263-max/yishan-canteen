package com.yishan.canteen;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 「颐膳」社区长者饭堂助餐预约系统 启动类
 */
@SpringBootApplication
@MapperScan("com.yishan.canteen.mapper")
public class YishanCanteenApplication {

    public static void main(String[] args) {
        SpringApplication.run(YishanCanteenApplication.class, args);
    }
}
