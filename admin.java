import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

class Admin {
    static Scanner input = new Scanner(System.in);
    static Connection conn = Koneksi.getKoneksi();

    public static void main(String[] args) {
        if (conn == null) {
            System.out.println("Koneksi database gagal. Pastikan MySQL menyala.");
            return;
        }
        login();
    }

    static void login() {
        System.out.println("=============================");
        System.out.println("     LOGIN ADMIN");
        System.out.println("=============================");
        System.out.print("Username : ");
        String u = input.nextLine();
        System.out.print("Password : ");
        String p = input.nextLine();

        try {
            String sql = "SELECT * FROM users WHERE username = ? AND password = ? AND role = 'Admin'";
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setString(1, u);
            pst.setString(2, p);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                System.out.println("\nLogin Berhasil");
                dashboard();
            } else {
                System.out.println("\nLogin Gagal. Username/Password salah atau bukan Admin.\n");
                login();
            }
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    static void dashboard() {
        int pilih;
        do {
            System.out.println("\n=============================");
            System.out.println(" DASHBOARD ADMIN");
            System.out.println("=============================");
            System.out.println("1. Kelola User");
            System.out.println("2. Kelola Bahan Baku");
            System.out.println("3. Kelola Menu Makanan");
            System.out.println("4. Logout");
            System.out.print("Pilih : ");
            pilih = input.nextInt();
            input.nextLine();

            switch (pilih) {
                case 1: menuUser(); break;
                case 2: menuBahan(); break;
                case 3: kelolaMenu(); break;
                case 4: System.out.println("Logout..."); System.exit(0);
                default: System.out.println("Menu tidak tersedia.");
            }
        } while (true);
    }

    // --- USER CRUD ---
    static void menuUser() {
        int pilih;
        do {
            System.out.println("\n===== KELOLA USER =====");
            System.out.println("1. Lihat User");
            System.out.println("2. Tambah User");
            System.out.println("3. Edit User");
            System.out.println("4. Hapus User");
            System.out.println("5. Kembali");
            System.out.print("Pilih : ");
            pilih = input.nextInt();
            input.nextLine();

            switch (pilih) {
                case 1: tampilUser(); break;
                case 2: tambahUser(); break;
                case 3: editUser(); break;
                case 4: hapusUser(); break;
                case 5: return;
                default: System.out.println("Menu tidak tersedia.");
            }
        } while (true);
    }

    static void tampilUser() {
        System.out.println("\n===== DATA USER =====");
        try {
            ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM users");
            while (rs.next()) {
                System.out.println(rs.getInt("id") + ". " + rs.getString("username") + " | " + rs.getString("role"));
            }
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    static void tambahUser() {
        System.out.print("Username : ");
        String username = input.nextLine();
        System.out.print("Password : ");
        String password = input.nextLine();
        System.out.print("Role (Admin/Kasir/Pemilik) : ");
        String role = input.nextLine();

        try {
            PreparedStatement pst = conn.prepareStatement("INSERT INTO users (username, password, role) VALUES (?, ?, ?)");
            pst.setString(1, username);
            pst.setString(2, password);
            pst.setString(3, role);
            pst.executeUpdate();
            System.out.println("User berhasil ditambahkan.");
        } catch (SQLException e) {
            System.out.println("Gagal tambah: " + e.getMessage());
        }
    }

    static void editUser() {
        tampilUser();
        System.out.print("Pilih ID user yang akan diubah : ");
        int id = input.nextInt();
        input.nextLine();
        System.out.print("Password Baru : ");
        String password = input.nextLine();
        System.out.print("Role Baru : ");
        String role = input.nextLine();

        try {
            PreparedStatement pst = conn.prepareStatement("UPDATE users SET password=?, role=? WHERE id=?");
            pst.setString(1, password);
            pst.setString(2, role);
            pst.setInt(3, id);
            int rows = pst.executeUpdate();
            if (rows > 0) System.out.println("User berhasil diubah.");
            else System.out.println("ID tidak ditemukan.");
        } catch (SQLException e) {
            System.out.println("Gagal edit: " + e.getMessage());
        }
    }

    static void hapusUser() {
        tampilUser();
        System.out.print("Pilih ID user yang akan dihapus : ");
        int id = input.nextInt();
        input.nextLine();
        try {
            PreparedStatement pst = conn.prepareStatement("DELETE FROM users WHERE id=?");
            pst.setInt(1, id);
            int rows = pst.executeUpdate();
            if (rows > 0) System.out.println("User berhasil dihapus.");
            else System.out.println("ID tidak ditemukan.");
        } catch (SQLException e) {
            System.out.println("Gagal hapus: " + e.getMessage());
        }
    }

    // --- BAHAN BAKU CRUD ---
    static void menuBahan() {
        int pilih;
        do {
            System.out.println("\n===== KELOLA BAHAN BAKU =====");
            System.out.println("1. Lihat Bahan");
            System.out.println("2. Tambah Bahan");
            System.out.println("3. Edit Bahan");
            System.out.println("4. Hapus Bahan");
            System.out.println("5. Kembali");
            System.out.print("Pilih : ");
            pilih = input.nextInt();
            input.nextLine();

            switch (pilih) {
                case 1: tampilBahan(); break;
                case 2: tambahBahan(); break;
                case 3: editBahan(); break;
                case 4: hapusBahan(); break;
                case 5: return;
                default: System.out.println("Menu tidak tersedia.");
            }
        } while (true);
    }

    static void tampilBahan() {
        System.out.println("\n===== DATA BAHAN BAKU =====");
        try {
            ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM bahan_baku");
            while (rs.next()) {
                System.out.println(rs.getInt("id") + ". " + rs.getString("nama") + " | Stok: " + rs.getInt("stok") + " | Rp" + rs.getInt("harga"));
            }
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    static void tambahBahan() {
        System.out.print("Nama Bahan : ");
        String nama = input.nextLine();
        System.out.print("Stok : ");
        int stok = input.nextInt();
        System.out.print("Harga : ");
        int harga = input.nextInt();
        input.nextLine();

        try {
            PreparedStatement pst = conn.prepareStatement("INSERT INTO bahan_baku (nama, stok, harga) VALUES (?, ?, ?)");
            pst.setString(1, nama);
            pst.setInt(2, stok);
            pst.setInt(3, harga);
            pst.executeUpdate();
            System.out.println("Bahan berhasil ditambahkan.");
        } catch (SQLException e) {
            System.out.println("Gagal: " + e.getMessage());
        }
    }

    static void editBahan() {
        tampilBahan();
        System.out.print("Pilih ID bahan : ");
        int id = input.nextInt();
        input.nextLine();
        System.out.print("Stok Baru : ");
        int stok = input.nextInt();
        System.out.print("Harga Baru : ");
        int harga = input.nextInt();
        input.nextLine();

        try {
            PreparedStatement pst = conn.prepareStatement("UPDATE bahan_baku SET stok=?, harga=? WHERE id=?");
            pst.setInt(1, stok);
            pst.setInt(2, harga);
            pst.setInt(3, id);
            if (pst.executeUpdate() > 0) System.out.println("Data berhasil diubah.");
            else System.out.println("ID tidak ditemukan.");
        } catch (SQLException e) {
            System.out.println("Gagal: " + e.getMessage());
        }
    }

    static void hapusBahan() {
        tampilBahan();
        System.out.print("Pilih ID bahan : ");
        int id = input.nextInt();
        input.nextLine();
        try {
            PreparedStatement pst = conn.prepareStatement("DELETE FROM bahan_baku WHERE id=?");
            pst.setInt(1, id);
            if (pst.executeUpdate() > 0) System.out.println("Bahan berhasil dihapus.");
            else System.out.println("ID tidak ditemukan.");
        } catch (SQLException e) {
            System.out.println("Gagal: " + e.getMessage());
        }
    }

    // --- MENU MAKANAN CRUD ---
    static void kelolaMenu() {
        int pilih;
        do {
            System.out.println("\n===== KELOLA MENU MAKANAN =====");
            System.out.println("1. Lihat Menu");
            System.out.println("2. Tambah Menu");
            System.out.println("3. Edit Menu");
            System.out.println("4. Hapus Menu");
            System.out.println("5. Kembali");
            System.out.print("Pilih : ");
            pilih = input.nextInt();
            input.nextLine();

            switch (pilih) {
                case 1: tampilMenu(); break;
                case 2: tambahMenu(); break;
                case 3: editMenu(); break;
                case 4: hapusMenu(); break;
                case 5: return;
                default: System.out.println("Menu tidak tersedia.");
            }
        } while (true);
    }

    static void tampilMenu() {
        System.out.println("\n===== DATA MENU MAKANAN =====");
        try {
            ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM menu_makanan");
            while (rs.next()) {
                System.out.println(rs.getInt("id") + ". " + rs.getString("nama") + " | Rp" + rs.getInt("harga"));
            }
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    static void tambahMenu() {
        System.out.print("Nama Menu : ");
        String nama = input.nextLine();
        System.out.print("Harga : ");
        int harga = input.nextInt();
        input.nextLine();
        try {
            PreparedStatement pst = conn.prepareStatement("INSERT INTO menu_makanan (nama, harga) VALUES (?, ?)");
            pst.setString(1, nama);
            pst.setInt(2, harga);
            pst.executeUpdate();
            System.out.println("Menu berhasil ditambahkan.");
        } catch (SQLException e) {
            System.out.println("Gagal: " + e.getMessage());
        }
    }

    static void editMenu() {
        tampilMenu();
        System.out.print("Pilih ID menu : ");
        int id = input.nextInt();
        input.nextLine();
        System.out.print("Harga Baru : ");
        int harga = input.nextInt();
        input.nextLine();
        try {
            PreparedStatement pst = conn.prepareStatement("UPDATE menu_makanan SET harga=? WHERE id=?");
            pst.setInt(1, harga);
            pst.setInt(2, id);
            if (pst.executeUpdate() > 0) System.out.println("Data berhasil diubah.");
            else System.out.println("ID tidak ditemukan.");
        } catch (SQLException e) {
            System.out.println("Gagal: " + e.getMessage());
        }
    }

    static void hapusMenu() {
        tampilMenu();
        System.out.print("Pilih ID menu : ");
        int id = input.nextInt();
        input.nextLine();
        try {
            PreparedStatement pst = conn.prepareStatement("DELETE FROM menu_makanan WHERE id=?");
            pst.setInt(1, id);
            if (pst.executeUpdate() > 0) System.out.println("Menu berhasil dihapus.");
            else System.out.println("ID tidak ditemukan.");
        } catch (SQLException e) {
            System.out.println("Gagal: " + e.getMessage());
        }
    }
}