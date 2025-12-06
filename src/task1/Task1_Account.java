package task1;

import java.util.concurrent.locks.ReentrantLock;

public class Task1_Account {
    private int balance;
    private final ReentrantLock lock = new ReentrantLock();
    private final int id;
    
    public Task1_Account(int id, int initialBalance) {
        this.id = id;
        this.balance = initialBalance;
    }
    
    public int getId() {
        return id;
    }
    
    public int getBalance() {
        lock.lock();
        try {
            return balance;
        } finally {
            lock.unlock();
        }
    }
    
    public void withdraw(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Amount cannot be negative");
        }
        lock.lock();
        try {
            if (balance < amount) {
                throw new IllegalStateException("Insufficient funds. Balance: " + balance + ", requested: " + amount);
            }
            balance -= amount;
        } finally {
            lock.unlock();
        }
    }
    
    public void deposit(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Amount cannot be negative");
        }
        lock.lock();
        try {
            balance += amount;
        } finally {
            lock.unlock();
        }
    }
    
    public ReentrantLock getLock() {
        return lock;
    }
    
    @Override
    public String toString() {
        return "Account{id=" + id + ", balance=" + getBalance() + "}";
    }
}

