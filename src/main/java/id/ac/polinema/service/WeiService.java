package id.ac.polinema.service;

import id.ac.polinema.model.ContributionItem;
import id.ac.polinema.model.Member;
import id.ac.polinema.model.Team;
import id.ac.polinema.model.WeiRow;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Menyusun laporan WEI dari log yang TERVERIFIKASI saja, per anggota dan per kategori.
 * Bergantung pada ContributionService dan WorkloadPolicy (constructor injection).
 */
public class WeiService {

    public static final List<String> CATEGORIES = List.of("CODING", "DOCUMENT", "DESIGN");

    private final ContributionService contributionService;
    private final WorkloadPolicy policy;

    public WeiService(ContributionService contributionService) {
        this(contributionService, new ThresholdWorkloadPolicy());
    }

    public WeiService(ContributionService contributionService, WorkloadPolicy policy) {
        this.contributionService = Objects.requireNonNull(contributionService);
        this.policy = Objects.requireNonNull(policy);
    }

    public List<Team> getTeams() {
        return contributionService.getAvailableTeams();
    }

    /** OVERLOADING: laporan semua kelompok. */
    public List<WeiRow> buildReport() {
        List<WeiRow> all = new ArrayList<>();
        for (Team team : getTeams()) {
            all.addAll(buildReport(team));
        }
        return all;
    }

    /** OVERLOADING: laporan satu kelompok berdasarkan id. */
    public List<WeiRow> buildReport(String teamId) {
        for (Team team : getTeams()) {
            if (team.getTeamId().equals(teamId)) {
                return buildReport(team);
            }
        }
        return List.of();
    }

    /** OVERLOADING: laporan satu kelompok. */
    public List<WeiRow> buildReport(Team team) {
        String teamId = team.getTeamId();

        // Daftar anggota = anggota terdaftar di kelompok + nama yang muncul di log terverifikasi.
        Map<String, Map<String, Double>> points = new LinkedHashMap<>();
        Map<String, double[]> hoursAndLogs = new LinkedHashMap<>();
        for (Member member : contributionService.getMembersForTeam(teamId)) {
            if (teamId.equals(member.getTeamId())) {
                register(points, hoursAndLogs, member.getName());
            }
        }

        double teamPoints = 0;
        for (ContributionItem item : contributionService.getAllContributions()) {
            if (!teamId.equals(item.getTeamId()) || !item.isVerified()) {
                continue;
            }
            register(points, hoursAndLogs, item.getMemberName());
            points.get(item.getMemberName()).merge(item.getContributionType(), item.calculatePoints(), Double::sum);
            double[] stats = hoursAndLogs.get(item.getMemberName());
            stats[0] += item.getHoursSpent();
            stats[1] += 1;
            teamPoints += item.calculatePoints();
        }

        List<WeiRow> rows = new ArrayList<>();
        int memberCount = points.size();
        for (Map.Entry<String, Map<String, Double>> entry : points.entrySet()) {
            double memberPoints = entry.getValue().values().stream().mapToDouble(Double::doubleValue).sum();
            double share = teamPoints == 0 ? 0 : memberPoints / teamPoints * 100;
            double[] stats = hoursAndLogs.get(entry.getKey());
            rows.add(new WeiRow(teamId, team.getTeamName(), entry.getKey(), entry.getValue(),
                    stats[0], (int) stats[1], share, policy.classify(share, memberCount)));
        }
        return rows;
    }

    private void register(Map<String, Map<String, Double>> points, Map<String, double[]> stats, String name) {
        points.computeIfAbsent(name, k -> new LinkedHashMap<>());
        stats.computeIfAbsent(name, k -> new double[2]);
    }
}
