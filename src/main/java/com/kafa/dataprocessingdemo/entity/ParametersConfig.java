package com.kafa.dataprocessingdemo.entity;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import lombok.Data;

/**
 * @Description //ParameterConfiguration用于加载基本server配置信息
 * @Date 2023/9/21 15:39
 * @Author wangjianzhe
 **/
@Configuration
@ConfigurationProperties(prefix = "server.parameter")
@Data
public class ParametersConfig {

    /**
     * 索引最大长度
     */
    private int indexMaxLength;


    /**
     * 数据储存磁盘地点
     */
    private String basePath;
}
