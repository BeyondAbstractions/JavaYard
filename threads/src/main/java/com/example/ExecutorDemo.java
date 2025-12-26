package com.example;

import java.util.Random;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;


class ColorThreadFactory implements ThreadFactory {

    private String threadName;

    public ColorThreadFactory(final ThreadColor threadColor) {
        this.threadName = threadColor.name();
    }


    @Override
    public Thread newThread(Runnable r) {
        return new Thread(r, this.threadName);
    }
    
}


class CountDown implements Runnable {
    private ThreadColor tc;

    public CountDown(final ThreadColor threadColor) {
        this.tc = threadColor;
    }

    @Override
    public void run() {
        for (int i=20;i>0;i--) {
            System.out.println(this.tc.color() + " " +
                this.tc.name().replace("ANSI_", "") + " " + i
            );
        }
    }
}

class RandomCountDown extends CountDown {
    public RandomCountDown() {
        Random rand = new Random();
        ThreadColor[] tcarr = ThreadColor.values();
        int index = rand.nextInt(0, tcarr.length);
        super(tcarr[index]); 
    }
}

class Sum implements Callable<Integer>, Runnable {
    private int start;
    private int end;
    private int delta;
    private ThreadColor tc;

    public Sum(int start, int end, int delta, ThreadColor tc) {
        this.start = start;
        this.end = end;
        this.delta = delta;
        this.tc = tc;
    }

    public int compute() {
        int sum = 0;
        for (int i=this.start;i<=this.end;i+=this.delta) {
            sum += i;
        }
        return sum;
    }

    @Override
    public Integer call() throws Exception {
        var ret =  Integer.valueOf(this.compute());
        System.out.println(this.tc.color() + Thread.currentThread().getName() + " thread, call sum: " + ret.intValue());
        return ret;
    }

    @Override
    public void run() {
        int s = this.compute();
        System.out.println(this.tc.color() + Thread.currentThread().getName() + " thread, run sum: " + s);
    }
}

public class ExecutorDemo {

    public static void main1(String[] args) throws InterruptedException {
        final Thread blue = new Thread(
            ExecutorDemo::countDown,
            ThreadColor.ANSI_BLUE.name()
        );

        final Thread yellow = new Thread(
            ExecutorDemo::countDown,
            ThreadColor.ANSI_YELLOW.name()
        );

        final Thread red = new Thread(
            ExecutorDemo::countDown,
            ThreadColor.ANSI_RED.name()
        );

        blue.start();
        blue.join();

        yellow.start();
        yellow.join();

        red.start();
        red.join();

    }

    private static void countDown() {
        final String threadName = Thread.currentThread().getName();
        ThreadColor tc = ThreadColor.ANSI_RESET;
        try {
            tc = ThreadColor.valueOf(threadName);
        } catch (IllegalArgumentException ignore) {

        }

        String color = tc.color();
        for (int i=20;i>0;i--) {
            System.out.println(color + " " +
                threadName.replace("ANSI_", "") + " " + i
            );
        }
    }

    public static void main2(String[] args) {
        // final ExecutorService es = Executors.newSingleThreadExecutor();
        ExecutorService es = Executors.newSingleThreadExecutor(new ColorThreadFactory(ThreadColor.ANSI_RED));
        es.submit(ExecutorDemo::countDown);
        es.shutdown();

        

        es = Executors.newSingleThreadExecutor(new ColorThreadFactory(ThreadColor.ANSI_BLUE));
        es.submit(ExecutorDemo::countDown);
        es.shutdown();

        es = Executors.newSingleThreadExecutor(new ColorThreadFactory(ThreadColor.ANSI_YELLOW));
        es.submit(ExecutorDemo::countDown);
        es.shutdown();
    }

    public static void main3(String[] args) {
        final ExecutorService es = Executors.newSingleThreadExecutor();
        es.submit(new CountDown(ThreadColor.ANSI_BLUE));
        es.submit(new CountDown(ThreadColor.ANSI_RED));
        es.submit(new CountDown(ThreadColor.ANSI_YELLOW));
        es.shutdown();
    }

    public static void main4(String[] args) {
        final ExecutorService es = Executors.newFixedThreadPool(8);
        es.submit(new CountDown(ThreadColor.ANSI_BLUE));
        es.submit(new CountDown(ThreadColor.ANSI_RED));
        es.submit(new CountDown(ThreadColor.ANSI_YELLOW));
        es.submit(new CountDown(ThreadColor.ANSI_WHITE));
        es.submit(new CountDown(ThreadColor.ANSI_PURPLE));
        es.submit(new CountDown(ThreadColor.ANSI_CYAN));
        es.shutdown();
    }

    public static void main(String[] args) throws InterruptedException, ExecutionException{
        final ExecutorService es = Executors.newCachedThreadPool();
        // final ExecutorService es = Executors.newSingleThreadExecutor();
        // final ExecutorService es = Executors.newFixedThreadPool(4);
        try {
            es.execute(new Sum(1, 10, 1, ThreadColor.ANSI_RED));
            var redvalue = es.submit((Callable<Integer>) new Sum(1, 10, 1, ThreadColor.ANSI_RED));

            es.execute(new Sum(10, 100, 10, ThreadColor.ANSI_BLUE));
            var blueValue = es.submit((Callable<Integer>) new Sum(10, 100, 10, ThreadColor.ANSI_BLUE));

            es.execute(new Sum(2, 20, 2, ThreadColor.ANSI_GREEN));
            var greenValue = es.submit((Callable<Integer>) new Sum(2, 20, 2, ThreadColor.ANSI_GREEN));

            System.out.println("redValue = " + redvalue.get());
            System.out.println("blueValue = " + blueValue.get());
            System.out.println("greenValue = " + greenValue.get());


            es.execute(new Sum(1, 10, 1, ThreadColor.ANSI_YELLOW));
            es.submit((Callable<Integer>)new Sum(1, 10, 1, ThreadColor.ANSI_YELLOW));


            es.execute(new Sum(10, 100, 10, ThreadColor.ANSI_CYAN));
            es.submit((Callable<Integer>)new Sum(10, 100, 10, ThreadColor.ANSI_CYAN));
            
            es.execute(new Sum(2, 20, 2, ThreadColor.ANSI_PURPLE));
            es.submit((Callable<Integer>)new Sum(2, 20, 2, ThreadColor.ANSI_PURPLE));

            TimeUnit.SECONDS.sleep(1);

            System.out.println(ThreadColor.ANSI_RESET.color() + "Next batch of tasks will be executed!");
            ThreadColor[] tcarr = { ThreadColor.ANSI_RED, ThreadColor.ANSI_BLUE, ThreadColor.ANSI_GREEN, ThreadColor.ANSI_YELLOW, ThreadColor.ANSI_PURPLE, ThreadColor.ANSI_CYAN, ThreadColor.ANSI_BLACK};
            for (ThreadColor tc: tcarr) {
                es.execute(new Sum(3, 30, 3, tc));
            }

        } finally {

            es.shutdown();
        }
    }
}
