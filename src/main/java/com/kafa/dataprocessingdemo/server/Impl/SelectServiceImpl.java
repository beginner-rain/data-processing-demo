package com.kafa.dataprocessingdemo.server.Impl;

import com.github.benmanes.caffeine.cache.Cache;
import com.kafa.dataprocessingdemo.disk.SegmentFile;
import com.kafa.dataprocessingdemo.disk.SegmentManager;
import com.kafa.dataprocessingdemo.entity.DataPointer;
import com.kafa.dataprocessingdemo.entity.ParametersConfig;
import com.kafa.dataprocessingdemo.index.IndexConfiguration;
import com.kafa.dataprocessingdemo.server.SelectService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.stream.Collectors;

@Service
public class SelectServiceImpl implements SelectService {

    @Resource
    private IndexConfiguration indexConfiguration;

    @Resource
    private ParametersConfig parametersConfig;

    private SegmentManager segmentManager;

    public void init() {
        try {
            this.segmentManager = new SegmentManager(
                    parametersConfig.getBasePath(),
                    128 * 1024 * 1024  // 每个 Segment 128MB
            );
        } catch (Exception e) {
            throw new RuntimeException("Segment 初始化失败", e);
        }
    }

    @Override
    public void createIndex(String indexName) {
        indexConfiguration.createIndex(indexName);
    }

    @Override
    public List<byte[]> get(Object key, String indexName) {

        Cache<Object, ConcurrentLinkedDeque<DataPointer>> indexCache =
                indexConfiguration.getIndex().getIfPresent(indexName);
        if (indexCache == null) return List.of();

        ConcurrentLinkedDeque<DataPointer> pointerList = indexCache.getIfPresent(key);
        if (pointerList == null) return List.of();

        // 最新版本在前，从队列头遍历
        return pointerList.stream()
                .map(pointer -> segmentManager.read(pointer))
                .collect(Collectors.toList());
    }

    @Override
    public void put(Object key, byte[] value, String indexName) {
        Cache<Object, ConcurrentLinkedDeque<DataPointer>> indexCache =
                indexConfiguration.getIndex().getIfPresent(indexName);

        if (indexCache == null) {
            throw new RuntimeException("索引不存在: " + indexName);
        }

        try {
            DataPointer pointer = segmentManager.append(value);

            // 保存索引到内存
            indexCache.asMap().compute(key, (k, queue) -> {
                if (queue == null) {
                    queue = new ConcurrentLinkedDeque<>();
                }
                queue.addFirst(pointer); // 最新版本在前面
                return queue;
            });

            // 异步持久化此索引
            indexConfiguration.persistAllAsync(indexName);

        } catch (Exception e) {
            throw new RuntimeException("写入失败", e);
        }
    }

    @Override
    public void close() {
        try {
            segmentManager.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

}
