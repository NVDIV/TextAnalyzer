package org.example;

import java.util.*;
import java.util.concurrent.*;

// ForkJoin задача
class SearchTask extends RecursiveTask<List<String>> {

    private static final int THRESHOLD = 10;

    private List<String> documents;
    private List<String> keywords;

    public SearchTask(List<String> documents, List<String> keywords) {
        this.documents = documents;
        this.keywords = keywords;
    }

    @Override
    protected List<String> compute() {

        if (documents.size() <= THRESHOLD) {
            List<String> result = new ArrayList<>();

            for (String doc : documents) {
                String lowerDoc = doc.toLowerCase();

                for (String key : keywords) {
                    if (lowerDoc.contains(key.toLowerCase())) {
                        result.add(doc);
                        break;
                    }
                }
            }

            return result;
        }

        int mid = documents.size() / 2;

        SearchTask left = new SearchTask(
                documents.subList(0, mid), keywords);
        SearchTask right = new SearchTask(
                documents.subList(mid, documents.size()), keywords);

        left.fork();
        List<String> rightResult = right.compute();
        List<String> leftResult = left.join();

        leftResult.addAll(rightResult);
        return leftResult;
    }
}

// Основний клас
public class Main {

    public static List<String> sequential(List<String> docs, List<String> keys) {

        List<String> result = new ArrayList<>();

        for (String doc : docs) {
            String lowerDoc = doc.toLowerCase();

            for (String key : keys) {
                if (lowerDoc.contains(key.toLowerCase())) {
                    result.add(doc);
                    break;
                }
            }
        }

        return result;
    }

    public static void main(String[] args) {

        List<String> documents = List.of(
                "Java is widely used in enterprise applications",
                "Database systems store and manage data",
                "Networks are essential for distributed systems",
                "Cooking recipes and food blogs",
                "Concurrency improves performance in modern systems",
                "Travel and tourism information"
        );

        List<String> keywords = List.of(
                "java", "data", "network", "database", "concurrency", "algorithm"
        );

        long t1 = System.nanoTime();
        List<String> seqResult = sequential(documents, keywords);
        long t2 = System.nanoTime();

        ForkJoinPool pool = new ForkJoinPool();
        long t3 = System.nanoTime();
        List<String> fjResult = pool.invoke(new SearchTask(documents, keywords));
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