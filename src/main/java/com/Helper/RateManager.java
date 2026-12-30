package com.Helper;

class Current {

    long timeElapsed;
    long bytes;

    Current(long timeElapsed,long bytes) {
        this.timeElapsed = timeElapsed;
        this.bytes = bytes;
    }

    

}

public class RateManager {
     private static final long NANOS_PER_SECOND = 1_000_000_000L;
     private final int WINDOW_SIZE;
     private final long referenceTime;

    private final Current[] bucketArray;

    public RateManager(
        int size,
        long referenceTime
    ) {

        if (size < 0) throw new Error("window size should be positive");

        WINDOW_SIZE = size;
        bucketArray = new Current[WINDOW_SIZE];
        this.referenceTime = referenceTime;

    }

    public synchronized double getSpeed(
        
    ) {

        long currentTime = (System.nanoTime() - referenceTime) / NANOS_PER_SECOND;

        double average = 0;


        for (int i = 0;i < WINDOW_SIZE;i++) {

            if (bucketArray[i] != null) {

                long diff = (currentTime - bucketArray[i].timeElapsed);

                if (diff < WINDOW_SIZE) {
                    average += bucketArray[i].bytes;
                }

            }


        }

        if (currentTime < WINDOW_SIZE) return average / currentTime;

        return average / WINDOW_SIZE;

    }

    public synchronized void write(
        long bytes
    ) {

        long currentTime = (System.nanoTime() - referenceTime) / NANOS_PER_SECOND;

        int bucketIndex = (int) currentTime % WINDOW_SIZE;

        if (bucketArray[bucketIndex] == null) {

            bucketArray[bucketIndex] = new Current(currentTime,bytes);

        }else {

            if (currentTime == bucketArray[bucketIndex].timeElapsed) {
                bucketArray[bucketIndex].bytes += bytes;
            }else {
                bucketArray[bucketIndex] = new Current(currentTime,bytes);
            }

        }


    }
    
}
