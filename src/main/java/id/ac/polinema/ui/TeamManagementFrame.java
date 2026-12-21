package id.ac.polinema.ui;

import id.ac.polinema.model.Member;
import id.ac.polinema.model.Team;
import id.ac.polinema.repository.JdbcMemberRepository;
import id.ac.polinema.repository.JdbcTeamRepository;
import id.ac.polinema.repository.MemberRepository;
import id.ac.polinema.repository.TeamRepository;
import java.awt.BorderLayout;
import java.awt.EventQueue;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableModel;

/**
 * Layar Manajemen Tim & Anggota untuk mengelola kelompok dan anggotanya.
 */
public class TeamManagementFrame extends JFrame {

    private final TeamRepository teamRepository;
    private final MemberRepository memberRepository;
    private final List<Team> displayedTeams = new ArrayList<>();
    private final List<Member> displayedMembers = new ArrayList<>();
    private final Map<Integer, Team> teamById = new HashMap<>();

    private DefaultTableModel teamTableModel, memberTableModel;
    private JTable teamTable, memberTable;
    private JComboBox<Object> teamFilterComboBox;
    private JButton editTeamButton, deleteTeamButton, editMemberButton, deleteMemberButton;

    public TeamManagementFrame() {
        this(new JdbcTeamRepository(), new JdbcMemberRepository());
    }

    public TeamManagementFrame(TeamRepository teamRepository, MemberRepository memberRepository) {
        this.teamRepository = teamRepository;
        this.memberRepository = memberRepository;
        initComponents();
        configureSelectionListeners();
        seedSampleMembersIfEmpty();
        refreshAll();
    }

    private void initComponents() {
        setTitle("FairShare Desk - Manajemen Tim & Anggota");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel rootPanel = new JPanel(new GridLayout(2, 1, 0, 10));
        rootPanel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // Panel atas: Daftar Kelas & Kelompok
        JPanel teamPanel = new JPanel(new BorderLayout(8, 8));
        teamPanel.setBorder(BorderFactory.createTitledBorder("Daftar Kelas & Kelompok"));

        teamTableModel = createReadOnlyTableModel("ID", "Kelas", "Nama Kelompok", "Judul Proyek");
        teamTable = new JTable(teamTableModel);
        teamTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        teamTable.setRowHeight(24);

        JButton addTeamButton = new JButton("Tambah Kelompok");
        editTeamButton = new JButton("Edit Kelompok");
        deleteTeamButton = new JButton("Hapus Kelompok");
        editTeamButton.setEnabled(false);
        deleteTeamButton.setEnabled(false);

        JPanel teamButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        teamButtons.add(addTeamButton);
        teamButtons.add(editTeamButton);
        teamButtons.add(deleteTeamButton);

        teamPanel.add(new JScrollPane(teamTable), BorderLayout.CENTER);
        teamPanel.add(teamButtons, BorderLayout.SOUTH);

        // Panel bawah: Filter & Daftar Anggota Tim
        JPanel memberPanel = new JPanel(new BorderLayout(8, 8));
        memberPanel.setBorder(BorderFactory.createTitledBorder("Daftar Anggota Tim"));

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        teamFilterComboBox = new JComboBox<>();
        filterPanel.add(new JLabel("Filter Kelompok:"));
        filterPanel.add(teamFilterComboBox);

        memberTableModel = createReadOnlyTableModel("NIM", "Nama Anggota", "Role", "Kelompok");
        memberTable = new JTable(memberTableModel);
        memberTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        memberTable.setRowHeight(24);

        JButton addMemberButton = new JButton("Tambah Anggota...");
        editMemberButton = new JButton("Edit Anggota");
        deleteMemberButton = new JButton("Hapus Anggota");
        JButton refreshButton = new JButton("Refresh");
        editMemberButton.setEnabled(false);
        deleteMemberButton.setEnabled(false);

        JPanel memberButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        memberButtons.add(addMemberButton);
        memberButtons.add(editMemberButton);
        memberButtons.add(deleteMemberButton);
        memberButtons.add(refreshButton);

        memberPanel.add(filterPanel, BorderLayout.NORTH);
        memberPanel.add(new JScrollPane(memberTable), BorderLayout.CENTER);
        memberPanel.add(memberButtons, BorderLayout.SOUTH);

        addTeamButton.addActionListener(evt -> addTeam());
        editTeamButton.addActionListener(evt -> editTeam());
        deleteTeamButton.addActionListener(evt -> deleteTeam());
        teamFilterComboBox.addActionListener(evt -> loadMembers());
        addMemberButton.addActionListener(evt -> addMember());
        editMemberButton.addActionListener(evt -> editMember());
        deleteMemberButton.addActionListener(evt -> deleteMember());
        refreshButton.addActionListener(evt -> refreshAll());

        rootPanel.add(teamPanel);
        rootPanel.add(memberPanel);

        setContentPane(rootPanel);
        setSize(820, 560);
        setLocationRelativeTo(null);
    }

