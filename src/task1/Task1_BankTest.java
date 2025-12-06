package task1;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class Task1_BankTest {
    private static final int NUM_ACCOUNTS = 100;
    private static final int NUM_THREADS = 5000;
    private static final int MAX_TRANSFER_AMOUNT = 100;
    private static final int INITIAL_BALANCE_RANGE = 1000;
    
    public static void main(String[] args) {
        System.out.println("=== Тестування переказу коштів ===");
        System.out.println("Кількість рахунків: " + NUM_ACCOUNTS);
        System.out.println("Кількість потоків: " + NUM_THREADS);
        System.out.println();
        
        List<Task1_Account> accounts = new ArrayList<>();
        Random random = new Random();
        
        for (int i = 0; i < NUM_ACCOUNTS; i++) {
            int initialBalance = random.nextInt(INITIAL_BALANCE_RANGE) + 100;
            accounts.add(new Task1_Account(i, initialBalance));
        }
        
        int initialTotal = accounts.stream()
                .mapToInt(Task1_Account::getBalance)
                .sum();
        
        System.out.println("Початкова сума грошей в банку: " + initialTotal);
        System.out.println();
        
        Task1_Bank bank = new Task1_Bank();
        ExecutorService executor = Executors.newFixedThreadPool(NUM_THREADS);
        CountDownLatch latch = new CountDownLatch(NUM_THREADS);
        
        long startTime = System.currentTimeMillis();
        
        for (int i = 0; i < NUM_THREADS; i++) {
            executor.submit(() -> {
                try {
                    Task1_Account from = accounts.get(random.nextInt(NUM_ACCOUNTS));
                    Task1_Account to = accounts.get(random.nextInt(NUM_ACCOUNTS));
                    
                    int maxAmount = Math.min(from.getBalance(), MAX_TRANSFER_AMOUNT);
                    if (maxAmount > 0 && from != to) {
                        int amount = random.nextInt(maxAmount) + 1;
                        bank.transfer(from, to, amount);
                    }
                } catch (Exception e) {
                    System.err.println("Помилка при переказі: " + e.getMessage());
                } finally {
                    latch.countDown();
                }
            });
        }
        
        try {
            latch.await();
            executor.shutdown();
            executor.awaitTermination(1, TimeUnit.MINUTES);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("Перервано очікування: " + e.getMessage());
        }
        
        long endTime = System.currentTimeMillis();
        
        int finalTotal = accounts.stream()
                .mapToInt(Task1_Account::getBalance)
                .sum();
        
        System.out.println("Кінцева сума грошей в банку: " + finalTotal);
        System.out.println("Час виконання: " + (endTime - startTime) + " мс");
        System.out.println();
        
        if (initialTotal == finalTotal) {
            System.out.println("✓ УСПІХ: Сума грошей збігається!");
        } else {
            System.out.println("✗ ПОМИЛКА: Сума грошей не збігається!");
            System.out.println("   Різниця: " + (finalTotal - initialTotal));
        }
        
        System.out.println();
        System.out.println("Статистика по рахунках (перші 10):");
        for (int i = 0; i < Math.min(10, accounts.size()); i++) {
            System.out.println(accounts.get(i));
        }
    }
}

