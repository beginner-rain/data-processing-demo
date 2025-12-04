package com.kafa.dataprocessingdemo.server;

import java.util.List;
import java.util.Objects;

public interface SelectService {
    void init();
    void createIndex(String indexName);
    void put(Object key, byte[] value,String indexName);
    List<byte[]> get(Object key, String indexName);
    void close();
}
