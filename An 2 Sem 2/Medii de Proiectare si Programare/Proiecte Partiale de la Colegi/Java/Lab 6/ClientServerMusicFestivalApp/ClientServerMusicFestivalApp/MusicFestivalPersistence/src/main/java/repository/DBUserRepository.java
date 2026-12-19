package repository;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import domain.User;
import exceptions.RepoException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public class DBUserRepository extends DBRepository<Integer, User> implements UserRepositoryInterface{
    private static final Logger logger= LogManager.getLogger();

    public DBUserRepository(Properties properties) {
        super(properties);
    }

    private User getUser(ResultSet resultSet) throws SQLException{
        logger.traceEntry();

        int id = resultSet.getInt("id");
        String username = resultSet.getString("username");
        String password = resultSet.getString("password");

        logger.traceExit();
        return new User(id, username, password);
    }

    @Override
    public User findByUsername(String username) {
        logger.traceEntry();

        Connection connection = jdbcUtils.getConnection();
        try(PreparedStatement statement = connection.prepareStatement("SELECT * FROM \"Users\" WHERE username=?")){
            statement.setString(1, username);
            ResultSet resultSet = statement.executeQuery();

            if(resultSet.next()) {
                User user = getUser(resultSet);

                logger.traceExit();
                return user;
            }
        }
        catch (SQLException e) {
            logger.error(e);
            throw new RepoException(e.getMessage());
        }

        logger.traceExit();
        return null;
    }

    @Override
    public User findOne(Integer integer) {
        logger.traceEntry();

        Connection connection = jdbcUtils.getConnection();
        try(PreparedStatement statement = connection.prepareStatement("SELECT * FROM \"Users\" WHERE id=?")){
            statement.setInt(1, integer);
            ResultSet resultSet = statement.executeQuery();

            if(resultSet.next()) {
                User user = getUser(resultSet);

                logger.traceExit();
                return user;
            }
        }
        catch (SQLException e) {
            logger.error(e);
            throw new RepoException(e.getMessage());
        }

        logger.traceExit();
        return null;
    }

    @Override
    public Iterable<User> findAll() {
        logger.traceEntry();

        List<User> users = new ArrayList<>();
        Connection connection = jdbcUtils.getConnection();

        try(PreparedStatement statement = connection.prepareStatement("SELECT * FROM \"Users\"")) {
            ResultSet resultSet = statement.executeQuery();
            while(resultSet.next()) {
                users.add(getUser(resultSet));
            }
        }
        catch (SQLException e) {
            logger.error(e);
            throw new RepoException(e.getMessage());
        }

        logger.traceExit();
        return users;
    }

    @Override
    public User save(User entity) {
        return null;
    }

    @Override
    public User delete(Integer integer) {
        return null;
    }

    @Override
    public User update(User entity) {
        return null;
    }
}
