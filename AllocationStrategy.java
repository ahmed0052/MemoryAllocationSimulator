package com.example.memoryallocation;

public interface AllocationStrategy {

    Hole findHole(java.util.List<Hole> holes, int size);
}
