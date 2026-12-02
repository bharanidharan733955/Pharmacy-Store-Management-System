package com.memorylab.experiments;

import java.util.ArrayList;
import java.util.List;

public final class GcWorkloadExperiment {

    public record Summary(int batchesCreated, long maxHeapMb, long freeHeapMbAfterGc) {
    }

    public Summary runAllocationBurst() {
        List<byte[]> rollingWindow = new ArrayList<>();
        int totalBatches = 90;
        for (int i = 0; i < totalBatches; i++) {

            rollingWindow.add(new byte[512 * 1024]);
            if (rollingWindow.size() > 36) {
                rollingWindow.subList(0, 12).clear();
            }
        }
        System.gc();
        Runtime rt = Runtime.getRuntime();
        return new Summary(
                totalBatches,
                rt.maxMemory() / (1024 * 1024),
                rt.freeMemory() / (1024 * 1024)
        );
    }
}
