/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package KetNoi;

import java.sql.Connection;
import java.sql.DriverManager;
/**
 *
 * @author ASUS
 */
public class KetNoi {
    public static Connection getConnection() {
        Connection conn = null;

        String url = "jdbc:sqlserver://LAPTOP-4PCFMDN1:1433;"
           + "databaseName=PhanMemChatOnline;"
           + "encrypt=true;"
           + "trustServerCertificate=true;";

        String user = "sa";
        String pass = "7122006";

        try {
            conn = DriverManager.getConnection(url, user, pass);
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Kết nối thất bại!");
        }

        return conn;
    }
}
