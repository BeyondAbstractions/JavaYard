package com.example;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

// prefer message to be immutable
// as they are shared across threads
class SimpleMessage {
    private final int data;

    public SimpleMessage() {
        this(0);
    }

    public SimpleMessage(int data) {
        this.data = data;
    }

    public int getData() {
        return data;
    }

    @Override
    public String toString() {
        return Thread.currentThread().getName() + " thread, Message [data=" + data + "]";
    }    

    
}

class ThreadSafeMessageChannel {
    private SimpleMessage message;
    private boolean messageAvailable = false;

    public synchronized void putMessage(final SimpleMessage message)  throws InterruptedException {
        while(this.messageAvailable) {
            this.wait();
        }
        this.message = message;
        this.messageAvailable = true;
        this.notify();
    }

    public synchronized SimpleMessage getMessage() throws InterruptedException {
        while (!this.messageAvailable) {
                this.wait();   
        }
        final SimpleMessage ret = this.message;
        this.messageAvailable = false;
        this.notify();
        return ret;
    }
}

class SimpleProducer extends Thread {
    private ThreadSafeMessageChannel channel;

    SimpleProducer(final ThreadSafeMessageChannel channel) {
        super("producer");
        this.channel = channel;
    }

    @Override
    public void run() {
        int i = 0;
        while (true) {
            try {
                TimeUnit.SECONDS.sleep(1);
                final SimpleMessage outgoing = new SimpleMessage(i++);
                System.out.println("OUTGOING: " + outgoing);
                this.channel.putMessage(outgoing);
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }   
}

class SimpleConsumer extends Thread {
    private ThreadSafeMessageChannel channel;

    SimpleConsumer(final ThreadSafeMessageChannel channel) {
        super("consumer");
        this.channel = channel;
    }

    @Override
    public void run() {
        while (!Thread.currentThread().isInterrupted()) {
            try {
                final SimpleMessage incoming = this.channel.getMessage();
                System.out.println("INCOMING: " + incoming);
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }

    
}

public class SimpleProducerConsumer {
    public static void main(String[] args) throws IOException {
        System.out.println("Press any key to stop.");

        final ThreadSafeMessageChannel channel = new ThreadSafeMessageChannel();
        final Thread producer = new SimpleProducer(channel);
        
        final Thread consumer0 = new SimpleConsumer(channel);
        consumer0.setName("consumer0");

        final Thread consumer1 = new SimpleConsumer(channel);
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
