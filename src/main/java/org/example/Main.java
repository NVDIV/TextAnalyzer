package org.example;

import java.util.*;
import java.util.concurrent.*;

// Транзакція
class Transaction {
    int from;
    int to;
    int amount;

    public Transaction(int from, int to, int amount) {
        this.from = from;
        this.to = to;
        this.amount = amount;
    }
}

// Банк
class Bank {
    private final int[] accounts;

    public Bank(int n, int initialBalance) {
        accounts = new int[n];
        for (int i = 0; i < n; i++) {
            accounts[i] = initialBalance;
        }
    }

    public synchronized void transfer(int from, int to, int amount) {
        accounts[from] -= amount;
        accounts[to] += amount;
    }

    public int getTotalBalance() {
        int sum = 0;
        for (int acc : accounts) {
            sum += acc;
        }
        return sum;
    }
}

// ForkJoin задача
class TransferTask extends RecursiveAction {

    private static final int THRESHOLD = 1000;

    private List<Transaction> transactions;
    private Bank bank;

    public TransferTask(List<Transaction> transactions, Bank bank) {
        this.transactions = transactions;
        this.bank = bank;
    }

    @Override
    protected void compute() {

        if (transactions.size() <= THRESHOLD) {
            for (Transaction t : transactions) {
                bank.transfer(t.from, t.to, t.amount);
            }
        } else {
            int mid = transactions.size() / 2;

            TransferTask left = new TransferTask(
                    transactions.subList(0, mid), bank);
            TransferTask right = new TransferTask(
                    transactions.subList(mid, transactions.size()), bank);

            invokeAll(left, right);
        }
    }
}

// Основний клас
public class Main {

    public static List<Transaction> generate(int count, int accounts, int maxAmount) {
        Random rand = new Random();
        List<Transaction> list = new ArrayList<>();

        for (int i = 0; i < count; i++) {
            list.add(new Transaction(
                    rand.nextInt(accounts),
                    rand.nextInt(accounts),
                    rand.nextInt(maxAmount)
            ));
        }
        return list;
    }

    public static void sequential(List<Transaction> transactions, Bank bank) {
        for (Transaction t : transactions) {
            bank.transfer(t.from, t.to, t.amount);
        }
    }

    public static void main(String[] args) {

        int accounts = 10;
        int transactionsCount = 1_000_000;

        List<Transaction> data = generate(transactionsCount, accounts, 1000);

        Bank bank1 = new Bank(accounts, 10000);
        Bank bank2 = new Bank(accounts, 10000);

        long t1 = System.nanoTime();
        sequential(data, bank1);
        long t2 = System.nanoTime();

        ForkJoinPool pool = new ForkJoinPool();
        long t3 = System.nanoTime();
        pool.invoke(new TransferTask(data, bank2));
        long t4 = System.nanoTime();

        long seqTime = (t2 - t1) / 1_000_000;
        long fjTime = (t4 - t3) / 1_000_000;

        System.out.println("Sequential: " + seqTime + " ms");
        System.out.println("ForkJoin: " + fjTime + " ms");

        double speedup = (double) seqTime / fjTime;
        System.out.println("Speedup: " + speedup);

        System.out.println("Total balance: " + bank2.getTotalBalance());
    }
}