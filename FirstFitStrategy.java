package com.example.memoryallocation;

import java.util.List;

public class FirstFitStrategy implements AllocationStrategy {

    @Override
    public Hole findHole(List<Hole> holes, int size) {
        for (Hole hole : holes) {
            if (hole.getSize() >= size) {
                return hole;
            }
        }
        return null;
    }

}
