package com.kafa.dataprocessingdemo.index;


import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.kafa.dataprocessingdemo.entity.DataPointer;
import com.kafa.dataprocessingdemo.entity.ParametersConfig;
import lombok.Getter;
import org.springframework.context.annotation.Configuration;

import javax.annotation.Resource;
import java.io.File;
import java.util.Map;
import java.util.concurrent.ConcurrentLinkedDeque;

/**
 * 索引配置类
 */
@Configuration
public class IndexConfiguration {

    @Resource
    private ParametersConfig parametersConfig;

    @Resource
    private IndexPersistence persistence;

    @Getter
    private final Cache<String, Cache<Object, ConcurrentLinkedDeque<DataPointer>>> index =
            Caffeine.newBuilder()
                    .maximumSize(200)
                    .build();

    /**
     * 创建索引时自动加载 snapshot
     */
    public Cache<Object, ConcurrentLinkedDeque<DataPointer>> createIndex(String indexName) {

        // 加载持久化结果
        Map<Object, ConcurrentLinkedDeque<DataPointer>> snapshot =
                persistence.loadSnapshotBinary(indexName, parametersConfig.getBasePath());

        Cache<Object, ConcurrentLinkedDeque<DataPointer>> cache =
                Caffeine.newBuilder()
                        .maximumSize(parametersConfig.getIndexMaxLength())
                        .build();

        snapshot.forEach(cache::put);

        index.put(indexName, cache);

        return cache;
    }

    /**
     * 异步持久化所有索引
     */
    public void persistAllAsync(String indexName) {

        Cache<Object, ConcurrentLinkedDeque<DataPointer>> ifPresent = index.getIfPresent(indexName);
        persistence.saveSnapshotAsync(
                indexName,
                ifPresent.asMap(),
                parametersConfig.getBasePath()
        );
    }

    /**
     * 手动触发恢复所有索引
     */
    public void restoreAllIndexes() {

        index.asMap().clear(); // 清理干扰

        File dir = new File(parametersConfig.getBasePath());
        File[] files = dir.listFiles((d, name) -> name.startsWith("snapshot-") && name.endsWith(".json"));

        if (files == null) return;

        for (File f : files) {
            String name = f.getName(); // snapshot-indexName.json
            String indexName = name.substring("snapshot-".length(), name.length() - ".json".length());

            createIndex(indexName);
        }

        System.out.println("全部索引恢复完成。");
    }


}
