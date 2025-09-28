package server;

import java.io.*;
import java.net.*;
import java.sql.*;
import db.DatabaseConnection;

public class SimpleHttpServer {
    public static void main(String[] args) throws IOException {
        ServerSocket server = new ServerSocket(8080);
        System.out.println("Server running at http://localhost:8080/");

        while (true) {
            Socket client = server.accept();
            new Thread(() -> handleClient(client)).start();
        }
    }

    private static void handleClient(Socket client) {
        try (BufferedReader in = new BufferedReader(new InputStreamReader(client.getInputStream()));
             OutputStream out = client.getOutputStream()) {

            String line = in.readLine();
            if (line == null) return;

            String response = "<html><body><h1>Vehicle Records</h1><table border='1'>";
            try (Connection conn = DatabaseConnection.getConnection();
                 Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT * FROM vehicle_records")) {
                while (rs.next()) {
                    response += "<tr><td>" + rs.getInt("id") + "</td><td>" +
                                rs.getString("plate_number") + "</td><td>" +
                                rs.getString("capture_time") + "</td></tr>";
                }
            }
            response += "</table></body></html>";

            String httpResponse = "HTTP/1.1 200 OK\r\n\r\n" + response;
            out.write(httpResponse.getBytes());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
