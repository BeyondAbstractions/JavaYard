package com.example;

import java.io.IOException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

class LockMessage {
    private final int data;

    public LockMessage(int data) {
        this.data = data;
    }

    public int getData() {
        return data;
    }

    @Override
    public String toString() {
        return Thread.currentThread().getName() + " thread, LockMessage [data=" + data + "]";
    }
}

class LockChannel {
    private LockMessage message;
    private boolean available = false;
    private Lock lock = new ReentrantLock();

    public void put(final LockMessage message) throws InterruptedException {
        while (true) {
            try {
                this.lock.lockInterruptibly();
                if (!this.available) {
                    this.message = message;
                    this.available = true;
                    break;
                } 
            } finally {
                this.lock.unlock();
            }
        }
    }

    public LockMessage get() throws InterruptedException {
       
        while (true) {
            this.lock.lockInterruptibly();
            try {    
                if (this.available) {
                    this.available = false;
                    return this.message;
                } 
            } finally {
                this.lock.unlock();
            }
        }
        
    }
}

class LockProducer implements Runnable {
    private final LockChannel channel;

    public LockProducer(LockChannel channel) {
        this.channel = channel;
    }

    @Override
    public void run() {
        int i = 0;
        while (true) {
            try {
                TimeUnit.SECONDS.sleep(1);
                final LockMessage outgoing = new LockMessage(i++);
                System.out.println("OUTGOING: " + outgoing);
                this.channel.put(outgoing);
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }
    
}

class LockConsumer implements Runnable {
    private final LockChannel channel;

    public LockConsumer(LockChannel channel) {
        this.channel = channel;
    }

    @Override
    public void run() {
        while (!Thread.currentThread().isInterrupted()) {
            try {
                final LockMessage incoming = this.channel.get();
                System.out.println("INCOMING: " + incoming);
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }
    
}

public class LockDemo {
    public static void main(String[] args) throws IOException {
        System.out.println("Press any key to stop.");

        final LockChannel channel = new LockChannel();
        final Thread producer = new Thread(new LockProducer(channel), "producer");
        
        final Thread consumer0 = new Thread(new LockConsumer(channel));
        consumer0.setName("consumer0");

        final Thread consumer1 = new Thread(new LockConsumer(channel));
        consumer1.setName("consumer1");

        producer.start();
        consumer0.start();
        consumer1.start();

        System.in.read();

        producer.interrupt();
        consumer0.interrupt();
        consumer1.interrupt();

        try {
            producer.join();
            consumer0.join();
            consumer1.join();
        } catch (InterruptedException ie) {

        }

        System.out.println();
    }
}
