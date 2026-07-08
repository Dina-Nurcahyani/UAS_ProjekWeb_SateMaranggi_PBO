import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Scanner;

class Pesanan {
    String namaMenu;
    int harga;
    int jumlah;
    int subtotal;

    Pesanan(String namaMenu, int harga, int jumlah) {
        this.namaMenu = namaMenu;
        this.harga = harga;
        this.jumlah = jumlah;
        this.subtotal = harga * jumlah;
    }
}

class Kasir {
    static Scanner input = new Scanner(System.in);
    static Connection conn = Koneksi.getKoneksi();
    static ArrayList<Pesanan> daftarPesanan = new ArrayList<>();

    public static void main(String[] args) {
        if (conn == null) {
            System.out.println("Koneksi database gagal.");
            return;
        }
        login();
    }

    static void login() {
        System.out.println("==============================");
        System.out.println(" LOGIN KASIR");
        System.out.println("==============================");
        System.out.print("Username : ");
        String user = input.nextLine();
        System.out.print("Password : ");
        String pass = input.nextLine();

        try {
            String sql = "SELECT * FROM users WHERE username=? AND password=? AND role='Kasir'";
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setString(1, user);
            pst.setString(2, pass);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                System.out.println("\nLogin Berhasil");
                dashboard();
            } else {
                System.out.println("Login Gagal. Username/Password salah atau bukan Kasir.");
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
            System.out.println(" DASHBOARD KASIR");
            System.out.println("==============================");
            System.out.println("1. Transaksi Baru");
            System.out.println("2. Logout");
            System.out.print("Pilih : ");
            pilih = input.nextInt();
            input.nextLine();

            switch (pilih) {
                case 1: transaksi(); break;
                case 2: System.out.println("Logout..."); System.exit(0);
                default: System.out.println("Menu tidak tersedia.");
            }
        } while (true);
    }

    static void transaksi() {
        daftarPesanan.clear();
        System.out.print("Nama Pembeli : ");
        String pembeli = input.nextLine();
        char lagi;

        do {
            tampilMenu();
            System.out.print("Pilih ID Menu : ");
            int id = input.nextInt();
            System.out.print("Jumlah : ");
            int jumlah = input.nextInt();
            input.nextLine();

            try {
                PreparedStatement pst = conn.prepareStatement("SELECT * FROM menu_makanan WHERE id=?");
                pst.setInt(1, id);
                ResultSet rs = pst.executeQuery();
                
                if (rs.next()) {
                    String nama = rs.getString("nama");
                    int harga = rs.getInt("harga");
                    daftarPesanan.add(new Pesanan(nama, harga, jumlah));
                    System.out.println("Berhasil menambahkan " + jumlah + " " + nama);
                } else {
                    System.out.println("ID Menu tidak ditemukan!");
                }
            } catch (SQLException e) {
                System.out.println("Error: " + e.getMessage());
            }

            System.out.print("Tambah Pesanan Lain (Y/T) : ");
            lagi = input.next().charAt(0);
            input.nextLine();
        } while (lagi == 'Y' || lagi == 'y');

        if (!daftarPesanan.isEmpty()) {
            bayar(pembeli);
        }
    }

    static void tampilMenu() {
        System.out.println("\n===== MENU MAKANAN =====");
        try {
            ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM menu_makanan");
            while (rs.next()) {
                System.out.println(rs.getInt("id") + ". " + rs.getString("nama") + " - Rp" + rs.getInt("harga"));
            }
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    static void bayar(String pembeli) {
        int total = 0;
        System.out.println("\n=======================================");
        System.out.println("            STRUK PEMBELIAN");
        System.out.println("=======================================");
        System.out.println("Nama Pembeli : " + pembeli);
        System.out.println("---------------------------------------");
        System.out.printf("%-25s %-5s %-10s\n", "Menu", "Qty", "Subtotal");

        for (Pesanan p : daftarPesanan) {
            System.out.printf("%-25s %-5d %-10d\n", p.namaMenu, p.jumlah, p.subtotal);
            total += p.subtotal;
        }

        System.out.println("---------------------------------------");
        int subtotalSemua = total;
        int diskon = 0;
        if (subtotalSemua >= 100000) {
            diskon = (int) (subtotalSemua * 0.05);
        }
        int totalSetelahDiskon = subtotalSemua - diskon;
        int pajak = (int) (totalSetelahDiskon * 0.10);
        int totalAkhir = totalSetelahDiskon + pajak;

        System.out.println("Subtotal    : Rp " + subtotalSemua);
        if (diskon > 0) System.out.println("Diskon 5%   : Rp " + diskon);
        System.out.println("Pajak 10%   : Rp " + pajak);
        System.out.println("Total Bayar : Rp " + totalAkhir);
        System.out.print("Uang Bayar  : Rp ");
        int bayar = input.nextInt();

        while (bayar < totalAkhir) {
            System.out.println("Uang tidak mencukupi!");
            System.out.print("Masukkan Uang Lagi : Rp ");
            bayar = input.nextInt();
        }

        int kembali = bayar - totalAkhir;
        System.out.println("Kembalian   : Rp " + kembali);
        System.out.println("=======================================");

        // Simpan ke Database
        try {
            String sql = "INSERT INTO transaksi (nama_pembeli, subtotal, diskon, pajak, total_bayar) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setString(1, pembeli);
            pst.setInt(2, subtotalSemua);
            pst.setInt(3, diskon);
            pst.setInt(4, pajak);
            pst.setInt(5, totalAkhir);
            pst.executeUpdate();
            System.out.println("Transaksi berhasil disimpan ke database!");
        } catch (SQLException e) {
            System.out.println("Gagal simpan transaksi: " + e.getMessage());
        }
        
        // Cetak Struk File
        try {
            java.io.PrintWriter writer = new java.io.PrintWriter(new java.io.FileWriter("Struk_" + pembeli + ".txt"));
            writer.println("=======================================");
            writer.println("            STRUK PEMBELIAN");
            writer.println("=======================================");
            writer.println("Nama Pembeli : " + pembeli);
            writer.println("---------------------------------------");
            writer.printf("%-25s %-5s %-10s\n", "Menu", "Qty", "Subtotal");
            for (Pesanan p : daftarPesanan) {
                writer.printf("%-25s %-5d %-10d\n", p.namaMenu, p.jumlah, p.subtotal);
            }
            writer.println("---------------------------------------");
            writer.println("Subtotal    : Rp " + subtotalSemua);
            if (diskon > 0) writer.println("Diskon 5%   : Rp " + diskon);
            writer.println("Pajak 10%   : Rp " + pajak);
            writer.println("Total Bayar : Rp " + totalAkhir);
            writer.println("Uang Bayar  : Rp " + bayar);
            writer.println("Kembalian   : Rp " + kembali);
            writer.println("=======================================");
            writer.close();
            System.out.println("[!] Struk berhasil dicetak ke file: Struk_" + pembeli + ".txt\n");
        } catch (java.io.IOException e) {
            System.out.println("[!] Gagal mencetak struk ke file: " + e.getMessage());
        }
    }
}