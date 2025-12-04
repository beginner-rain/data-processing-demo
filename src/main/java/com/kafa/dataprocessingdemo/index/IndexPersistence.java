package com.kafa.dataprocessingdemo.index;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kafa.dataprocessingdemo.entity.DataPointer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.io.*;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.concurrent.ExecutorService;

@Slf4j
@Component
public class IndexPersistence {

    private final ObjectMapper mapper = new ObjectMapper();

    @Resource
    private ExecutorService indexPersistExecutor;

    /**
     * 保存 snapshot（同步）
     */
    public void saveSnapshotBinary(String indexName,
                                   Map<Object, ConcurrentLinkedDeque<DataPointer>> map,
                                   String basePath) {

        File dir = new File(basePath);
        dir.mkdirs();

        File file = new File(dir, "snapshot-" + indexName + ".bin");
        File temp = new File(dir, "snapshot-" + indexName + ".bin.tmp");

        try (DataOutputStream out = new DataOutputStream(new BufferedOutputStream(new FileOutputStream(temp)))) {

            out.writeInt(map.size());

            for (Map.Entry<Object, ConcurrentLinkedDeque<DataPointer>> e : map.entrySet()) {
                String key = e.getKey().toString();
                out.writeUTF(key);

                var deque = e.getValue();

                out.writeInt(deque.size());  // version count

                for (DataPointer p : deque) {
                    out.writeInt(p.getSegmentId());
                    out.writeInt(p.getOffsetInSegment());
                    out.writeInt(p.getLength());
                }
            }

            out.flush();

            Files.move(temp.toPath(),
                    file.toPath(),
                    StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE);

        } catch (Exception ex) {
            temp.delete();
            throw new RuntimeException("写 snapshot 失败", ex);
        }
    }



    /**
     * 异步保存 snapshot
     */
    public void saveSnapshotAsync(String indexName,
                                  Map<Object, ConcurrentLinkedDeque<DataPointer>> map,
                                  String basePath) {

        indexPersistExecutor.submit(() -> saveSnapshotBinary(indexName, map, basePath));
    }

    /**
     * 从 snapshot + WAL 加载索引
     */
    public Map<Object, ConcurrentLinkedDeque<DataPointer>> loadSnapshotBinary(String indexName, String basePath) {

        File file = new File(basePath + "/snapshot-" + indexName + ".bin");
        Map<Object, ConcurrentLinkedDeque<DataPointer>> map = new HashMap<>();

        if (!file.exists()) {
            return map;
        }

        try (DataInputStream in = new DataInputStream(new BufferedInputStream(new FileInputStream(file)))) {

            int indexCount = in.readInt();

            for (int i = 0; i < indexCount; i++) {
                String key = in.readUTF();
                int versionCount = in.readInt();

                ConcurrentLinkedDeque<DataPointer> list = new ConcurrentLinkedDeque<>();

                for (int j = 0; j < versionCount; j++) {
                    int segmentId = in.readInt();
                    int offset = in.readInt();
                    int length = in.readInt();

                    list.add(new DataPointer(segmentId, offset, length));
                }

                map.put(key, list);
            }

        } catch (Exception e) {
            throw new RuntimeException("读取 snapshot 失败", e);
        }

        return map;
    }

}