/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package phanmemchatonline;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.HashSet;
import java.util.Set;
import KetNoi.KetNoi;
/**
 *
 * @author ASUS
 */
public class ChatSever {
    private static Set<PrintWriter> clients = new HashSet<>();

    public static void main(String[] args) {
        try {
            ServerSocket serverSocket = new ServerSocket(1234);
            System.out.println("Server đang chạy...");

            while (true) {
                Socket socket = serverSocket.accept();
                System.out.println("Có người kết nối!");
                new ClientHandler(socket).start();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    static class ClientHandler extends Thread {

        private Socket socket;
        private PrintWriter out;
        private BufferedReader in;

        public ClientHandler(Socket socket) {
            this.socket = socket;
        }

        public void run() {
            try {
                out = new PrintWriter(socket.getOutputStream(), true);
                in = new BufferedReader(
                        new InputStreamReader(socket.getInputStream()));

                clients.add(out);

                String message;

                while ((message = in.readLine()) != null) {

                    // Tách sender và nội dung
                    String[] parts = message.split(":", 2);
                    String sender = parts[0];
                    String content = parts.length > 1 ? parts[1].trim() : "";
                    String receiver = "ALL";   // Chat nhóm

                    // 🔹 Lưu vào database
                    try (Connection conn = KetNoi.getConnection()) {

                        String sql = "INSERT INTO Messages(sender, receiver, content) VALUES (?, ?, ?)";
                        PreparedStatement ps = conn.prepareStatement(sql);

                        ps.setString(1, sender);
                        ps.setString(2, receiver);
                        ps.setString(3, content);

                        ps.executeUpdate();
                    }

                    // 🔹 Gửi lại cho tất cả client
                    for (PrintWriter writer : clients) {
                        writer.println(message);
                    }
                }

            } catch (Exception e) {
                System.out.println("Client ngắt kết nối.");
            } finally {
                try {
                    clients.remove(out);
                    socket.close();
                } catch (Exception e) {
                }
            }
        }
    }
}
