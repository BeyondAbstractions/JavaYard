package com.example;

import java.util.concurrent.TimeUnit;

public class RunningThreads {
    public static void main(String[] args) {
        Thread currentThread = Thread.currentThread();
        System.out.println(currentThread.getName() + " thread is running");
        pauseFor(1); 
        

        Thread work = new Thread(() -> {
            String threadName = Thread.currentThread().getName();
            System.out.println(threadName + " thread should take 10 dots to run.");
            for (int i=0;i<10;++i) {
                System.out.print(". ");
                try {
                    TimeUnit.MILLISECONDS.sleep(500);
                    // printCurrentThreadState();
                } catch (InterruptedException ie) {
                    System.out.println(threadName + " thread was interrupted!");
                    // printCurrentThreadState();
                    Thread.currentThread().interrupt();
                    return;
                    // ie.printStackTrace();
                }
            }
            System.out.println(threadName + " thread completed successfully!");
        });

       

        // System.out.println(currentThread.getName() + " thread continues");
        // pauseFor(2);
        // work.interrupt();

        // waitFor(work, 2);
        
        Thread threadMonitor = new Thread(() -> {
            waitFor(work, 3);
        }, "thread-monitor");

        System.out.println(work.getName() + " thread is starting.");
        work.start();
        threadMonitor.start();

        Thread installThread = new Thread(() -> {
            for (int i=0;i<3;++i) {
                pauseFor(1);
                System.out.println("Install step: " + i + " completed.");
            }
            
        }, "thread-install");
        
        try {
            work.join();
        } catch (InterruptedException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }

        if (!work.isInterrupted()) {
            installThread.start();
        } else {
            System.out.println(installThread.getName() + " thread could not run as thread " + work.getName() + " is interrupted.");
        }

        System.out.println();
    }

    public static void pauseFor(int seconds) {
        Thread currentThread = Thread.currentThread();
        try {
            System.out.println(currentThread.getName() + " thread is paused for " + seconds + " seconds.");
            TimeUnit.SECONDS.sleep(seconds);
            printCurrentThreadState();
        } catch (InterruptedException e) {
            System.out.println("Thread was interrupted");
            printCurrentThreadState();
        }
    }

    public static void printCurrentThreadState() {
        Thread currentThread = Thread.currentThread();
        System.out.println(currentThread.getName() + " thread state = " + currentThread.getState());
    }

    public static void waitFor(Thread t, long timeoutSeconds) {
        long now = System.currentTimeMillis();
        while (t.isAlive()) {
            pauseFor(1);
            if (System.currentTimeMillis() - now > (timeoutSeconds * 1000)) {
                t.interrupt();
            }
        }
    }
}
