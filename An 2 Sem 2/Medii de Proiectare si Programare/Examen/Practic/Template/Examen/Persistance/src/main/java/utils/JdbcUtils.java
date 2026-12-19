package utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class JdbcUtils {
    private final Properties jdbcProps;
    private static final Logger logger = LogManager.getLogger();
    private Connection instance = null;

    public JdbcUtils(Properties props) {
        jdbcProps = props;
    }

    private Connection getNewConnection() {
        // Logs the entry in a method
        logger.traceEntry();

        String url = jdbcProps.getProperty("jdbc.url");

        // We don't need these for SQLite, but we'll use them in case we use another database
        String user = jdbcProps.getProperty("jdbc.user");
        String password = jdbcProps.getProperty("jdbc.password");

        logger.info("trying to connect to database ... {}", url);
        logger.info("user: {}", user);
        logger.info("password {}", password);

        Connection con = null;
        try {
            if (user != null && password != null)
                con = DriverManager.getConnection(url, user, password);
            else
                con = DriverManager.getConnection(url);
        } catch (SQLException e) {
            logger.error("Could not connect to database:", e);
        }

        // Logs the exit out of a method
        logger.traceExit();
        return con;
    }

    public Connection getConnection() {
        logger.traceEntry();

        try {
            if (instance == null || instance.isClosed())
                instance = getNewConnection();
        } catch (SQLException e) {
            logger.error("Could not connect to database:", e);
        }

        logger.traceExit(instance);
        return instance;
    }
}
