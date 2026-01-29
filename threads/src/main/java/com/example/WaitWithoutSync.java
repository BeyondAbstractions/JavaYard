package com.example;

public class WaitWithoutSync {

    private void method() throws InterruptedException {
        this.wait();
    }

    public static void main(String[] args) throws InterruptedException {
        final WaitWithoutSync wws = new WaitWithoutSync();
        wws.method();
    }
}
