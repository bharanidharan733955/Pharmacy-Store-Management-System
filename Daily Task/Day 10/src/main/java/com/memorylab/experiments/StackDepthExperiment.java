package com.memorylab.experiments;

/**
 * Measures maximum JVM recursion depth before StackOverflowError occurs.
 */
public final class StackDepthExperiment {

    public record Result(int maxDepth, String errorType) {
    }

    private int depthCounter = 0;

    public Result measureDepth() {
        depthCounter = 0;
        try {
            recurse(1);
        } catch (StackOverflowError err) {
            return new Result(depthCounter, err.getClass().getSimpleName());
        }
        return new Result(depthCounter, "None");
    }

    private void recurse(int frameNumber) {
        depthCounter = frameNumber;
        // Include a couple of local slots to prevent trivial JIT frame elimination
        long a = frameNumber * 31L;
        long b = a ^ 0x5A5AL;
        if (b == -1L) {
            depthCounter = -1;
        }
        recurse(frameNumber + 1);
    }
}
