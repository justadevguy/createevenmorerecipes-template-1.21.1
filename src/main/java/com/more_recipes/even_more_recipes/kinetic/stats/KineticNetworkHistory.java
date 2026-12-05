package com.more_recipes.even_more_recipes.kinetic.stats;

/**
 * A ring buffer of the last {@value #SIZE} network samples (capacity and stress, in SU), oldest overwritten first.
 * A caller adds one sample per period (the Kinetic Monitor: every 20 ticks, so 120 samples are two minutes) and asks
 * for usage statistics over the newest samples.
 */
public class KineticNetworkHistory {

    public static final int SIZE = 120;

    /** Usage (stress over capacity) over a window: lowest, mean and highest. Infinite usage is capped at 10 (1000%). */
    public record UsageSummary(int samples, float min, float avg, float max) {
        public static final UsageSummary NONE = new UsageSummary(0, 0, 0, 0);
    }

    private static final float USAGE_CAP = 10f;

    private final float[] capacity = new float[SIZE];
    private final float[] stress = new float[SIZE];
    private int next;
    private int count;

    public void add(float capacity, float stress) {
        this.capacity[next] = capacity;
        this.stress[next] = stress;
        next = (next + 1) % SIZE;
        count = Math.min(count + 1, SIZE);
    }

    public int size() {
        return count;
    }

    /** Capacity of the sample {@code age} periods ago (0 = newest). */
    public float capacity(int age) {
        return capacity[index(age)];
    }

    /** Stress of the sample {@code age} periods ago (0 = newest). */
    public float stress(int age) {
        return stress[index(age)];
    }

    private int index(int age) {
        if (age < 0 || age >= count)
            throw new IndexOutOfBoundsException(age);
        return Math.floorMod(next - 1 - age, SIZE);
    }

    public void clear() {
        next = 0;
        count = 0;
    }

    /** Usage statistics over the newest {@code window} samples. */
    public UsageSummary usage(int window) {
        int n = Math.min(window, count);
        if (n == 0)
            return UsageSummary.NONE;
        float min = Float.MAX_VALUE, max = 0, sum = 0;
        for (int age = 0; age < n; age++) {
            float usage = Math.min(USAGE_CAP, KineticNetworkStats.usage(capacity(age), stress(age)));
            min = Math.min(min, usage);
            max = Math.max(max, usage);
            sum += usage;
        }
        return new UsageSummary(n, min, sum / n, max);
    }
}
