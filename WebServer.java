import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

class WebServer {
    static Connection conn = Koneksi.getKoneksi();

    public static void main(String[] args) throws Exception {
        if (conn == null) {
            System.out.println("Gagal koneksi ke database. Pastikan MySQL menyala.");
            return;
        }

        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        
        server.createContext("/api/login", new LoginHandler());
        server.createContext("/api/menu", new MenuHandler());
        server.createContext("/api/bahan", new BahanHandler());
        server.createContext("/api/users", new UsersHandler());
        server.createContext("/api/transaksi", new TransaksiHandler());
        server.createContext("/api/stats", new StatsHandler());
        
        server.setExecutor(null);
        server.start();
        System.out.println("=============================================");
        System.out.println("  SERVER BACKEND SATE MARANGGI BERJALAN");
        System.out.println("  Port: 8080");
        System.out.println("  Tutup jendela ini untuk mematikan server.");
        System.out.println("=============================================");
    }

    private static void setCORS(HttpExchange exchange) {
        exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
        exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");
        exchange.getResponseHeaders().add("Content-Type", "application/json");
    }

    static class LoginHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            setCORS(exchange);
            if ("OPTIONS".equals(exchange.getRequestMethod())) { exchange.sendResponseHeaders(204, -1); return; }
            
            String query = exchange.getRequestURI().getQuery();
            String res = "{\"status\":\"error\", \"message\":\"Username atau Password salah\"}";
            int code = 401;

