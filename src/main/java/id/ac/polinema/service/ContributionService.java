package id.ac.polinema.service;

import id.ac.polinema.model.CodingContribution;
import id.ac.polinema.model.ContributionItem;
import id.ac.polinema.model.DesignContribution;
import id.ac.polinema.model.DocumentContribution;
import id.ac.polinema.model.Member;
import id.ac.polinema.model.Task;
import id.ac.polinema.model.Team;
import id.ac.polinema.repository.ContributionRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Layanan bisnis utama untuk pencatatan, audit, verifikasi, filter, dan statistik kontribusi.
 * Menerapkan Dependency Inversion Principle melalui constructor injection ContributionRepository.
 *
 * @author jopan
 */
public class ContributionService {

    private final ContributionRepository repository;

    public ContributionService(ContributionRepository repository) {
        this.repository = Objects.requireNonNull(repository, "ContributionRepository must not be null");
    }

    public void seedSampleContributionsIfEmpty() {
        if (!repository.findAll().isEmpty()) {
            return;
        }
        repository.save(new CodingContribution(
                "LOG-1001", "TM-01", "TSK-01",
                "Rayhan Jofan", "Integrasi JDBC SQLite & CRUD Repository",
                4.5, "Terverifikasi PM - query aman dengan placeholder", ContributionItem.STATUS_VERIFIED
        ));
        repository.save(new DesignContribution(
                "LOG-1002", "TM-01", "TSK-02",
                "Nadia Putri", "Wireframe Dashboard & Audit Swing",
                3.0, "Layout Nimbus rapi dan konsisten", ContributionItem.STATUS_VERIFIED
        ));
        repository.save(new DocumentContribution(
                "LOG-1003", "TM-01", "TSK-03",
                "Rian Pratama", "Penyusunan Dokumentasi ERD & SRS",
                2.5, "", ContributionItem.STATUS_PENDING
        ));
        repository.save(new CodingContribution(
                "LOG-1004", "TM-02", "TSK-04",
                "Sari Dewi", "Validasi Input Form Dialog Kontribusi",
                3.5, "Perlu melengkapi bukti commit unit test", ContributionItem.STATUS_REJECTED
        ));
    }

    public void recordContribution(ContributionItem item) {
        Objects.requireNonNull(item, "ContributionItem must not be null");
        if (item.getMemberName().isBlank()) {
            throw new IllegalArgumentException("Nama anggota wajib diisi.");
        }
        if (item.getTaskTitle().isBlank()) {
            throw new IllegalArgumentException("Judul task wajib diisi.");
        }
        if (item.getHoursSpent() <= 0 || item.getHoursSpent() > 24) {
            throw new IllegalArgumentException("Durasi kerja harus antara 0 hingga 24 jam.");
        }
        repository.save(item);
    }

    public ContributionItem recordContribution(
            String type,
            String teamId,
            String taskId,
            String memberName,
            String taskTitle,
            double hoursSpent,
            String reviewNote
    ) {
        ContributionItem item = createContributionByType(
                type, null, teamId, taskId, memberName, taskTitle, hoursSpent, reviewNote, ContributionItem.STATUS_PENDING
        );
        recordContribution(item);
        return item;
    }

    public static ContributionItem createContributionByType(
            String type,
            String id,
            String teamId,
            String taskId,
            String memberName,
            String taskTitle,
            double hoursSpent,
            String reviewNote,
            String verificationStatus
    ) {
        String normalizedType = (type == null) ? CodingContribution.TYPE : type.trim().toUpperCase();
        return switch (normalizedType) {
            case DocumentContribution.TYPE -> new DocumentContribution(
                    id, teamId, taskId, memberName, taskTitle, hoursSpent, reviewNote, verificationStatus);
            case DesignContribution.TYPE -> new DesignContribution(
                    id, teamId, taskId, memberName, taskTitle, hoursSpent, reviewNote, verificationStatus);
            case CodingContribution.TYPE -> new CodingContribution(
                    id, teamId, taskId, memberName, taskTitle, hoursSpent, reviewNote, verificationStatus);
            default -> throw new IllegalArgumentException("Tipe kontribusi tidak dikenal: " + type);
        };
    }

    public void verifyContribution(String id, String note) {
        ContributionItem item = requireById(id);
        String finalNote = (note == null || note.isBlank()) ? "Terverifikasi oleh reviewer" : note.trim();
        item.setVerificationStatus(ContributionItem.STATUS_VERIFIED);
        item.setReviewNote(finalNote);
        repository.update(item);
    }

