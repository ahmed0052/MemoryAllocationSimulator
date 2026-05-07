package com.example.memoryallocation;

import java.util.ArrayList;
import java.util.List;

public class Process {
    private String name;
    private List<Segment> segments;

    public Process(String name) {
        this.name = name;
        this.segments = new ArrayList<>();
    }

    public void addSegment(Segment s) {
        segments.add(s);
    }

    public String getName() { return name; }
    public List<Segment> getSegments() { return segments; }

    public int getTotalSize() {
        int total = 0;
        for (Segment seg : segments) {
            total += seg.getSize();
        }
        return total;
    }
}