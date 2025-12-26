package com.example;

public class InterruptMainThread {
    public static void main(String[] args) {
        Thread.currentThread().interrupt();
        System.out.println("End");
    }
}
