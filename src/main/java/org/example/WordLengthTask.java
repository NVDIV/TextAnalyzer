package org.example;

import java.util.*;
import java.util.concurrent.*;

class WordLengthTask extends RecursiveTask<List<Integer>> {

    private final String[] words;
    private final int start;
    private final int end;

    private static final int THRESHOLD = 1000;

    public WordLengthTask(String[] words, int start, int end) {
        this.words = words;
        this.start = start;
        this.end = end;
    }

    @Override
    protected List<Integer> compute() {

        if (end - start <= THRESHOLD) {
            List<Integer> result = new ArrayList<>();

            for (int i = start; i < end; i++) {
                if (!words[i].isBlank()) {
                    result.add(words[i].length());
                }
            }

            return result;
        }

        int mid = (start + end) / 2;

        WordLengthTask left = new WordLengthTask(words, start, mid);
        WordLengthTask right = new WordLengthTask(words, mid, end);

        left.fork();
        List<Integer> rightResult = right.compute();
        List<Integer> leftResult = left.join();

        leftResult.addAll(rightResult);
        return leftResult;
    }
}