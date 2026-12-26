package id.ac.polinema.service;

import id.ac.polinema.model.CodingContribution;
import id.ac.polinema.model.ContributionItem;
import id.ac.polinema.model.DesignContribution;
import id.ac.polinema.model.DocumentContribution;
import id.ac.polinema.model.Member;
import id.ac.polinema.model.Task;
import id.ac.polinema.model.TaskCategory;
import id.ac.polinema.model.TaskStatus;
import id.ac.polinema.model.Team;
import id.ac.polinema.repository.ContributionRepository;
import id.ac.polinema.repository.MemberRepository;
import id.ac.polinema.repository.TaskRepository;
import id.ac.polinema.repository.TeamRepository;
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
    // Opsional: repository modul Tim & Tugas. Jika null, dropdown memakai data fallback bawaan.
    private final TeamRepository teamRepository;
    private final MemberRepository memberRepository;
    private final TaskRepository taskRepository;

    public ContributionService(ContributionRepository repository) {
        this(repository, null, null, null);
    }

    /**
     * Overload konstruktor untuk integrasi penuh: dropdown Tim/Anggota/Task dibaca dari
     * repository milik modul Tim & Tugas sehingga seluruh modul memakai satu sumber data.
     */
    public ContributionService(
            ContributionRepository repository,
            TeamRepository teamRepository,
            MemberRepository memberRepository,
            TaskRepository taskRepository
    ) {
        this.repository = Objects.requireNonNull(repository, "ContributionRepository must not be null");
        this.teamRepository = teamRepository;
        this.memberRepository = memberRepository;
        this.taskRepository = taskRepository;
    }

    private boolean hasAcademicRepositories() {
        return teamRepository != null && memberRepository != null && taskRepository != null;
    }

    /**
     * Mengisi data awal tim, anggota, dan task (hanya bila kosong) agar semua layar punya data
     * yang saling berelasi: Tim -> Anggota -> Task -> Kontribusi -> Laporan WEI.
     */
    public void seedAcademicDataIfEmpty() {
        if (!hasAcademicRepositories()) {
            return;
        }
        List<Team> teams = teamRepository.findAll();
        if (teams.isEmpty()) {
            return;
        }
        Team first = teams.get(0);
        if (memberRepository.findAll().isEmpty()) {
            memberRepository.save(new Member(first.getId(), "244107020001", "Rayhan Jofan", "PM"));
            memberRepository.save(new Member(first.getId(), "244107020002", "Nadia Putri", "Anggota"));
            memberRepository.save(new Member(first.getId(), "244107020003", "Rian Pratama", "Anggota"));
            if (teams.size() > 1) {
                memberRepository.save(new Member(teams.get(1).getId(), "244107020010", "Sari Dewi", "PM"));
            }
        }
        if (taskRepository.findByGroup(first.getTeamId()).isEmpty()) {
            taskRepository.save(new Task(first.getTeamId(), "Integrasi JDBC SQLite & CRUD Repository",
                    TaskCategory.CODING, 4.5, "244107020001"));
            taskRepository.save(new Task(first.getTeamId(), "Wireframe Dashboard & Audit Swing",
                    TaskCategory.DESIGN, 3.0, "244107020002"));
            taskRepository.save(new Task(first.getTeamId(), "Penyusunan Dokumentasi ERD & SRS",
                    TaskCategory.DOCUMENT, 2.5, "244107020003"));
        }
        if (teams.size() > 1 && taskRepository.findByGroup(teams.get(1).getTeamId()).isEmpty()) {
            taskRepository.save(new Task(teams.get(1).getTeamId(), "Validasi Input Form Dialog Kontribusi",
                    TaskCategory.CODING, 3.5, "244107020010"));
        }
    }

    public void seedSampleContributionsIfEmpty() {
        if (!repository.findAll().isEmpty()) {
            return;
        }
        if (hasAcademicRepositories() && seedSampleContributionsFromAcademicData()) {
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

    /** Seed log kontribusi yang merujuk ke tim/task nyata dari modul Tim & Tugas. */
    private boolean seedSampleContributionsFromAcademicData() {
        seedAcademicDataIfEmpty();
        List<Team> teams = teamRepository.findAll();
        if (teams.isEmpty()) {
            return false;
        }
        List<Task> tasks = taskRepository.findByGroup(teams.get(0).getTeamId());
        if (tasks.size() < 3) {
            return false;
        }
        String teamId = teams.get(0).getTeamId();
        Task t1 = tasks.get(0);
        Task t2 = tasks.get(1);
        Task t3 = tasks.get(2);
        repository.save(new CodingContribution("LOG-1001", teamId, String.valueOf(t1.getId()),
                "Rayhan Jofan", t1.getTitle(), 4.5,
                "Terverifikasi PM - query aman dengan placeholder", ContributionItem.STATUS_VERIFIED));
        repository.save(new DesignContribution("LOG-1002", teamId, String.valueOf(t2.getId()),
                "Nadia Putri", t2.getTitle(), 3.0,
                "Layout Nimbus rapi dan konsisten", ContributionItem.STATUS_VERIFIED));
        repository.save(new DocumentContribution("LOG-1003", teamId, String.valueOf(t3.getId()),
                "Rian Pratama", t3.getTitle(), 2.5, "", ContributionItem.STATUS_PENDING));
        if (teams.size() > 1) {
            List<Task> otherTasks = taskRepository.findByGroup(teams.get(1).getTeamId());
            if (!otherTasks.isEmpty()) {
                Task t4 = otherTasks.get(0);
                repository.save(new CodingContribution("LOG-1004", teams.get(1).getTeamId(),
                        String.valueOf(t4.getId()), "Sari Dewi", t4.getTitle(), 3.5,
                        "Perlu melengkapi bukti commit unit test", ContributionItem.STATUS_REJECTED));
            }
        }
        return true;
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
        if (hasAcademicRepositories()) {
            List<Team> real = teamRepository.findAll();
            if (!real.isEmpty()) {
                return real;
            }
        }
        return List.of(
                new Team("TM-01", "TI-2A", "Tim Alpha", "FairShare Desk"),
                new Team("TM-02", "TI-2B", "Tim Beta", "Smart Campus Audit")
        );
    }

    /**
     * Data seed anggota sementara untuk dropdown sebelum integrasi branch feat/team-management.
     */
    public List<Member> getMembersForTeam(String teamId) {
        if (hasAcademicRepositories()) {
            List<Member> real = memberRepository.findAll();
            if (!real.isEmpty()) {
                return filterMembers(real, teamId, false);
            }
        }
        List<Member> allMembers = List.of(
                new Member("244107020001", "Rayhan Jofan", "TM-01", "PM"),
                new Member("244107020002", "Nadia Putri", "TM-01", "UI/UX Designer"),
                new Member("244107020003", "Rian Pratama", "TM-01", "Backend Dev"),
                new Member("244107020004", "Sari Dewi", "TM-02", "QA & Docs")
        );
        return filterMembers(allMembers, teamId, true);
    }

    private List<Member> filterMembers(List<Member> all, String teamId, boolean fallbackToAll) {
        if (teamId == null || teamId.isBlank()) {
            return all;
        }
        List<Member> filtered = new ArrayList<>();
        for (Member member : all) {
            if (teamId.equals(member.getTeamId())) {
                filtered.add(member);
            }
        }
        return filtered.isEmpty() && fallbackToAll ? all : filtered;
    }

    /**
     * Data seed task sementara untuk dropdown sebelum integrasi branch feat/task-management.
     */
    public List<Task> getTasksForTeam(String teamId) {
        if (hasAcademicRepositories()) {
            if (teamId != null && !teamId.isBlank()) {
                return taskRepository.findByGroup(teamId);
            }
            List<Task> all = new ArrayList<>();
            for (Team team : teamRepository.findAll()) {
                all.addAll(taskRepository.findByGroup(team.getTeamId()));
            }
            return all;
        }
        List<Task> allTasks = List.of(
                new Task(1, "TM-01", "Integrasi JDBC SQLite & CRUD Repository", TaskCategory.CODING, 4.5, "244107020001", TaskStatus.IN_PROGRESS),
                new Task(2, "TM-01", "Wireframe Dashboard & Audit Swing", TaskCategory.DESIGN, 3.0, "244107020002", TaskStatus.DONE),
                new Task(3, "TM-01", "Penyusunan Dokumentasi ERD & SRS", TaskCategory.DOCUMENT, 2.5, "244107020003", TaskStatus.TODO),
                new Task(4, "TM-02", "Validasi Input Form Dialog Kontribusi", TaskCategory.CODING, 3.5, "244107020004", TaskStatus.IN_PROGRESS)
        );
        if (teamId == null || teamId.isBlank()) {
            return allTasks;
        }
        List<Task> filtered = new ArrayList<>();
        for (Task task : allTasks) {
            if (teamId.equals(task.getGroupId())) {
                filtered.add(task);
            }
        }
        return filtered.isEmpty() ? allTasks : filtered;
    }
}
