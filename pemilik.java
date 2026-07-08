import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

class Pemilik {
    static Scanner input = new Scanner(System.in);
    static Connection conn = Koneksi.getKoneksi();

    public static void main(String[] args) {
        if (conn == null) {
            System.out.println("Koneksi database gagal.");
            return;
        }
        login();
    }

    static void login() {
        System.out.println("==============================");
        System.out.println("       LOGIN PEMILIK");
        System.out.println("==============================");
        System.out.print("Username : ");
        String user = input.nextLine();
        System.out.print("Password : ");
        String pass = input.nextLine();

        try {
            String sql = "SELECT * FROM users WHERE username=? AND password=? AND role='Pemilik'";
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setString(1, user);
            pst.setString(2, pass);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                System.out.println("\nLogin Berhasil");
                dashboard();
            } else {
                System.out.println("Username/Password salah atau bukan Pemilik.\n");
                login();
            }
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    static void dashboard() {
        int pilih;
        do {
            System.out.println("\n==============================");
            System.out.println("     DASHBOARD PEMILIK");
            System.out.println("==============================");
            System.out.println("1. Laporan Harian (Transaksi)");
            System.out.println("2. Laporan Pengeluaran");
            System.out.println("3. Laporan Keuntungan");
            System.out.println("4. Lihat Stok Bahan Baku");
            System.out.println("5. Logout");
            System.out.print("Pilih : ");
            pilih = input.nextInt();
            input.nextLine();

            switch (pilih) {
                case 1: laporanHarian(); break;
                case 2: laporanPengeluaran(); break;
                case 3: laporanKeuntungan(); break;
                case 4: lihatStok(); break;
                case 5: System.out.println("Logout..."); System.exit(0);
                default: System.out.println("Menu tidak tersedia.");
            }
        } while (true);
    }

    static void laporanHarian() {
        System.out.println("\n===== LAPORAN TRANSAKSI =====");
        int total = 0;
        try {
            ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM transaksi");
            while (rs.next()) {
                System.out.println("Tanggal   : " + rs.getString("tanggal"));
                System.out.println("Pembeli   : " + rs.getString("nama_pembeli"));
                System.out.println("Pemasukan : Rp " + rs.getInt("total_bayar"));
                System.out.println("------------------------------");
                total += rs.getInt("total_bayar");
            }
            System.out.println("TOTAL PEMASUKAN : Rp " + total);
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    static void laporanPengeluaran() {
        System.out.println("\n===== LAPORAN PENGELUARAN =====");
        int total = 0;
        try {
            ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM pengeluaran");
            while (rs.next()) {
                System.out.println("Tanggal     : " + rs.getString("tanggal"));
                System.out.println("Keterangan  : " + rs.getString("keterangan"));
                System.out.println("Pengeluaran : Rp " + rs.getInt("jumlah_pengeluaran"));
                System.out.println("------------------------------");
                total += rs.getInt("jumlah_pengeluaran");
            }
            System.out.println("TOTAL PENGELUARAN : Rp " + total);
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    static void laporanKeuntungan() {
        int pemasukan = 0;
        int pengeluaran = 0;

        try {
            ResultSet rsIn = conn.createStatement().executeQuery("SELECT SUM(total_bayar) as total FROM transaksi");
            if (rsIn.next()) pemasukan = rsIn.getInt("total");

            ResultSet rsOut = conn.createStatement().executeQuery("SELECT SUM(jumlah_pengeluaran) as total FROM pengeluaran");
            if (rsOut.next()) pengeluaran = rsOut.getInt("total");

            int keuntungan = pemasukan - pengeluaran;

            System.out.println("\n===== LAPORAN KEUNTUNGAN =====");
            System.out.println("Total Pemasukan   : Rp " + pemasukan);
            System.out.println("Total Pengeluaran : Rp " + pengeluaran);
            System.out.println("------------------------------");
            if (keuntungan >= 0) {
                System.out.println("Keuntungan Bersih : Rp " + keuntungan);
            } else {
                System.out.println("Rugi Bersih       : Rp " + Math.abs(keuntungan));
            }
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    static void lihatStok() {
        System.out.println("\n===== STOK BAHAN BAKU =====");
        try {
            ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM bahan_baku");
            while (rs.next()) {
                System.out.println(rs.getString("nama") + " : " + rs.getInt("stok"));
            }
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
