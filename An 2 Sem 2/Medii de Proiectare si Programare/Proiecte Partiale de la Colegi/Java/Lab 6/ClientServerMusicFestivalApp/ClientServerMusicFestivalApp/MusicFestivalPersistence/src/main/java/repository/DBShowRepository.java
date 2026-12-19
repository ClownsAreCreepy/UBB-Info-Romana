package repository;

import domain.Artist;
import domain.Show;
import exceptions.RepoException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;


import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public class DBShowRepository extends DBRepository<Integer, Show> implements ShowRepositoryInterface{
    private static final Logger logger= LogManager.getLogger();

    public DBShowRepository(Properties properties) {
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

    private Show getShow(ResultSet resultSet, Connection connection) throws SQLException {
        logger.traceEntry();


        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        LocalDateTime date = LocalDateTime.from(formatter.parse(resultSet.getString("date")));
        String location = resultSet.getString("location");
        int numberOfAvailableSeats = resultSet.getInt("numberOfAvailableSeats");
        int numberOfTakenSeats = resultSet.getInt("numberOfTakenSeats");
        int id = resultSet.getInt("id");
        int id_artist = resultSet.getInt("id_artist");
        Artist artist = getArtist(id_artist, connection);

        logger.traceExit();
        return new Show(id, date, location, numberOfAvailableSeats, numberOfTakenSeats, artist);
    }

    @Override
    public Show findOne(Integer integer) {
        logger.traceEntry();

        Connection connection = jdbcUtils.getConnection();
        try(PreparedStatement statement = connection.prepareStatement("SELECT * FROM \"Shows\" WHERE id = ?")) {
            statement.setInt(1, integer);
            ResultSet resultSet = statement.executeQuery();

            if(resultSet.next()) {
                Show show = getShow(resultSet, connection);

                logger.traceExit();
                return show;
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
    public Iterable<Show> findAll() {
        logger.traceEntry();

        List<Show> shows = new ArrayList<>();
        Connection connection = jdbcUtils.getConnection();
        try(PreparedStatement statement = connection.prepareStatement("SELECT * FROM \"Shows\"")) {
            ResultSet resultSet = statement.executeQuery();

            while(resultSet.next()) {
                shows.add(getShow(resultSet, connection));
            }
        }
        catch (SQLException e) {
            logger.error(e);
            throw new RepoException(e.getMessage());
        }

        logger.traceExit();
        return shows;
    }

    @Override
    public Show save(Show entity) {
        logger.traceEntry();
        Connection connection = jdbcUtils.getConnection();
        try(PreparedStatement statement = connection.prepareStatement("INSERT INTO \"Shows\"(" +
                "date, location, numberOfAvailableSeats, numberOfTakenSeats, id_artist) VALUES (?, ?, ?, ?, ?)")) {
            statement.setString(1, entity.getDate().toString());
            statement.setString(2, entity.getLocation());
            statement.setInt(3, entity.getNumberOfAvailableSeats());
            statement.setInt(4, entity.getNumberOfTakenSeats());
            statement.setInt(5, entity.getArtist().getId());

            int res = statement.executeUpdate();
            if(res == 1) {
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
    public Show delete(Integer integer) {
        return null;
    }

    @Override
    public Show update(Show entity) {
        logger.traceEntry();
        Connection connection = jdbcUtils.getConnection();
        try(PreparedStatement statement = connection.prepareStatement("UPDATE \"Shows\" SET " +
                "date = ?, location = ?, numberOfAvailableSeats = ?, numberOfTakenSeats = ?, id_artist = ? WHERE id = ?")) {
            statement.setString(1, entity.getDate().toString());
            statement.setString(2, entity.getLocation());
            statement.setInt(3, entity.getNumberOfAvailableSeats());
            statement.setInt(4, entity.getNumberOfTakenSeats());
            statement.setInt(5, entity.getArtist().getId());
            statement.setInt(6, entity.getId());

            int res = statement.executeUpdate();
            if(res == 1) {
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
    public List<Show> findAllByDate(LocalDate date) {
        logger.traceEntry();

        List<Show> shows = new ArrayList<>();
        Connection connection = jdbcUtils.getConnection();
        try(PreparedStatement statement = connection.prepareStatement("SELECT * FROM \"Shows\" WHERE abs(Cast((julianday(Shows.date) - julianday(?)) as INTEGER)) < 1")) {
            statement.setString(1, date.toString());
            ResultSet resultSet = statement.executeQuery();

            while(resultSet.next()) {
                shows.add(getShow(resultSet, connection));
            }
        }
        catch (SQLException e) {
            logger.error(e);
            throw new RepoException(e.getMessage());
        }

        logger.traceExit();
        return shows;
    }
}
