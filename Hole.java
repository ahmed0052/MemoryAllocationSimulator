package com.example.memoryallocation;

public class Hole {
    private int start;
    private int size;

    public Hole(int start, int size) {
        this.start = start;
        this.size = size;
    }

    public int getStart() { return start; }
    public int getSize() { return size; }
    public int getEnd() { return start + size ; }

    public void setStart(int start) { this.start = start; }
    public void setSize(int size) { this.size = size; }

    public Hole copy() {
        return new Hole(start, size);
    }
}
