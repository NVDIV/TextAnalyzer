package org.example;

import java.util.*;
import java.util.concurrent.*;

// ForkJoin задача
class CommonWordsTask extends RecursiveTask<Set<String>> {

    private static final int THRESHOLD = 2;

    private List<String> documents;

    public CommonWordsTask(List<String> documents) {
        this.documents = documents;
    }

    @Override
    protected Set<String> compute() {

        if (documents.size() <= THRESHOLD) {
            Set<String> result = null;

            for (String doc : documents) {
                Set<String> words = new HashSet<>(
                        Arrays.asList(doc.toLowerCase().split("\\W+"))
                );

                if (result == null) {
                    result = words;
                } else {
                    result.retainAll(words);
                }
            }

            return result;
        }

        int mid = documents.size() / 2;

        CommonWordsTask left = new CommonWordsTask(
                documents.subList(0, mid));
        CommonWordsTask right = new CommonWordsTask(
                documents.subList(mid, documents.size()));

        left.fork();
        Set<String> rightResult = right.compute();
        Set<String> leftResult = left.join();

        leftResult.retainAll(rightResult);
        return leftResult;
    }
}

// Основний клас
public class Main {

    public static Set<String> sequential(List<String> docs) {
        Set<String> result = null;

        for (String doc : docs) {
            Set<String> words = new HashSet<>(
                    Arrays.asList(doc.toLowerCase().split("\\W+"))
            );

            if (result == null) {
                result = words;
            } else {
                result.retainAll(words);
            }
        }

        return result;
    }

    public static void main(String[] args) {

        List<String> documents = List.of(
                "Java is a programming language and platform",
                "Java supports multithreading and concurrency",
                "Concurrency in Java is powerful"
        );

        long t1 = System.nanoTime();
        Set<String> seqResult = sequential(documents);
        long t2 = System.nanoTime();

        ForkJoinPool pool = new ForkJoinPool();
        long t3 = System.nanoTime();
        Set<String> fjResult = pool.invoke(new CommonWordsTask(documents));
        long t4 = System.nanoTime();

        long seqTime = (t2 - t1) / 1_000_000;
        long fjTime = (t4 - t3) / 1_000_000;

        System.out.println("Sequential result: " + seqResult);
        System.out.println("ForkJoin result: " + fjResult);

        System.out.println("Sequential time: " + seqTime + " ms");
        System.out.println("ForkJoin time: " + fjTime + " ms");

        double speedup = (double) seqTime / fjTime;
        System.out.println("Speedup: " + speedup);
    }
}