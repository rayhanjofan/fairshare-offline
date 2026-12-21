package id.ac.polinema.model;

/** Status beban kerja seorang anggota di dalam kelompoknya. */
public enum WorkloadStatus {
    SEIMBANG("Seimbang"),
    DOMINAN("Dominan"),
    PERLU_PERHATIAN("Perlu Perhatian");

    private final String label;

    WorkloadStatus(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