    public void rejectContribution(String id, String note) {
        if (note == null || note.isBlank()) {
            throw new IllegalArgumentException("Catatan review wajib diisi saat menolak kontribusi.");
        }
        ContributionItem item = requireById(id);
        item.setVerificationStatus(ContributionItem.STATUS_REJECTED);
        item.setReviewNote(note.trim());
        repository.update(item);
    }

    public void deleteContribution(String id) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("ID kontribusi tidak boleh kosong.");
        }
        repository.deleteById(id.trim());
    }

    public ContributionItem findById(String id) {
        return repository.findById(id);
    }

    public List<ContributionItem> filterContributions(String status, boolean onlyWithNote) {
        String normalizedFilter = (status == null || status.isBlank()) ? "SEMUA" : status.trim().toUpperCase();
        List<ContributionItem> result = new ArrayList<>();
        for (ContributionItem item : repository.findAll()) {
            if (!matchesStatusFilter(item, normalizedFilter)) {
                continue;
            }
            String note = item.getReviewNote() == null ? "" : item.getReviewNote().trim();
            if (onlyWithNote && note.isEmpty()) {
                continue;
            }
            result.add(item);
        }
        return result;
    }

    private boolean matchesStatusFilter(ContributionItem item, String normalizedFilter) {
        return switch (normalizedFilter) {
            case "SEMUA", "SEMUA STATUS" -> true;
            case "TERVERIFIKASI" -> item.isVerified();
            case "BELUM TERVERIFIKASI" -> !item.isVerified();
            default -> normalizedFilter.equalsIgnoreCase(item.getVerificationStatus());
        };
    }

    public List<ContributionItem> getAllContributions() {
        return repository.findAll();
    }

    public double calculateTotalPoints() {
        double total = 0.0;
        for (ContributionItem item : repository.findAll()) {
            total += item.calculatePoints();
        }
        return total;
    }

    public int countVerified() {
        int count = 0;
        for (ContributionItem item : repository.findAll()) {
            if (item.isVerified()) {
                count++;
            }
        }
        return count;
    }

    private ContributionItem requireById(String id) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("ID kontribusi tidak boleh kosong.");
        }
        ContributionItem item = repository.findById(id.trim());
        if (item == null) {
            throw new IllegalArgumentException("Kontribusi dengan ID '" + id + "' tidak ditemukan.");
        }
        return item;
    }

    /**
     * Data seed tim sementara untuk dropdown sebelum integrasi branch feat/team-management.
     */
    public List<Team> getAvailableTeams() {
        return List.of(
                new Team("TM-01", "TI-2A", "Tim Alpha", "FairShare Desk"),
                new Team("TM-02", "TI-2B", "Tim Beta", "Smart Campus Audit")
        );
    }

    /**
     * Data seed anggota sementara untuk dropdown sebelum integrasi branch feat/team-management.
     */
    public List<Member> getMembersForTeam(String teamId) {
        List<Member> allMembers = List.of(
                new Member("244107020001", "Rayhan Jofan", "TM-01", "PM"),
                new Member("244107020002", "Nadia Putri", "TM-01", "UI/UX Designer"),
                new Member("244107020003", "Rian Pratama", "TM-01", "Backend Dev"),
                new Member("244107020004", "Sari Dewi", "TM-02", "QA & Docs")
        );
        if (teamId == null || teamId.isBlank()) {
            return allMembers;
        }
        List<Member> filtered = new ArrayList<>();
        for (Member member : allMembers) {
            if (teamId.equals(member.getTeamId())) {
                filtered.add(member);
            }
        }
        return filtered.isEmpty() ? allMembers : filtered;
    }

    /**
     * Data seed task sementara untuk dropdown sebelum integrasi branch feat/task-management.
     */
    public List<Task> getTasksForTeam(String teamId) {
        List<Task> allTasks = List.of(
                new Task("TSK-01", "TM-01", "Integrasi JDBC SQLite & CRUD Repository", "CODING", 4.5, "244107020001", "IN_PROGRESS"),
                new Task("TSK-02", "TM-01", "Wireframe Dashboard & Audit Swing", "DESIGN", 3.0, "244107020002", "DONE"),
                new Task("TSK-03", "TM-01", "Penyusunan Dokumentasi ERD & SRS", "DOCUMENT", 2.5, "244107020003", "TODO"),
                new Task("TSK-04", "TM-02", "Validasi Input Form Dialog Kontribusi", "CODING", 3.5, "244107020004", "IN_PROGRESS")
        );
        if (teamId == null || teamId.isBlank()) {
            return allTasks;
        }
        List<Task> filtered = new ArrayList<>();
        for (Task task : allTasks) {
            if (teamId.equals(task.getTeamId())) {
                filtered.add(task);
            }
        }
        return filtered.isEmpty() ? allTasks : filtered;
    }
}
