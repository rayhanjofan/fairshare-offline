package id.ac.polinema.repository;

import id.ac.polinema.model.WeiRow;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * KELAS ABSTRAK (template method): kerangka ekspor ada di sini,
 * subclass hanya menentukan bentuk header dan baris.
 */
public abstract class AbstractReportExporter implements ReportExporter {

    protected abstract String header();

    protected abstract String formatRow(WeiRow row);

    @Override
    public final void export(List<WeiRow> rows, Path target) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add(header());
        for (WeiRow row : rows) {
            lines.add(formatRow(row));
        }
        Files.write(target, lines, StandardCharsets.UTF_8);
    }
}
