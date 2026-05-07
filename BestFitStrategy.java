package com.example.memoryallocation;

import java.util.List;

public class BestFitStrategy implements AllocationStrategy {

    @Override
    public Hole findHole(List<Hole> holes, int size) {
        Hole bestHole = null;

        for (Hole hole : holes) {
            if (hole.getSize() >= size) {
                if (bestHole == null || hole.getSize() < bestHole.getSize()) {
                    bestHole = hole;
                }
            }
        }
        return bestHole;
    }

}
