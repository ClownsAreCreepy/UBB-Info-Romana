package Repository;

import Domain.Participant;
import Domain.Race;
import Exceptions.RepositoryException;
import Utils.JdbcUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public class RaceDBRepository implements RaceRepositoryInterface {

    private JdbcUtils dbUtils;

    private static final Logger logger= LogManager.getLogger();

    public RaceDBRepository(Properties props) {
        logger.info("Initializing RaceDBRepository with properties: {} ",props);
        dbUtils=new JdbcUtils(props);
    }

    @Override
    public Race findOne(Long aLong) {
        logger.traceEntry("find task by id {}", aLong);
        Connection con = dbUtils.getConnection();
        try(PreparedStatement preStmt = con.prepareStatement("Select engineCapacity from Races where id=?");){
            preStmt.setLong(1,aLong);
            try(ResultSet result = preStmt.executeQuery()){
                while(result.next()) {
                    int engineCapacity = result.getInt(1);
                    logger.traceExit();
                    return new Race(aLong, engineCapacity, filterByEngineCapacities(engineCapacity));
                }
            }
        }
        catch(SQLException ex){
            logger.error(ex);
            System.err.println("Error DB " + ex );
            logger.traceExit();

            throw new RepositoryException("Error Finding Races");
        }
        return null;
    }

    @Override
    public Iterable<Race> findAll() {
        return null;
    }

    @Override
    public Race save(Race entity) {
        return null;
    }

    @Override
    public Race delete(Long aLong) {
        return null;
    }

    @Override
    public Race update(Race entity) {
        return null;
    }

    @Override
    public List<Integer> engineCapacities() {
        logger.traceEntry("find engine capacity");
        Connection con = dbUtils.getConnection();
        List<Integer> engines = new ArrayList<>();
        try(PreparedStatement preStmt = con.prepareStatement("Select distinct engineCapacity from Races");){
            try(ResultSet result = preStmt.executeQuery()){
                while(result.next()) {
                   engines.add(result.getInt(1));
                }

//                try {
//                    con.close();
//                } catch (SQLException e) {  System.err.println("Error DB " + e );}

            }
        }
        catch(SQLException ex){
            logger.error(ex);
            System.err.println("Error DB " + ex );
            logger.traceExit();

//            try {
//                con.close();
//            } catch (SQLException e) {  System.err.println("Error DB " + e );}


            throw new RepositoryException("Error Finding Engines");
        }
        logger.traceExit();
        return engines;
    }


    private List<Participant> filterByEngineCapacities(int engineCapacity) {
        logger.traceEntry("filter by team Id {}", engineCapacity);
        Connection con = dbUtils.getConnection();
        List<Participant> participants = new ArrayList<>();
        try(PreparedStatement preStmt = con.prepareStatement("Select * from Participants where engineCapacity =?");){
            preStmt.setInt(1,engineCapacity);
            try(ResultSet result = preStmt.executeQuery()){
                while(result.next()) {
                    long id = result.getLong("id");
                    int teamId = result.getInt("teamId");
                    String name = result.getString("name");
                    String CNP = result.getString("CNP");
                    int raceId = result.getInt("raceId");
                    participants.add(new Participant(id, engineCapacity, name, CNP, raceId, teamId));
                }

//                try {
//                    con.close();
//                } catch (SQLException e) {  System.err.println("Error DB " + e );}

            }
        }
        catch(SQLException ex){
            logger.error(ex);
            System.err.println("Error DB " + ex );
            logger.traceExit();

//            try {
//                con.close();
//            } catch (SQLException e) {  System.err.println("Error DB " + e );}

            throw new RepositoryException("Error Finding Participants");
        }
        logger.traceExit();
        return participants;
    }

    @Override
    public List<Race> findByEngineCapacity(Integer engineCapacity) {
        logger.traceEntry("find task by engine capacity {}", engineCapacity);
        Connection con = dbUtils.getConnection();
        List<Race> races = new ArrayList<>();
        try(PreparedStatement preStmt = con.prepareStatement("Select * from Races where engineCapacity=?");){
            preStmt.setInt(1,engineCapacity);
            try(ResultSet result = preStmt.executeQuery()){
               while(result.next()) {
                   long id = result.getLong(1);
                   races.add(new Race(id, engineCapacity, filterByEngineCapacities(engineCapacity)));
               }

//                try {
//                    con.close();
//                } catch (SQLException e) {  System.err.println("Error DB " + e );}

            }
        }
        catch(SQLException ex){
            logger.error(ex);
            System.err.println("Error DB " + ex );
            logger.traceExit();

//            try {
//                con.close();
//            } catch (SQLException e) {  System.err.println("Error DB " + e );}

            throw new RepositoryException("Error Finding Races");
        }
        logger.traceExit();
        return races;
    }
}
