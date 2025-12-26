package com.example;

import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorCompletionService;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

class Order {
    final int quantity;

    public Order(int quantity) {
        this.quantity = quantity;
    }

    public int getQuantity() {
        return quantity;
    }

    @Override
    public String toString() {
        return  Thread.currentThread().getName() + " thread, Order [quantity=" + quantity + "]";
    }

    
}

class Factory {
    private final List<Order> orders = new LinkedList<>();
    private final int maxOrders;
    
    public Factory() {
        this(10);
    }
    
    public Factory(int maxOrders) {
        this.maxOrders = maxOrders;
    }

    public void recieveOrder(final Order order) {
        synchronized (this.orders) {
            while (this.orders.size() >= this.maxOrders) {
                try {
                    this.orders.wait();
                } catch (InterruptedException ie) {

                }
            }

            this.orders.add(order);
            this.orders.notifyAll();
        }
    }

    public Optional<Order> fulfillOrder() {
        synchronized (this.orders) {
            while (this.orders.isEmpty()) {
                try {
                    this.orders.wait();
                } catch (InterruptedException ie) {

                }
            }

            Order order = this.orders.remove(0);
            this.orders.notifyAll();
            return Optional.of(order);
        }
    }

}

class Producer implements Runnable {

    final Factory factory;
    final String name;

    public Producer(Factory factory) {
        this(factory, "producer-default");
    }

    

    public Producer(Factory factory, String name) {
        this.factory = factory;
        this.name = name;
    }



    @Override
    public void run() {     
        int i = 0;
        while (true) {
            try {
                // TimeUnit.SECONDS.sleep(1);
                TimeUnit.MILLISECONDS.sleep(250);
                this.factory.recieveOrder(new Order(i++));
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
                return;
            }
        }   
    }
    
}

class Consumer implements Runnable {

    final Factory factory;
    final int consume;
    final String name;

    public Consumer(Factory factory) {
        this(factory, 5, "consumer-default");
    }

    public Consumer(Factory factory, final String name) {
        this(factory, 5, "name");
    }


    public Consumer(Factory factory, int consume, final String name) {
        this.factory = factory;
        this.consume = consume;
        this.name = name;
    }

    @Override
    public void run() {
        int i = 0;
        while (i<this.consume) {
            final Order order = this.factory.fulfillOrder().get();
            System.out.println(this.name + " got fullfilled with " + order);
            i++;
        }
    }
}

public class OrderFactory {
    public static void manualTheadManagement(String[] args) {
        Factory factory = new Factory();
        Thread producer = new Thread(new Producer(factory), "Producer");
        Thread consumer0 = new Thread(new Consumer(factory), "Consumer-0");
        Thread consumer1 = new Thread(new Consumer(factory), "Consumer-1");

        producer.start();
        consumer0.start();
        consumer1.start();

        try {
            consumer0.join();
            consumer1.join();
        } catch (InterruptedException ie) {

        }

        producer.interrupt();
        try {
            producer.join();
        } catch (InterruptedException ie){

        }
        
        System.out.println();
    }

    public static void executorService(String[] args) throws InterruptedException, ExecutionException {
        final Factory factory = new Factory();
        final ExecutorService es = Executors.newCachedThreadPool();
        final ExecutorCompletionService<Object> ecs = new ExecutorCompletionService<>(es);
        try {
            final Future<?> producer = ecs.submit(new Producer(factory), new Object());
            final Future<?> consumer0 = ecs.submit(new Consumer(factory, 8, "consumer-0"), new Object());
            final Future<?> consumer1 = ecs.submit(new Consumer(factory, 7, "consumer-1"), new Object());
            System.out.println("consumerX = " + ecs.take().get());
            System.out.println("consumerY = " + ecs.take().get());
            producer.cancel(true);
        } finally {
            es.shutdown();
        }
    }

    public static void main(String[] args) throws InterruptedException, ExecutionException {
        executorService(args);
    }
}
