package com.example.memoryallocation;

import java.util.*;

public class MemoryManager {
    private int totalSize;
    private List<Hole> holes;
    private Map<String, Process> processes;
    private AllocationStrategy strategy;
    private List<int[]> systemBlocks;

    public MemoryManager(int totalSize, AllocationStrategy strategy) {
        this.totalSize    = totalSize;
        this.strategy     = strategy;
        this.holes        = new ArrayList<>();
        this.processes    = new HashMap<>();
        this.systemBlocks = new ArrayList<>();
    }

    public void addInitialHole(int start, int size) {
        holes.add(new Hole(start, size));
        sortHolesByStart();
    }

    public void finalizeSetup() {
        systemBlocks.clear();
        sortHolesByStart();

        int pointer = 0;
        for (Hole h : holes) {
            if (h.getStart() > pointer) {
                systemBlocks.add(new int[]{pointer, h.getStart() - pointer});
            }
            pointer = h.getStart() + h.getSize();
        }
        if (pointer < totalSize) {
            systemBlocks.add(new int[]{pointer, totalSize - pointer});
        }
    }

    public boolean allocate(Process process) {
        List<Segment> segments = process.getSegments();

        // PHASE 1: Simulate on a copy
        List<Hole> simHoles = copyHoles(holes);

        for (Segment seg : segments) {
            Hole chosen = strategy.findHole(simHoles, seg.getSize());

            if (chosen == null) {
                return false;
            }

            shrinkHole(simHoles, chosen, seg.getSize());
        }

        for (Segment seg : segments) {
            Hole chosen = strategy.findHole(holes, seg.getSize());
            seg.setBase(chosen.getStart());
            shrinkHole(holes, chosen, seg.getSize());
        }

        processes.put(process.getName(), process);
        return true;
    }

    private void shrinkHole(List<Hole> holeList, Hole hole, int size) {
        if (hole.getSize() == size) {
            holeList.remove(hole);
        } else {
            hole.setStart(hole.getStart() + size);
            hole.setSize(hole.getSize() - size);
        }
    }

    public boolean deallocate(String processName) {
        Process process = processes.get(processName);
        if (process == null) {
            return false;
        }

        for (Segment seg : process.getSegments()) {
            holes.add(new Hole(seg.getBase(), seg.getSize()));
            seg.resetBase();
        }

        processes.remove(processName);
        sortHolesByStart();
        mergeAdjacentHoles();

        return true;
    }

    private void mergeAdjacentHoles() {
        int i = 0;
        while (i < holes.size() - 1) {
            Hole curr = holes.get(i);
            Hole next = holes.get(i + 1);

            if (curr.getStart() + curr.getSize() == next.getStart()) {
                curr.setSize(curr.getSize() + next.getSize());
                holes.remove(i + 1);
            } else {
                i++;
            }
        }
    }

    private void sortHolesByStart() {
        holes.sort(Comparator.comparingInt(Hole::getStart));
    }

    private List<Hole> copyHoles(List<Hole> original) {
        List<Hole> copy = new ArrayList<>();
        for (Hole h : original) copy.add(h.copy());
        return copy;
    }

    public Map<String, Process> getProcesses()  { return processes;    }
    public AllocationStrategy   getStrategy()   { return strategy;     }

    public List<Hole>   getHoles()        { return holes;        }
    public List<int[]>  getSystemBlocks() { return systemBlocks; }
    public int          getTotalSize()    { return totalSize;     }
}