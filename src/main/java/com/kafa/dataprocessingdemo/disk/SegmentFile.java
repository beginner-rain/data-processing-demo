package com.kafa.dataprocessingdemo.disk;

import java.io.*;
import java.nio.*;
import java.nio.channels.FileChannel;

public class SegmentFile implements Closeable {
    public final int segmentId;
    public final String filePath;

    private final RandomAccessFile raf;
    private final FileChannel channel;
    private MappedByteBuffer mmap;

    private final int segmentSize; // 固定大小，比如 128MB

    public SegmentFile(int segmentId, String dir, int segmentSize) throws IOException {
        this.segmentId = segmentId;
        this.segmentSize = segmentSize;

        this.filePath = dir + "/segment-" + String.format("%05d", segmentId) + ".db";

        this.raf = new RandomAccessFile(filePath, "rw");
        this.channel = raf.getChannel();

        // 固定大小
        raf.setLength(segmentSize);

        // mmap 整个 segment
        this.mmap = channel.map(FileChannel.MapMode.READ_WRITE, 0, segmentSize);
    }

    /**
     * append动态长度记录
     */
    public int append(int writePos, byte[] data) {
        int length = data.length;

        mmap.putInt(writePos, length);
        writePos += 4;

        mmap.position(writePos);
        mmap.put(data);

        return writePos + length; // 新的 writePos
    }

    public byte[] read(int offset) {
        int length = mmap.getInt(offset);
        byte[] buf = new byte[length];

        mmap.position(offset + 4);
        mmap.get(buf);

        return buf;
    }

    @Override
    public void close() throws IOException {
        channel.close();
        raf.close();
    }
}
