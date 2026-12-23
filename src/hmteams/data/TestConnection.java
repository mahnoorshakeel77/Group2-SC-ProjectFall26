package hmteams.data;

import java.sql.Connection;

public class TestConnection {
    public static void main(String[] args) {
        try {
            Connection con = DatabaseConnection.getConnection();

            System.out.println("DATABASE CONNECTED SUCCESSFULLY!");

            con.close();

        } catch (Exception e) {
            System.out.println("DATABASE CONNECTION FAILED!");
            e.printStackTrace();
        }
    }
}