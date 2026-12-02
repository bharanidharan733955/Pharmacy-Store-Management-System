package com.library.service;

import com.library.model.WaitlistRequest;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.PriorityQueue;

public class WaitlistService {

    private final Deque<WaitlistRequest> fifoWaitlist = new ArrayDeque<>();

    private final PriorityQueue<WaitlistRequest> priorityWaitlist = new PriorityQueue<>();

    public void addToFifoWaitlist(WaitlistRequest request) {
        fifoWaitlist.offerLast(request);
    }

    public WaitlistRequest pollFifoWaitlist() {
        return fifoWaitlist.pollFirst();
    }

    public WaitlistRequest peekFifoWaitlist() {
        return fifoWaitlist.peekFirst();
    }

    public int getFifoWaitlistSize() {
        return fifoWaitlist.size();
    }

    public List<WaitlistRequest> getFifoWaitlistSnapshot() {
        return new ArrayList<>(fifoWaitlist);
    }

    public void addToPriorityWaitlist(WaitlistRequest request) {
        priorityWaitlist.offer(request);
    }

    public WaitlistRequest pollPriorityWaitlist() {
        return priorityWaitlist.poll();
    }

    public WaitlistRequest peekPriorityWaitlist() {
        return priorityWaitlist.peek();
    }

    public int getPriorityWaitlistSize() {
        return priorityWaitlist.size();
    }

    public List<WaitlistRequest> drainPriorityWaitlistInOrder() {
        List<WaitlistRequest> ordered = new ArrayList<>();
        while (!priorityWaitlist.isEmpty()) {
            ordered.add(priorityWaitlist.poll());
        }
        return ordered;
    }

    public void clearAll() {
        fifoWaitlist.clear();
        priorityWaitlist.clear();
    }
}
