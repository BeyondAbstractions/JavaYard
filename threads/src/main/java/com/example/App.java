package com.example;

import java.util.concurrent.TimeUnit;

/**
 * Hello world!
 *
 */
public class App 
{
    public static void main( String[] args )
    {
        System.out.println( "Hello World!" );
        Thread currenThread = Thread.currentThread();
        // System.out.println(currenThread.getClass().getName());
        System.out.println(currenThread);
        ThreadData.printThreadData(currenThread);

        currenThread.setName("MainGuy");
        currenThread.setPriority(Thread.MAX_PRIORITY);
        ThreadData.printThreadData(currenThread);

        CustomThread customThread = new CustomThread();
        customThread.start();
        // customThread.run();

        Runnable runnable = () -> {
            for (int i=0;i<8;++i) {
                System.out.print(" 2 ");
                try {
                    TimeUnit.MILLISECONDS.sleep(250);
                } catch (InterruptedException ie) {
                    ie.printStackTrace();
                }
            }
        };

        new Thread(runnable).start();

        for (int i=0; i<3;++i) {
            System.out.print(" 0 ");
            try {
                TimeUnit.SECONDS.sleep(1);
            } catch (InterruptedException ie) {
                ie.printStackTrace();
            }
        }
        
        System.out.println();
    }


}
