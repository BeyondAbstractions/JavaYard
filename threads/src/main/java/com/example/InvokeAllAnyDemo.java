package com.example;

import java.util.List;
import java.util.Random;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorCompletionService;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

class EndPoint implements Callable<String> {
    private final Random random;
    private final String url;

    public EndPoint(final String url) {
        this.random = new Random();
        this.url = url;
    }

    @Override
    public String call() throws Exception {
        int delay = this.random.nextInt(1, 10);
        System.out.println(Thread.currentThread().getName() + " thread url= " + this.url + ", delay= " + delay + " seconds");
        TimeUnit.SECONDS.sleep(delay);
        return this.url;
    }
    
}

public class InvokeAllAnyDemo {
    public static void invokeAny(String[] args) throws InterruptedException, ExecutionException {
        final List<Callable<String>> endpoints = List.of(
            new EndPoint("http://proxy1.com"),
            new EndPoint("http://proxy2.com"),
            new EndPoint("http://proxy3.com")
        );
        final ExecutorService es = Executors.newCachedThreadPool();
        try {
            final String ret = es.invokeAny(endpoints);
            System.out.println("endpoint= " + ret + " took least time");
        } finally {
            es.shutdown();
        }
    }

    public static void invokeAll(String[] args) throws InterruptedException, ExecutionException {
        final List<Callable<String>> endpoints = List.of(
            new EndPoint("http://proxy1.com"),
            new EndPoint("http://proxy2.com"),
            new EndPoint("http://proxy3.com")
        );

        final ExecutorService es = Executors.newCachedThreadPool();
        try {
            final List<Future<String>> ret = es.invokeAll(endpoints);
            for (var future: ret) {
                System.out.println("endpoint= " + future.get() + " done");
            }
        } finally {
            es.shutdown();
        }
    }

    public static void invokeAllCompletionService(String[] args) throws InterruptedException, ExecutionException {
        final List<Callable<String>> endpoints = List.of(
            new EndPoint("http://proxy1.com"),
            new EndPoint("http://proxy2.com"),
            new EndPoint("http://proxy3.com")
        );

        final ExecutorService es = Executors.newCachedThreadPool();
        final ExecutorCompletionService<String> ecs = new ExecutorCompletionService<String>(es); 
        try {
            endpoints.stream().forEach((callable) -> {
                ecs.submit(callable);
            });
            for (int i=0;i<endpoints.size();++i) {
                final Future<String> future = ecs.take();
                System.out.println("endpoint= " + future.get() + " done");
            }
        } finally {
            es.shutdown();
        }
    }


    public static void main(String[] args) throws InterruptedException, ExecutionException {
        // invokeAll(args);   
        invokeAllCompletionService(args);
    }
}
