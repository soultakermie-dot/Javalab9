package task1;

import java.util.concurrent.locks.ReentrantLock;

public class Task1_Bank {
    
    public void transfer(Task1_Account from, Task1_Account to, int amount) {
        if (from == null || to == null) {
            throw new IllegalArgumentException("Accounts cannot be null");
        }
        if (amount < 0) {
            throw new IllegalArgumentException("Amount cannot be negative");
        }
        if (from == to) {
            return; 
        }
        
        Task1_Account first = from.getId() < to.getId() ? from : to;
        Task1_Account second = from.getId() < to.getId() ? to : from;
        
        ReentrantLock firstLock = first.getLock();
        ReentrantLock secondLock = second.getLock();
        
        
        firstLock.lock();
        try {
            secondLock.lock();
            try {
                from.withdraw(amount);
                to.deposit(amount);
            } finally {
                secondLock.unlock();
            }
        } finally {
            firstLock.unlock();
        }
    }
}

