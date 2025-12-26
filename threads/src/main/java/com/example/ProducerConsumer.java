package com.example;

import java.util.Random;
import java.util.concurrent.TimeUnit;

class MessageRepository {
    private String message;
    private boolean hasMessage = false;

    public synchronized String read() {
        while (!this.hasMessage) {
            try {
                this.wait();
            } catch (InterruptedException ie){   
            }
        }
        this.hasMessage = false;
        this.notifyAll();
        return message;
    }

    public synchronized void write(String message) {
        while (this.hasMessage) {
            try {
                this.wait();
            } catch (InterruptedException ie){
            }
        }
        this.hasMessage = true;
        this.message = message;
        this.notifyAll();
    }
}

class MessageWriter implements Runnable {
    private MessageRepository outGoingMessage;
    private final String text = """
            Humpty Dumpty sat on a wall,
            Humpty Dumpty had a great fall,
            All the king's horses and all the king's men,
            Couldn't put Humpty together again.
    """;


    

    public MessageWriter(MessageRepository outGoingMessage) {
        this.outGoingMessage = outGoingMessage;
    }



    @Override
    public void run() {

        Random random = new Random();
        String[] lines = text.split("\n");

        for (int i = 0; i < lines.length; i++) {
            this.outGoingMessage.write(lines[i]);
            try {
                TimeUnit.MILLISECONDS.sleep(random.nextInt(500, 2000));
            } catch (InterruptedException e) {

                throw new RuntimeException(e);
            }
        }
        this.outGoingMessage.write("Finished");
    }
}

class MessageReader implements Runnable {
    private MessageRepository inComingMessage;

    public MessageReader(MessageRepository inComingMessage) {
        this.inComingMessage = inComingMessage;
    }

    @Override
    public void run() {
        Random random = new Random();
        String message;
        do {
            message = this.inComingMessage.read();
            System.out.println(message);
            try {
                TimeUnit.MILLISECONDS.sleep(random.nextInt(500, 2000));
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        } while (!message.equals("Finished"));
    }
}


public class ProducerConsumer {
    public static void main(String[] args) {
        MessageRepository messageRepository = new MessageRepository();
        Thread reader = new Thread(new MessageReader(messageRepository));
        Thread writer = new Thread(new MessageWriter(messageRepository));

        reader.start();
        writer.start();

        try {
            // messageRepository.notifyAll();
            reader.join();
            writer.join();
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        System.out.println();
    }
}
