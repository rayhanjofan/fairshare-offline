package id.ac.polinema.model;

/**
 * Status progres task. Urutan yang sah: TODO -> IN_PROGRESS -> DONE.
 */
public enum TaskStatus {
    TODO("To Do"),
    IN_PROGRESS("In Progress"),
    DONE("Done");

    private final String label;

    TaskStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    /** @return status berikutnya, atau null jika sudah DONE. */
    public TaskStatus next() {
        TaskStatus[] all = values();
        return ordinal() + 1 < all.length ? all[ordinal() + 1] : null;
    }

    public boolean isFinal() {
        return next() == null;
    }

    /** Hanya boleh maju satu langkah ke status berikutnya. */
    public boolean canMoveTo(TaskStatus target) {
        return target != null && target == next();
    }

    @Override
    public String toString() {
        return label;
    }
}
