package com.example;

import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;

class NamedRunnable implements Runnable {
    private final String name;
    private final Runnable runnable;

    public NamedRunnable(String name, Runnable runnable) {
        this.name = name;
        this.runnable = runnable;
    }

    @Override
    public void run() {
        try {
            System.out.println("Runnable: " + name + " is running on thread: " + Thread.currentThread().getName());
            runnable.run();
        } finally {
            System.out.println("Runnable: " + name + " finished on thread: " + Thread.currentThread().getName());
        }
    }
}

public class DeadLock {
    public static void main(String[] args) throws InterruptedException {
        Object resource1 = new Object();
        Object resource2 = new Object();

        ExecutorService executor = Executors.newFixedThreadPool(4);

        List<Callable<Object>> callables = List.of(
                Executors.callable(new NamedRunnable("R1", new Runnable() {
                    @Override
                    public void run() {
                        synchronized (resource1) {
                            System.out.println("R1: locked resource 1");
                            try {
                                TimeUnit.SECONDS.sleep(1);
                            } catch (InterruptedException e) {
                            }
                            synchronized (resource2) {
                                System.out.println("R1: locked resource 2");
                            }
                            synchronized (this) {
                                try {
                                    System.out.println("R1: waiting to be interrupted");
                                    this.wait();
                                } catch (InterruptedException _) {
                                    System.out.println("R1: interrupted");
                                    Thread.currentThread().interrupt();
                                }
                            }

                        }
                    }
                })),

                Executors.callable(new NamedRunnable("R2", new Runnable() {
                    @Override
                    public void run() {
                        synchronized (resource2) {
                            System.out.println("R2: locked resource 2");
                            try {
                                TimeUnit.SECONDS.sleep(1);
                            } catch (InterruptedException e) {
                            }
                        }
                        synchronized (this) {
                            try {
                                System.out.println("R2: waiting to be interrupted");
                                this.wait();
                            } catch (InterruptedException _) {
                                System.out.println("R2: interrupted");
                                Thread.currentThread().interrupt();
                            }
                        }
                    }
                })));

        List<Future<Object>> futures = new ArrayList<>();
        callables.stream().forEach((c) -> {
            System.out.println(c);
            futures.add(executor.submit(c));
        });

        futures.stream().forEach(new Consumer<Future<Object>>() {

            @Override
            public void accept(Future<Object> f) {
                System.out.println("Before shutdown, Future state: " + f.state());
            }

        });

        try (Scanner sc = new Scanner(System.in)) {
            System.out.println("Press enter to exit!");
            sc.nextLine();
        } finally {
            executor.shutdownNow();
        }

        futures.stream().forEach(new Consumer<Future<Object>>() {

            @Override
            public void accept(Future<Object> f) {
                System.out.println("After shutdown, Future state: " + f.state());
            }

        });

    }

}
