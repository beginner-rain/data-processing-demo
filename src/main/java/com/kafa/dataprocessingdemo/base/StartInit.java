package com.kafa.dataprocessingdemo.base;

import com.kafa.dataprocessingdemo.entity.ParametersConfig;
import com.kafa.dataprocessingdemo.index.IndexConfiguration;
import com.kafa.dataprocessingdemo.server.SelectService;
import org.springframework.context.annotation.Configuration;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;

@Configuration
public class StartInit {

    @Resource
    private SelectService selectService;
    @Resource
    private ParametersConfig parametersConfig;
    @Resource
    private IndexConfiguration indexConfiguration;

    @PostConstruct
    private void init(){
        System.out.println(parametersConfig.getIndexMaxLength());
        System.out.println(parametersConfig.getBasePath());
        selectService.init();
        indexConfiguration.createIndex("1");
        selectService.put("k1","Hello MiniDB".getBytes(),"1");
        selectService.put("k2","Dynamic block record".getBytes(),"1");
        long startTime = System.currentTimeMillis();
        for (int i = 0; i < 100000; i++) {
            selectService.put(i,"Dynamic block record".getBytes(),"1");
        }
        System.out.println(System.currentTimeMillis()-startTime);
        selectService.put("k2","Dynamic block record1231231".getBytes(),"1");
//        indexConfiguration.restoreAllIndexes();
        long timeMillis = System.currentTimeMillis();
        for (int i = 0; i < 10000; i++) {
            selectService.get("k1","1");
        }
        System.out.println(System.currentTimeMillis()-timeMillis);

        System.out.println(selectService.get("k1","1"));
        for(byte[] bytes : selectService.get("k2","1")){
            System.out.println(new String(bytes));
        }


    }
}
