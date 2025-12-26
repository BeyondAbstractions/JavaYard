package com.example;

import java.util.concurrent.TimeUnit;

class BankAccount {
    // private volatile double balance;
     private double balance;
    

    public BankAccount(double balance) {
        this.balance = balance;
    }



    public double getBalance() {
        return balance;
    }

    // public synchronized void deposit(double amount) {
    public void deposit(double amount) {
        try {
            System.out.println("Deposit - Talking to the teller at the bank...");
            // TimeUnit.MILLISECONDS.sleep(100);
            TimeUnit.SECONDS.sleep(7);
        } catch (InterruptedException ie) {
            throw new RuntimeException(ie);
        }

        synchronized(this) {
            double originalBalance = this.balance;
            this.balance += amount;

            System.out.printf("STARTING BALANCE: %.0f, DEPOSIT (%.0f) : NEW BALANCE = %.0f%n", originalBalance, amount, this.balance);
        }
       
    }
    

    public synchronized void withdraw(double amount) {
        try {
            TimeUnit.MILLISECONDS.sleep(100);
        } catch (InterruptedException ie) {
            throw new RuntimeException(ie);
        }

        double originalBalance = this.balance;

        if (amount <= this.balance) {
            this.balance -= amount;
            System.out.printf("STARTING BALANCE: %.0f, WITHDRAW (%.0f) : NEW BALANCE = %.0f%n", originalBalance, amount, this.balance);
        } else {
            System.out.printf("STARTING BALANCE: %.0f, WITHDRAW (%.0f) : INSUFFCIENT FUNDS!", originalBalance, amount);
        }

        
    }
}


public class SyncExample {
    public static void main(String[] args) {
        BankAccount companyCAccount = new BankAccount(10000);
        Thread thread1 = new Thread(()->{companyCAccount.withdraw(2500);});
        Thread thread2 = new Thread(()->{companyCAccount.deposit(5000);});
        Thread thread3 = new Thread(()->{companyCAccount.withdraw(2500);});
        Thread thread4 = new Thread(()->{companyCAccount.withdraw(5000);});        

        thread1.start();
        thread2.start();
        thread3.start();
        thread4.start();

        try {
            thread1.join();
            thread2.join();
            thread3.join();
            thread4.join();
        } catch (InterruptedException ie) {
            ie.printStackTrace();
        }

        System.out.println("Final balance: " + companyCAccount.getBalance());
    }
}