    private DefaultTableModel createReadOnlyTableModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private void configureSelectionListeners() {
        teamTable.getSelectionModel().addListSelectionListener(evt -> {
            if (!evt.getValueIsAdjusting()) {
                boolean selected = teamTable.getSelectedRow() >= 0;
                editTeamButton.setEnabled(selected);
                deleteTeamButton.setEnabled(selected);
            }
        });
        memberTable.getSelectionModel().addListSelectionListener(evt -> {
            if (!evt.getValueIsAdjusting()) {
                boolean selected = memberTable.getSelectedRow() >= 0;
                editMemberButton.setEnabled(selected);
                deleteMemberButton.setEnabled(selected);
            }
        });
    }

    private void seedSampleMembersIfEmpty() {
        List<Team> teams = teamRepository.findAll();
        if (!memberRepository.findAll().isEmpty() || teams.isEmpty()) {
            return;
        }
        memberRepository.save(new Member(teams.get(0).getId(), "244107020001", "Rayhan Jofan", "PM"));
        memberRepository.save(new Member(teams.get(0).getId(), "244107020002", "Nadia Putri", "Anggota"));
        if (teams.size() > 1) {
            memberRepository.save(new Member(teams.get(1).getId(), "244107020010", "Sari Dewi", "PM"));
        }
    }

    private void loadTeams() {
        displayedTeams.clear();
        teamById.clear();
        teamTableModel.setRowCount(0);

        DefaultComboBoxModel<Object> filterModel = new DefaultComboBoxModel<>();
        filterModel.addElement("Semua Kelompok");
        for (Team team : teamRepository.findAll()) {
            displayedTeams.add(team);
            teamById.put(team.getId(), team);
            teamTableModel.addRow(new Object[]{team.getId(), team.getClassName(), team.getTeamName(), team.getProjectTitle()});
            filterModel.addElement(team);
        }
        teamFilterComboBox.setModel(filterModel);
        editTeamButton.setEnabled(false);
        deleteTeamButton.setEnabled(false);
    }

    private void loadMembers() {
        Object selected = teamFilterComboBox.getSelectedItem();
        List<Member> members = (selected instanceof Team team)
                ? memberRepository.findByTeamId(team.getId())
                : memberRepository.findAll();

        displayedMembers.clear();
        memberTableModel.setRowCount(0);
        for (Member member : members) {
            displayedMembers.add(member);
            Team team = teamById.get(member.getTeamIdAsInt());
            String teamLabel = (team != null) ? team.toString() : "Kelompok #" + member.getTeamId();
            memberTableModel.addRow(new Object[]{member.getNim(), member.getName(), member.getTeamRole(), teamLabel});
        }
        editMemberButton.setEnabled(false);
        deleteMemberButton.setEnabled(false);
    }

    private void addTeam() {
        JTextField classField = new JTextField(15);
        JTextField nameField = new JTextField(15);
        JTextField projectField = new JTextField(15);
        JPanel form = new JPanel(new GridLayout(3, 2, 6, 6));
        form.add(new JLabel("Kelas:"));          form.add(classField);
        form.add(new JLabel("Nama Kelompok:"));  form.add(nameField);
        form.add(new JLabel("Judul Proyek:"));   form.add(projectField);

        if (JOptionPane.showConfirmDialog(this, form, "Tambah Kelompok", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
            return;
        }
        String className = classField.getText().trim();
        String teamName = nameField.getText().trim();
        String projectTitle = projectField.getText().trim();
        if (className.isEmpty() || teamName.isEmpty() || projectTitle.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Kelas, Nama Kelompok, dan Judul Proyek wajib diisi.", "Input Tidak Valid", JOptionPane.ERROR_MESSAGE);
            return;
        }
        teamRepository.save(new Team(className, teamName, projectTitle));
        refreshAll();
    }

    private void editTeam() {
        // TODO: implementasi update data
        JOptionPane.showMessageDialog(this, "Fitur Edit sedang dalam tahap pengembangan (TODO).");
    }

    private void deleteTeam() {
        int row = teamTable.getSelectedRow();
        if (row < 0 || row >= displayedTeams.size()) {
            return;
        }
        Team team = displayedTeams.get(row);
        if (JOptionPane.showConfirmDialog(this, "Hapus kelompok \"" + team + "\" beserta anggotanya?", "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        memberRepository.deleteByTeamId(team.getId());
        teamRepository.deleteById(team.getId());
        refreshAll();
    }

    private void addMember() {
        if (displayedTeams.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Tambahkan minimal 1 kelompok terlebih dahulu.", "Kelompok Kosong", JOptionPane.ERROR_MESSAGE);
            return;
        }
        AddMemberDialog dialog = new AddMemberDialog(this, memberRepository, displayedTeams);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            loadMembers();
        }
    }

    private void editMember() {
        // TODO: implementasi update data
        JOptionPane.showMessageDialog(this, "Fitur Edit sedang dalam tahap pengembangan (TODO).");
    }

    private void deleteMember() {
        int row = memberTable.getSelectedRow();
        if (row < 0 || row >= displayedMembers.size()) {
            return;
        }
        Member member = displayedMembers.get(row);
        if (JOptionPane.showConfirmDialog(this, "Hapus anggota \"" + member.getName() + "\" (" + member.getNim() + ")?", "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        memberRepository.deleteById(member.getId());
        loadMembers();
    }

    private void refreshAll() {
        loadTeams();
        loadMembers();
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception ignored) {
        }
        EventQueue.invokeLater(() -> new TeamManagementFrame().setVisible(true));
    }
}
