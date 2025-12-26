package com.example;

import java.util.concurrent.TimeUnit;

final class EvenThread extends Thread {

    EvenThread() {
        super("thread-even");
    }

    @Override
    public void run() {
        for (int i=0;i<5;++i) {
            System.out.print(" " + (2*i) + " ");
            try {
                TimeUnit.SECONDS.sleep(1);
            } catch (InterruptedException e) {
                System.out.println(Thread.currentThread().getName() + " thread interrupted!");
                Thread.currentThread().interrupt();
                return;
            }
        }    
    }
}


public class OddEvenThread {

    public static void main(String[] args) {
        final Runnable oddRunnable = new Runnable() {
            public void run() {
                for (int i=0;i<5;++i) {
                    System.out.print(" " + (2*i+1) + " ");
                    try {
                        TimeUnit.SECONDS.sleep(1);
                    } catch (InterruptedException e) {
                        System.out.println(Thread.currentThread().getName() + " thread interrupted!");
                        Thread.currentThread().interrupt();
                        return;
                    }
                }
            }
        };

        final Thread oddThread = new Thread(oddRunnable, "thread-odd");
        final Thread evenThread = new EvenThread();

        evenThread.start();
        oddThread.start();

        waitFor(evenThread, 2);
        waitFor(oddThread, 1);
        
        System.out.println();
    }

    private static void waitFor(Thread t, int seconds) {
        long now = System.currentTimeMillis();
        while (t.isAlive()) {
            pauseFor(1);
            if (System.currentTimeMillis() - now  > (seconds*1000)) {
                t.interrupt();
                break;
            }
        }
    }

     public static void pauseFor(int seconds) {
        try {
            TimeUnit.SECONDS.sleep(seconds);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return;
        }
     }
}
