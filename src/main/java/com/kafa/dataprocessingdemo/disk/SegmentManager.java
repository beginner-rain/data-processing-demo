package com.kafa.dataprocessingdemo.disk;

import com.kafa.dataprocessingdemo.entity.DataPointer;

import java.io.Closeable;
import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class SegmentManager implements Closeable {

    private final String dir;
    private final int segmentSize;

    private int currentSegmentId = 0;
    private SegmentFile currentSegment;

    private int writePos = 0;

    private final Map<Integer, SegmentFile> segmentMap = new ConcurrentHashMap<>();

    public SegmentManager(String dir, int segmentSize) throws Exception {
        this.dir = dir;
        this.segmentSize = segmentSize;

        loadOrCreateFirstSegment();
    }

    private void loadOrCreateFirstSegment() throws Exception {
        currentSegment = new SegmentFile(currentSegmentId, dir, segmentSize);
        segmentMap.put(currentSegmentId, currentSegment);
        writePos = 0;
    }

    /**
     * 获取要写入的 segment，可能发生滚动
     */
    private void rotateIfFull(int dataLength) throws Exception {
        int recordSize = 4 + dataLength;

        if (writePos + recordSize > segmentSize) {
            // segment 写满，创建下一个
            currentSegmentId++;
            currentSegment = new SegmentFile(currentSegmentId, dir, segmentSize);
            segmentMap.put(currentSegmentId, currentSegment);

            writePos = 0;
        }
    }

    public DataPointer append(byte[] data) throws Exception {
        rotateIfFull(data.length);

        int offset = writePos;
        writePos = currentSegment.append(offset, data);

        return new DataPointer(currentSegmentId, offset, data.length);
    }

    public byte[] read(DataPointer pointer) {
        SegmentFile seg = segmentMap.get(pointer.getSegmentId());
        return seg.read(pointer.getOffsetInSegment());
    }

    @Override
    public void close() throws IOException {
        for (SegmentFile sf : segmentMap.values()) {
            sf.close();
        }
    }
}

