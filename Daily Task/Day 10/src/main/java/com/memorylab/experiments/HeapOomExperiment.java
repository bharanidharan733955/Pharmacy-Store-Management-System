package com.memorylab.experiments;

import java.util.ArrayList;
import java.util.List;

public final class HeapOomExperiment {

    public static final int CHUNK_SIZE_BYTES = 1024 * 1024;

    public record Result(long maxHeapMb, int chunksAllocated, long allocatedMb, String errorMessage) {
    }

    public Result triggerOom() {
        long maxHeapBytes = Runtime.getRuntime().maxMemory();
        long maxHeapMb = maxHeapBytes / (1024 * 1024);
        List<byte[]> retainedChunks = new ArrayList<>();
        try {
            while (true) {
                retainedChunks.add(new byte[CHUNK_SIZE_BYTES]);
            }
        } catch (OutOfMemoryError err) {
            int allocatedCount = retainedChunks.size();
            retainedChunks.clear();
            return new Result(
                    maxHeapMb,
                    allocatedCount,
                    allocatedCount,
                    err.getClass().getSimpleName() + ": " + err.getMessage()
            );
        }
    }
}
