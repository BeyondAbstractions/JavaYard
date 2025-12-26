package com.example;

import java.util.concurrent.TimeUnit;

public class CachedData {
    private volatile boolean flag = false;

    public void toggleFlag() {
        this.flag = !this.flag;
    }

    public boolean isReady() {
        return this.flag;
    }

    public static void main(String[] args) {
        final CachedData cachedData = new CachedData();

        final Thread writerThread = new Thread(() -> {
            try {
                TimeUnit.SECONDS.sleep(1);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            cachedData.toggleFlag();
            System.out.println(Thread.currentThread().getName() + " thread flag set to " + cachedData.isReady());
        }, "A.");

        final Thread readerThread = new Thread(() -> {
            while (! cachedData.isReady());
            System.out.println(Thread.currentThread().getName() + " thread flag is " + cachedData.isReady());
        }, "B.");

        writerThread.start();
        readerThread.start();
    }
}
