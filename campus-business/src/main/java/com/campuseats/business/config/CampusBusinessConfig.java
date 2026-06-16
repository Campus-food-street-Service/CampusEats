package com.campuseats.business.config;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@MapperScan("com.campuseats.**.mapper")
public class CampusBusinessConfig {

}
