
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class DBConnection
{
    public static Connection getConnection()
    {
        try
        {
            Properties properties = new Properties();

            FileInputStream file = new FileInputStream("db_config.ini");
            properties.load(file);
            file.close();

            String host = properties.getProperty("host");
            String port = properties.getProperty("port");
            String database = properties.getProperty("database");
            String username = properties.getProperty("username");
            String password = properties.getProperty("password");

            String url = "jdbc:mysql://" + host + ":" + port + "/" + database;

            Connection connection = DriverManager.getConnection(
                    url, username, password
            );

            System.out.println("Database Connected Successfully!");

            return connection;
        }
        catch (IOException | SQLException e)
        {
            System.out.println("Database Connection Failed!");
            System.out.println(e.getMessage());

            return null;
        }
    }
}
