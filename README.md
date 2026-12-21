# FairShare Desk (`fairshare-offline`) 

Aplikasi desktop **FairShare Desk** untuk pemantauan, pencatatan, dan audit kontribusi tim secara offline. Proyek ini dibangun dengan **Java 24**, **Maven**, **Java Swing / NetBeans Matisse**, dan penyimpanan lokal **SQLite** menggunakan arsitektur **SOLID** (**Model – Repository – Service – UI**).

## Teknologi & Arsitektur

- **Bahasa & Build:** Java 24 (`maven.compiler.release=24`), Apache Maven
- **UI:** Java Swing & NetBeans Matisse
- **Persistensi:** SQLite (`sqlite-jdbc:3.45.1.0`) & Apache Commons DbUtils (`commons-dbutils:1.8.1`)
- **Struktur Paket:**
  - `id.ac.polinema.model` — entitas domain (`ContributionItem`, `CodingContribution`, `Reviewable`, `User`)
  - `id.ac.polinema.repository` — kontrak dan implementasi penyimpanan (`ContributionRepository`, `InMemoryContributionRepository`, `JdbcContributionRepository`, `UserRepository`, `JdbcUserRepository`)
  - `id.ac.polinema` — service & utilitas (`FairShareService`, `PasswordHasher`, `FairshareOffline`)
  - `id.ac.polinema.ui` — layar Swing/Matisse (`LoginFrame`, `ContributionAuditFrame`, `AddContributionDialog`, `ContributionFormFrame`, `FilterPanelByCodeExample`)

## Cara Clone & Setup di NetBeans

1. Clone repositori:
   ```bash
   git clone https://github.com/rayhanjofan/fairshare-offline.git
   cd fairshare-offline
   ```
2. Buka di **Apache NetBeans**: `File > Open Project...` lalu pilih folder `fairshare-offline`.
3. Pastikan JDK 24 aktif di project properties, lalu lakukan `Clean and Build` atau jalankan lewat terminal:
   ```bash
   mvn -q compile exec:java
   ```
4. **Aturan Git Tim (Wajib):**
   - **Jangan push langsung ke `main`.**
   - Selalu buat branch baru dari `main` sesuai fitur masing-masing (`git checkout -b feat/...`), lalu ajukan **Pull Request (PR)** ke `main` setelah fitur selesai dan teruji.

## Pembagian Tugas Tim (4 Anggota)

| Anggota | Branch | Tanggung Jawab / Layar |
| :--- | :--- | :--- |
| **Jofan (PM)** | `feat/dashboard-audit` | `DashboardFrame`, integrasi `ContributionAuditFrame` & `AddContributionDialog` |
| **Anggota 2** | `feat/team-management` | `TeamManagementFrame`, `AddMemberDialog` |
| **Anggota 3** | `feat/task-management` | `TaskManagementFrame`, `AddTaskDialog` |
| **Anggota 4** | `feat/login-wei-report` | `LoginFrame`, `WeiReportFrame` |

## Standar Desain UI (Java Swing Standar / Nimbus)

Gunakan tampilan **standar Java Swing (Nimbus / default NetBeans Matisse)** yang bersih, sederhana, dan konsisten dengan `ContributionAuditFrame` serta `ContributionFormFrame`:
- Latar belakang netral/terang standar Swing (tanpa custom warna neon gelap yang mencolok).
- Pengelompokan panel menggunakan `BorderFactory.createTitledBorder(...)` dan tata letak rapi (`BorderLayout`, `GridLayout`, `FlowLayout`, atau NetBeans Matisse `GroupLayout`).
- Komponen standar (`JButton`, `JLabel`, `JTable`, `JComboBox`, `JCheckBox`, `JTextField`) dengan label yang jelas dan tidak terpotong.

## Aturan Wajib Tiap Layar

Setiap layar yang dibuat oleh anggota tim wajib memenuhi ketentuan berikut:
1. Memiliki komponen pilihan (`JComboBox`, `JRadioButton`, atau `JCheckBox`) sesuai kebutuhan data.
2. Menggunakan `JTable` dengan `ListSelectionListener` apabila terdapat tombol aksi pada baris terpilih (tombol aksi nonaktif sebelum baris dipilih).
3. Menerapkan validasi input menggunakan `JOptionPane.showMessageDialog(...)` diikuti `return;` agar data tidak sah tidak diproses.
4. Menyertakan minimal **1 screenshot** untuk setiap layar yang selesai dibuat sebagai bukti pengujian di Pull Request.
