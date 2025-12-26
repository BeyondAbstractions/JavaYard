package com.example;

import java.util.concurrent.TimeUnit;

class StopWatch {

    private TimeUnit timeUnit;

    public StopWatch(final TimeUnit timeUnit) {
        this.timeUnit = timeUnit;
    }

    public void countDown() {
        this.countDown(5);
    }

    public void countDown(int unitCount) {
        final String tname = Thread.currentThread().getName();
        ThreadColor tcolor = ThreadColor.ANSI_RESET;
        try {
            tcolor = ThreadColor.valueOf(tname);
        } catch (IllegalArgumentException _) {

        }
        
        final String color = tcolor.color();
        for (int i=unitCount;i>=1;--i) {
            try {
                this.timeUnit.sleep(1);
            } catch (InterruptedException ie) {
                ie.printStackTrace();
                Thread.currentThread().interrupt();
                return;
            }
            System.out.printf("%s%s Thread: StopWatch i = %d%n", color, tname, i);
        }
    }

    public TimeUnit getTimeUnit() {
        return timeUnit;
    }
    
}

class StopWatchFaulty extends StopWatch {
    private int i = 0;
    public StopWatchFaulty(final TimeUnit timeUnit) {
        super(timeUnit);
    }

    @Override
    public void countDown(int unitCount) {
        final String tname = Thread.currentThread().getName();
        ThreadColor tcolor = ThreadColor.ANSI_RESET;
        try {
            tcolor = ThreadColor.valueOf(tname);
        } catch (IllegalArgumentException _e) {
        }
        
        final String color = tcolor.color();
        for (this.i=unitCount;i>=1;--i) {
            try {
                this.getTimeUnit().sleep(1);
            } catch (InterruptedException ie) {
                ie.printStackTrace();
                Thread.currentThread().interrupt();
                return;
            }
            System.out.printf("%s%s Thread: StopWatchFaulty i = %d%n", color, tname, this.i);
        }
    }    
}

public class RaceConditionStopWatch {
    public static void main(String[] args) {
        // final StopWatch sw = new StopWatch(TimeUnit.SECONDS);
        // logic(sw);

        // final StopWatch faultysw = new StopWatchFaulty(TimeUnit.SECONDS);
        // logic(faultysw, faultysw, faultysw);

        logic(new StopWatchFaulty(TimeUnit.SECONDS), new StopWatchFaulty(TimeUnit.SECONDS), new StopWatchFaulty(TimeUnit.SECONDS));
    }

    public static void logic(final StopWatch sw1, final StopWatch sw2, final StopWatch sw3) {
        new Thread(sw1::countDown, ThreadColor.ANSI_GREEN.name()).start();
        new Thread(()-> {sw2.countDown(7);}, ThreadColor.ANSI_PURPLE.name()).start();
        new Thread(sw3::countDown, ThreadColor.ANSI_RED.name()).start();
    }

}
