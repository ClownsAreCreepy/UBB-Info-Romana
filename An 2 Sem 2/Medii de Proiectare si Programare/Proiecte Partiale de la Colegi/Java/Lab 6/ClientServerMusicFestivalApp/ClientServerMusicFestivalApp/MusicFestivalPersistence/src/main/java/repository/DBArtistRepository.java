package repository;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import domain.Artist;
import exceptions.RepoException;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public class DBArtistRepository extends DBRepository<Integer, Artist> implements ArtistRepositoryInterface {
    private static final Logger logger= LogManager.getLogger();

    public DBArtistRepository(Properties properties) {
        super(properties);
    }

    private Artist getArtist(ResultSet resultSet) throws SQLException{
        logger.traceEntry();
        int id = resultSet.getInt("id");
        String name = resultSet.getString("name");

        logger.traceExit();
        return new Artist(id, name);
    }

    @Override
    public Artist findOne(Integer aLong) {
        logger.traceEntry();
        Connection connection = this.jdbcUtils.getConnection();

        try(PreparedStatement statement = connection.prepareStatement("SELECT * FROM \"Artists\" WHERE id=?")) {
            statement.setInt(1, aLong);
            ResultSet resultSet = statement.executeQuery();
            if(resultSet.next()) {
                Artist artist = getArtist(resultSet);

                logger.traceExit();
                return artist;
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
    public Iterable<Artist> findAll() {
        logger.traceEntry();
        List<Artist> artists = new ArrayList<>();
        Connection connection = this.jdbcUtils.getConnection();

        try(PreparedStatement statement = connection.prepareStatement("SELECT * FROM \"Artists\"")) {
            ResultSet resultSet = statement.executeQuery();
            while(resultSet.next()) {
                artists.add(getArtist(resultSet));
            }
        }
        catch (SQLException e) {
            logger.error(e);
            throw new RepoException(e.getMessage());
        }

        logger.traceExit();
        return artists;
    }

    @Override
    public Artist save(Artist entity) {
        logger.traceEntry();
        Connection connection = this.jdbcUtils.getConnection();

        try(PreparedStatement statement = connection.prepareStatement("INSERT INTO \"Artists\"(name) VALUES (?)")) {
            statement.setString(1, entity.getName());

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
    public Artist delete(Integer aLong) {
        return null;
    }

    @Override
    public Artist update(Artist entity) {
        return null;
    }

    @Override
    public List<Artist> findAllByShowDate(LocalDate date) {
        logger.traceEntry();
        List<Artist> artists = new ArrayList<>();
        Connection connection = this.jdbcUtils.getConnection();

        try(PreparedStatement statement = connection.prepareStatement("SELECT DISTINCT Artists.id AS id, Artists.name AS name  FROM \"Artists\" " +
                "INNER JOIN \"Shows\" ON Artists.id = Shows.id_artist WHERE abs(Cast((julianday(Shows.date) - julianday(?)) as INTEGER)) < 1")) {
            statement.setString(1, Date.valueOf(date).toString());
            ResultSet resultSet = statement.executeQuery();
            while(resultSet.next()) {
                artists.add(getArtist(resultSet));
            }
        }
        catch (SQLException e) {
            logger.error(e);
            throw new RepoException(e.getMessage());
        }

        logger.traceExit();
        return artists;
    }
}
