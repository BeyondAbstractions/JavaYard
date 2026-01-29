package com.example;

import java.util.concurrent.Executor;

class DirectExecutor implements Executor {
  public void execute(Runnable r) {
    r.run();
  }
}

public class NotifyWithoutSync implements Runnable{

    
    @Override
    public void run() {
        this.notify();
    }

    public static void main2(String[] args) {
        Runnable runnable = new NotifyWithoutSync();
        runnable.run(); 
    }

    public static void main(String[] args) {
        Executor executor = new DirectExecutor();
        executor.execute(new NotifyWithoutSync());  // will not work as expected
    }
}
