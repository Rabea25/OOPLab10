package org.example.model;

public record UserAction(int x, int y, int val, int prev) {
    public int[] getAction() {
        return new int[]{x, y, val, prev}; 
    }
    public String toString() {
        return x + "," + y + "," + val + "," + prev;
    }
}
