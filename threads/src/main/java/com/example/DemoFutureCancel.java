package com.example;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

class NullTask implements Callable<Void> {
    @Override
    public Void call() {
        System.out.println(this + " is running on thread " + Thread.currentThread().getName());
        synchronized(this) {
            while (true) {
                try {
                    System.out.println(Thread.currentThread().getName() + " thread is waiting!");
                    this.wait();
                } catch (InterruptedException ie) {
                    System.out.println(Thread.currentThread().getName() + " thread is interrupted!");
                    Thread.currentThread().isInterrupted();
                    return null;
                }
            }
        }
    }


}

public class DemoFutureCancel {
    
    public static void main(String[] args) throws InterruptedException{
        final ExecutorService es = Executors.newSingleThreadExecutor();
        try {
            Future<?> future = es.submit(new NullTask());
            TimeUnit.SECONDS.sleep(2);
            future.cancel(true);
            TimeUnit.SECONDS.sleep(2);
            System.out.println();
        } finally {
            es.shutdown();
        }
        
    }
}
