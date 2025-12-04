package com.kafa.dataprocessingdemo.entity;


import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
public class DataPointer  {
    // 数据指针，指向磁盘上的一条记录
    private final int segmentId;
    private final int offsetInSegment;
    private final int length;

    @JsonCreator
    public DataPointer(
            @JsonProperty("segmentId") int segmentId,
            @JsonProperty("offsetInSegment") int offsetInSegment,
            @JsonProperty("length") int length) {
        this.segmentId = segmentId;
        this.offsetInSegment = offsetInSegment;
        this.length = length;
    }

    public int getSegmentId() {
        return segmentId;
    }

    public int getOffsetInSegment() {
        return offsetInSegment;
    }

    public int getLength() {
        return length;
    }

    @Override
    public String toString() {
        return "DataPointer{s=" + segmentId + ", off=" + offsetInSegment + ", len=" + length + "}";
    }
}
