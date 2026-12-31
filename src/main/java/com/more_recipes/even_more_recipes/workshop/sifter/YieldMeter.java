package com.more_recipes.even_more_recipes.workshop.sifter;

/** How many items a Sifter went through and how many nuggets it found over the last minute, in six ten-second buckets. */
final class YieldMeter {

    private static final int BUCKETS = 6, BUCKET_TICKS = 200;
    private final int[] items = new int[BUCKETS], nuggets = new int[BUCKETS];
    private long last;

    private int roll(long time) {
        long now = time / BUCKET_TICKS;
        for (long bucket = Math.max(last + 1, now - BUCKETS + 1); bucket <= now; bucket++) {
            items[(int) (bucket % BUCKETS)] = 0;
            nuggets[(int) (bucket % BUCKETS)] = 0;
        }
        last = now;
        return (int) (now % BUCKETS);
    }

    void add(long time, int found) {
        int bucket = roll(time);
        items[bucket]++;
        nuggets[bucket] += found;
    }

    int items(long time) {
        roll(time);
        return sum(items);
    }

    int nuggets(long time) {
        roll(time);
        return sum(nuggets);
    }

    private static int sum(int[] values) {
        int sum = 0;
        for (int value : values)
            sum += value;
        return sum;
    }
}
