package com.example;

public class ThreadData {
    public static void printThreadData(Thread thread) {
        System.out.println("--------------------------------------------------------------------------------");
        System.out.println("Thread ID: " + thread.getId());
        System.out.println("Thread Name: " + thread.getName());
        System.out.println("Thread Priority: " + thread.getPriority());
        System.out.println("Thread Group: " + thread.getThreadGroup());
        System.out.println("Thread State: " + thread.getState());
        System.out.println("Thread is alive: " + thread.isAlive());
        System.out.println("Thread is daemon: " + thread.isDaemon());
        System.out.println("--------------------------------------------------------------------------------");
    }
}