            if (query != null && query.contains("u=") && query.contains("p=")) {
                String[] params = query.split("&");
                String u = params[0].split("=")[1];
                String p = params[1].split("=")[1];
                
                try {
                    PreparedStatement pst = conn.prepareStatement("SELECT role FROM users WHERE username=? AND password=?");
                    pst.setString(1, u);
                    pst.setString(2, p);
                    ResultSet rs = pst.executeQuery();
                    if (rs.next()) {
                        String role = rs.getString("role");
                        res = "{\"status\":\"success\", \"role\":\"" + role.toLowerCase() + "\"}";
                        code = 200;
                    }
                } catch (SQLException e) {
                    res = "{\"status\":\"error\", \"message\":\"" + e.getMessage() + "\"}";
                    code = 500;
                }
            }
            byte[] bytes = res.getBytes();
            exchange.sendResponseHeaders(code, bytes.length);
            OutputStream os = exchange.getResponseBody();
            os.write(bytes);
            os.close();
        }
    }

    static class MenuHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            setCORS(exchange);
            if ("OPTIONS".equals(exchange.getRequestMethod())) { exchange.sendResponseHeaders(204, -1); return; }
            
            StringBuilder json = new StringBuilder("[");
            try {
                ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM menu_makanan");
                while (rs.next()) {
                    if (json.length() > 1) json.append(",");
                    json.append(String.format("{\"id\":%d, \"nama\":\"%s\", \"harga\":%d}", 
                        rs.getInt("id"), rs.getString("nama"), rs.getInt("harga")));
                }
            } catch (SQLException e) {}
            json.append("]");
            
            byte[] bytes = json.toString().getBytes();
            exchange.sendResponseHeaders(200, bytes.length);
            OutputStream os = exchange.getResponseBody();
            os.write(bytes);
            os.close();
        }
    }

    static class BahanHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            setCORS(exchange);
            if ("OPTIONS".equals(exchange.getRequestMethod())) { exchange.sendResponseHeaders(204, -1); return; }
            
            StringBuilder json = new StringBuilder("[");
            try {
                ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM bahan_baku");
                while (rs.next()) {
                    if (json.length() > 1) json.append(",");
                    json.append(String.format("{\"id\":%d, \"nama\":\"%s\", \"stok\":%d, \"harga\":%d}", 
                        rs.getInt("id"), rs.getString("nama"), rs.getInt("stok"), rs.getInt("harga")));
                }
            } catch (SQLException e) {}
            json.append("]");
            
            byte[] bytes = json.toString().getBytes();
            exchange.sendResponseHeaders(200, bytes.length);
            OutputStream os = exchange.getResponseBody();
            os.write(bytes);
            os.close();
        }
    }

    static class UsersHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            setCORS(exchange);
            if ("OPTIONS".equals(exchange.getRequestMethod())) { exchange.sendResponseHeaders(204, -1); return; }
            
            StringBuilder json = new StringBuilder("[");
            try {
                ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM users");
                while (rs.next()) {
                    if (json.length() > 1) json.append(",");
                    json.append(String.format("{\"id\":%d, \"username\":\"%s\", \"role\":\"%s\"}", 
                        rs.getInt("id"), rs.getString("username"), rs.getString("role")));
                }
            } catch (SQLException e) {}
            json.append("]");
            
            byte[] bytes = json.toString().getBytes();
            exchange.sendResponseHeaders(200, bytes.length);
            OutputStream os = exchange.getResponseBody();
            os.write(bytes);
            os.close();
        }
    }

    static class TransaksiHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            setCORS(exchange);
            if ("OPTIONS".equals(exchange.getRequestMethod())) { exchange.sendResponseHeaders(204, -1); return; }
            
            if ("POST".equals(exchange.getRequestMethod())) {
                String query = exchange.getRequestURI().getQuery();
                if (query != null) {
                    try {
                        String[] params = query.split("&");
                        String pembeli = params[0].split("=")[1].replace("%20", " ");
                        int sub = Integer.parseInt(params[1].split("=")[1]);
                        int disk = Integer.parseInt(params[2].split("=")[1]);
                        int pjk = Integer.parseInt(params[3].split("=")[1]);
                        int tot = Integer.parseInt(params[4].split("=")[1]);
                        
                        PreparedStatement pst = conn.prepareStatement("INSERT INTO transaksi (nama_pembeli, subtotal, diskon, pajak, total_bayar) VALUES (?,?,?,?,?)");
                        pst.setString(1, pembeli);
                        pst.setInt(2, sub);
                        pst.setInt(3, disk);
                        pst.setInt(4, pjk);
                        pst.setInt(5, tot);
                        pst.executeUpdate();
                    } catch (Exception e) {}
                }
                String res = "{\"status\":\"success\"}";
                exchange.sendResponseHeaders(200, res.length());
                OutputStream os = exchange.getResponseBody();
                os.write(res.getBytes());
                os.close();
                return;
            }

            StringBuilder json = new StringBuilder("[");
            try {
                ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM transaksi ORDER BY id DESC LIMIT 20");
                while (rs.next()) {
                    if (json.length() > 1) json.append(",");
                    json.append(String.format("{\"id\":%d, \"pembeli\":\"%s\", \"total\":%d, \"tanggal\":\"%s\"}", 
                        rs.getInt("id"), rs.getString("nama_pembeli"), rs.getInt("total_bayar"), rs.getString("tanggal")));
                }
            } catch (SQLException e) {}
            json.append("]");
            
            byte[] bytes = json.toString().getBytes();
            exchange.sendResponseHeaders(200, bytes.length);
            OutputStream os = exchange.getResponseBody();
            os.write(bytes);
            os.close();
        }
    }

    static class StatsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            setCORS(exchange);
            if ("OPTIONS".equals(exchange.getRequestMethod())) { exchange.sendResponseHeaders(204, -1); return; }
            
            int in = 0, out = 0;
            try {
                ResultSet rsIn = conn.createStatement().executeQuery("SELECT SUM(total_bayar) as t FROM transaksi");
                if (rsIn.next()) in = rsIn.getInt("t");
                ResultSet rsOut = conn.createStatement().executeQuery("SELECT SUM(jumlah_pengeluaran) as t FROM pengeluaran");
                if (rsOut.next()) out = rsOut.getInt("t");
            } catch (SQLException e) {}
            
            int profit = in - out;
            String json = String.format("{\"pemasukan\":%d, \"pengeluaran\":%d, \"keuntungan\":%d}", in, out, profit);
            
            byte[] bytes = json.getBytes();
            exchange.sendResponseHeaders(200, bytes.length);
            OutputStream os = exchange.getResponseBody();
            os.write(bytes);
            os.close();
        }
    }
}
