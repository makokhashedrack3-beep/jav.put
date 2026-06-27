package ourfirstbankuganda;

import java.sql.Connection;
import java.sql.DriverManager;
import java.nio.file.Paths;

public class DBConnection {

    public static Connection getConnection() {
        try {
            Class.forName("net.ucanaccess.jdbc.UcanaccessDriver");

            String dbPath = Paths.get(
                System.getProperty("user.dir"),
                "OurFirstBankUganda.accdb"
            ).toString();

            String url = "jdbc:ucanaccess://" + dbPath;
            return DriverManager.getConnection(url);

        } catch (ClassNotFoundException e) {
            System.err.println(
                "UCanAccess driver not found. " +
                "Add the UCanAccess JARs to the project classpath."
            );
            e.printStackTrace();
            return null;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
