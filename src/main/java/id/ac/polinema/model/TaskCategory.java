package id.ac.polinema.model;

/**
 * Kategori pekerjaan sebuah task.
 */
public enum TaskCategory {
    CODING("Coding"),
    DOCUMENT("Document"),
    DESIGN("Design");

    private final String label;

    TaskCategory(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    @Override
    public String toString() {
        return label;
    }
}
