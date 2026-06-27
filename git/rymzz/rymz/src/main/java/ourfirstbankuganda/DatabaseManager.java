package ourfirstbankuganda;

import java.sql.*;

public class DatabaseManager {

    public static void insertRecord(Customer customer, Account account,
                                    String accountType, String branch,
                                    double deposit) throws Exception {
        Connection conn = DBConnection.getConnection();
        if (conn == null) throw new Exception("Could not connect to database.");

        String sql = "INSERT INTO Accounts " +
                     "(AccountNumber, AccountType, FirstName, LastName, NIN, " +
                     " DateOfBirth, Email, Phone, Branch, OpeningDeposit, PIN) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, account != null ? account.getAccountNumber() : "");
            ps.setString(2, accountType);
            ps.setString(3, customer.getFirstName());
            ps.setString(4, customer.getLastName());
            ps.setString(5, customer.getNin());
            ps.setString(6, customer.getDateOfBirth());
            ps.setString(7, customer.getEmail());
            ps.setString(8, customer.getPhone());
            ps.setString(9, branch);
            ps.setDouble(10, deposit);
            ps.setString(11, customer.getPin());
            ps.executeUpdate();
        } finally {
            conn.close();
        }
    }

    public static ResultSet getAllAccounts() throws Exception {
        Connection conn = DBConnection.getConnection();
        if (conn == null) throw new Exception("Could not connect to database.");
        Statement st = conn.createStatement();
        return st.executeQuery("SELECT * FROM Accounts ORDER BY AccountNumber DESC");
    }
}
