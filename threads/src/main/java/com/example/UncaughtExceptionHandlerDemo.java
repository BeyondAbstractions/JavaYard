package com.example;

class CustomRunnable implements Runnable {

    @Override
    public void run(){
        Thread.currentThread().setUncaughtExceptionHandler(this::uncaughtException);
        try {
            Thread.currentThread().wait();
        } catch (InterruptedException ie) {
        }
    }

    private void uncaughtException(final Thread t, final Throwable e) {
        System.out.println(Thread.currentThread().getName() + ", =================================================================");
        e.printStackTrace();
        System.out.println("=================================================================");
    }
    
}

class CustomRunnable2 extends CustomRunnable {

    @Override
    public void run() {
         try {
            Thread.currentThread().wait();
        } catch (InterruptedException ie) {

        }
    }
    
}

public class UncaughtExceptionHandlerDemo {
    public static void main(String[] args) throws InterruptedException {
        // new Thread(new CustomRunnable(), "customrunnable").start();
        
        final Thread t2 = new Thread(new CustomRunnable2(), "cusomrunnable2");
        t2.setUncaughtExceptionHandler((t, exc) -> {
            System.out.println(Thread.currentThread().getName() + " tread, had an OOPS incident!");
            throw new RuntimeException(exc);
        });
        t2.start();
        t2.join();
        System.out.println();
    }
}
