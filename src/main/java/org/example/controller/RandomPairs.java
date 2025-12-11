package org.example.controller;

import java.util.*;

public class RandomPairs {
    private static final int MAX_COORD = 80;
    private static final int MAX_UNIQUE_PAIRS = (MAX_COORD + 1) * (MAX_COORD + 1);
    private final Random random;

    public RandomPairs(){
        this.random = new Random();
    }
    public void seedRNG(){
        this.random.setSeed(System.currentTimeMillis());
    }
    public List<int[]> generateDistinctPairs(int n){
        seedRNG();
        if(n < 0 || n > MAX_UNIQUE_PAIRS) throw new IllegalArgumentException("n must be between 0 and "+MAX_UNIQUE_PAIRS+" inclusive.");
        Set<Integer> s = new HashSet<>();
        List<int[]> res = new ArrayList<>(n);

        while(res.size() < n){
            int x = random.nextInt(MAX_COORD+1);
            int y = random.nextInt(MAX_COORD+1);

            int k = x * (MAX_COORD+1) + y;
            if(s.add(k)) res.add(new int[]{x,y});
        }

        return res;
    }
}
