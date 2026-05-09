package org.example;

import java.util.List;
import java.util.concurrent.ForkJoinPool;

public class Main  {
    public static void main(String[] args) {

        String text = "TEXT";

        String[] words = text.split("\\s+");

        ForkJoinPool pool = new ForkJoinPool();

        long startTime = System.nanoTime();

        WordLengthTask task =
                new WordLengthTask(words, 0, words.length);

        List<Integer> lengths = pool.invoke(task);

        long endTime = System.nanoTime();

        calculateStats(lengths);

        System.out.println("ForkJoin time: " +
                (endTime - startTime) / 1_000_000 + " ms");
    }

    public static void calculateStats(List<Integer> data) {

        int n = data.size();

        double sum = 0;
        for (int x : data) {
            sum += x;
        }

        double mean = sum / n;

        double variance = 0;
        for (int x : data) {
            variance += Math.pow(x - mean, 2);
        }

        variance /= n;

        double stdDev = Math.sqrt(variance);

        System.out.println("Mean = " + mean);
        System.out.println("Variance = " + variance);
        System.out.println("StdDev = " + stdDev);
    }
}