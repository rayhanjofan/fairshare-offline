package id.ac.polinema.service;

import id.ac.polinema.model.WorkloadStatus;

/**
 * Membandingkan porsi anggota dengan porsi adil (100 / jumlah anggota).
 * Porsi di atas dominantFactor x porsi adil = Dominan,
 * di bawah lowFactor x porsi adil = Perlu Perhatian.
 */
public class ThresholdWorkloadPolicy implements WorkloadPolicy {

    public static final double DEFAULT_DOMINANT_FACTOR = 1.5;
    public static final double DEFAULT_LOW_FACTOR = 0.5;

    private final double dominantFactor;
    private final double lowFactor;

    public ThresholdWorkloadPolicy() {
        this(DEFAULT_DOMINANT_FACTOR, DEFAULT_LOW_FACTOR);
    }

    public ThresholdWorkloadPolicy(double dominantFactor, double lowFactor) {
        this.dominantFactor = dominantFactor;
        this.lowFactor = lowFactor;
    }

    @Override
    public WorkloadStatus classify(double sharePercent, int memberCount) {
        double fairShare = 100.0 / Math.max(memberCount, 1);
        if (sharePercent < fairShare * lowFactor) {
            return WorkloadStatus.PERLU_PERHATIAN;
        }
        return sharePercent > fairShare * dominantFactor ? WorkloadStatus.DOMINAN : WorkloadStatus.SEIMBANG;
    }
}
