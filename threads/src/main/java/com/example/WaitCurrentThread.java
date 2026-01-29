package com.example;

public class WaitCurrentThread {
    public static void main(String[] args) throws InterruptedException {
        synchronized (WaitCurrentThread.class) {
            System.out.println("About to wait on this class: " + WaitCurrentThread.class);

            WaitCurrentThread.class.wait(); // wait on the class object
        }
        System.out.println("Done!");
    }
}
