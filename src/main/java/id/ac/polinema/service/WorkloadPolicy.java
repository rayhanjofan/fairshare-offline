package id.ac.polinema.service;

import id.ac.polinema.model.WorkloadStatus;

/** INTERFACE aturan penentu status beban kerja (bisa diganti tanpa mengubah WeiService). */
public interface WorkloadPolicy {

    WorkloadStatus classify(double sharePercent, int memberCount);
}
