package repository;

import domain.Artist;
import domain.Sale;
import domain.Show;
import exceptions.RepoException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;


import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public class DBSaleRepository extends DBRepository<Integer, Sale> implements SaleRepositroyInterface{
    private static final Logger logger= LogManager.getLogger();

    public DBSaleRepository(Properties properties) {
        super(properties);
    }

    private Artist getArtist(int id_artist, Connection connection) {
        logger.traceEntry();

        try(PreparedStatement statement = connection.prepareStatement("SELECT * FROM \"Artists\" WHERE id = ?")){
            statement.setInt(1, id_artist);
            ResultSet resultSet = statement.executeQuery();

            if(resultSet.next()) {
                Artist artist = new Artist(resultSet.getInt("id"), resultSet.getString("name"));

                logger.traceExit();
                return artist;
            }
        }
        catch (SQLException e) {
            throw  new RepoException(e.getMessage());
        }

        logger.traceExit();
        return null;
    }

    private Show getShow(int idShow, Connection connection) throws SQLException{
        logger.traceEntry();

        PreparedStatement preparedStatement = connection.prepareStatement("SELECT * FROM \"Shows\" WHERE id = ?");
        preparedStatement.setInt(1, idShow);

        ResultSet resultSet = preparedStatement.executeQuery();
        if(resultSet.next()) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
            LocalDateTime date = LocalDateTime.from(formatter.parse(resultSet.getString("date")));
            String location = resultSet.getString("location");
            int numberOfAvailableSeats = resultSet.getInt("numberOfAvailableSeats");
            int numberOfTakenSeats = resultSet.getInt("numberOfTakenSeats");
            int id = resultSet.getInt("id");
            int id_artist = resultSet.getInt("id_artist");
            Artist artist = getArtist(id_artist, connection);

            return new Show(id, date, location, numberOfAvailableSeats, numberOfTakenSeats, artist);
        }

        logger.traceExit();
        return null;
    }

    private Sale getSale(ResultSet resultSet, Connection connection) throws SQLException{
        logger.traceEntry();

        int id = resultSet.getInt("id");
        String clientName = resultSet.getString("clientName");
        int numberOfSeats = resultSet.getInt("numberOfSeats");
        int idShow = resultSet.getInt("id_show");

        Show show = getShow(idShow, connection);

        logger.traceExit();
        return new Sale(id, clientName, show, numberOfSeats);
    }

    @Override
    public Sale findOne(Integer integer) {
        logger.traceEntry();

        Connection connection = this.jdbcUtils.getConnection();
        try(PreparedStatement statement = connection.prepareStatement("SELECT * FROM \"Sales\" WHERE id = ?")) {
            statement.setInt(1, integer);
            ResultSet resultSet = statement.executeQuery();

            if(resultSet.next()) {
                Sale sale =  getSale(resultSet, connection);

                logger.traceExit();
                return sale;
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
    public Iterable<Sale> findAll() {
        logger.traceEntry();
        List<Sale> sales = new ArrayList<>();

        Connection connection = this.jdbcUtils.getConnection();
        try(PreparedStatement statement = connection.prepareStatement("SELECT * FROM \"Sales\"")) {
            ResultSet resultSet = statement.executeQuery();

            while (resultSet.next()) {
                sales.add(getSale(resultSet, connection));
            }
        }
        catch (SQLException e) {
            logger.error(e);
            throw new RepoException(e.getMessage());
        }

        logger.traceExit();
        return sales;
    }

    private void updateNumberOfSeats(int idShow, int seatsTaken, Connection connection) throws SQLException {
        logger.traceEntry();

        PreparedStatement statement = connection.prepareStatement("UPDATE \"Shows\" SET numberOfAvailableSeats = " +
                "numberOfAvailableSeats - ?, numberOfTakenSeats = numberOfTakenSeats + ? WHERE id = ?");
        statement.setInt(1, seatsTaken);
        statement.setInt(2, seatsTaken);
        statement.setInt(3, idShow);

        int res = statement.executeUpdate();
        if(res == 0){
            throw new RepoException("Ceva gresit in updateNumberOfSeats!");
        }

        logger.traceExit();
    }

    @Override
    public Sale save(Sale entity) {
        logger.traceEntry();

        Connection connection = this.jdbcUtils.getConnection();
        try(PreparedStatement statement = connection.prepareStatement("INSERT INTO \"Sales\"" +
                "(clientName, id_show, numberOfSeats) VALUES (?, ?, ?)")) {
            statement.setString(1, entity.getClientName());
            statement.setInt(2, entity.getShow().getId());
            statement.setInt(3, entity.getNumberOfSeats());

            int res = statement.executeUpdate();
            if(res == 1) {
                updateNumberOfSeats(entity.getShow().getId(), entity.getNumberOfSeats(), connection);

                logger.traceExit();
                return null;
            }

        }
        catch (SQLException e) {
            logger.error(e);
            throw new RepoException(e.getMessage());
        }

        logger.traceExit();
        return entity;
    }

    @Override
    public Sale delete(Integer integer) {
        return null;
    }

    @Override
    public Sale update(Sale entity) {
        logger.traceEntry();

        Connection connection = this.jdbcUtils.getConnection();
            int seatsAdded = 0;

        try(PreparedStatement statement = connection.prepareStatement("SELECT numberOfSeats FROM \"Sales\" WHERE id = ?")) {
            statement.setInt(1, entity.getId());

            ResultSet resultSet = statement.executeQuery();
            if(resultSet.next()) {
                seatsAdded = entity.getNumberOfSeats() - resultSet.getInt(1);
            }
        }
        catch (SQLException e) {
            logger.error(e);
            throw new RepoException(e.getMessage());
        }

        try(PreparedStatement statement = connection.prepareStatement("UPDATE \"Sales\" SET " +
                "clientName = ?, id_show = ?, numberOfSeats = ? WHERE id = ?")) {
            statement.setString(1, entity.getClientName());
            statement.setInt(2, entity.getShow().getId());
            statement.setInt(3, entity.getNumberOfSeats());
            statement.setInt(4, entity.getId());

            int res = statement.executeUpdate();
            if(res == 1) {
                updateNumberOfSeats(entity.getShow().getId(), seatsAdded, connection);

                logger.traceExit();
                return null;
            }
        }
        catch (SQLException e) {
            logger.error(e);
            throw new RepoException(e.getMessage());
        }

        logger.traceExit();
        return entity;
    }
}
