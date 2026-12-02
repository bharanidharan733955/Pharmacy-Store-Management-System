package com.memorylab.experiments;

import java.util.ArrayList;
import java.util.List;

/**
 * Generates short-lived and periodic heap pressure under -Xmx64m so -Xlog:gc emits real GC events.
 */
public final class GcWorkloadExperiment {

    public record Summary(int batchesCreated, long maxHeapMb, long freeHeapMbAfterGc) {
    }

    public Summary runAllocationBurst() {
        List<byte[]> rollingWindow = new ArrayList<>();
        int totalBatches = 90;
        for (int i = 0; i < totalBatches; i++) {
            // Allocate 512 KiB chunks; drop older entries so GC reclaims Eden/Old space cleanly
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
