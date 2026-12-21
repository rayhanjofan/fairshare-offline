package id.ac.polinema.repository;

import id.ac.polinema.model.WeiRow;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

/** INTERFACE ekspor laporan WEI. Format baru = implementasi baru (Open/Closed). */
public interface ReportExporter {

    void export(List<WeiRow> rows, Path target) throws IOException;

    String getExtension();
}
