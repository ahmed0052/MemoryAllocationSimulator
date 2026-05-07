package com.example.memoryallocation;

public class Segment {
    private final String name;
    private final int size;
    private int base;

    public Segment(String name, int size) {
        if (name == null || name.isBlank())
            throw new IllegalArgumentException();
        if (size <= 0)
            throw new IllegalArgumentException();
        this.name = name;
        this.size = size;
        this.base = -1;
    }

    public String getName() { return name; }
    public int getSize() { return size; }
    public int    getBase()        { return base; }
    public int    getEnd()         { return base + size; }

    public void setBase(int base)  { this.base = base; }
    public void resetBase()        { this.base = -1; }
}
