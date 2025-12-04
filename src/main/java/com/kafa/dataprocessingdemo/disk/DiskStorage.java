package com.kafa.dataprocessingdemo.disk;

import java.io.RandomAccessFile;

public class DiskStorage {
    private RandomAccessFile file;

    public DiskStorage(String path) throws Exception {
        file = new RandomAccessFile(path, "rw");
    }

    public synchronized long writeRecord(byte[] keyBytes, byte[] valueBytes) throws Exception {
        long offset = file.length();
        file.seek(offset);

        file.writeInt(keyBytes.length);
        file.writeInt(valueBytes.length);
        file.write(keyBytes);
        file.write(valueBytes);

        return offset;
    }

    public byte[] readRecord(long offset) throws Exception {
        file.seek(offset);
        int keyLen = file.readInt();
        int valueLen = file.readInt();
        file.skipBytes(keyLen);

        byte[] valueBytes = new byte[valueLen];
        file.readFully(valueBytes);
        return valueBytes;
    }
}
