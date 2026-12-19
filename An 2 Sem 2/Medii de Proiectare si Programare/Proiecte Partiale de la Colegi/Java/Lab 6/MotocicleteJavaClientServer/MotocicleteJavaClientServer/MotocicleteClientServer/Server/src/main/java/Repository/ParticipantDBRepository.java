package Repository;

import Domain.Participant;
import Exceptions.RepositoryException;
import Utils.JdbcUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public class ParticipantDBRepository implements ParticipantRepositoryInterface{

    private JdbcUtils dbUtils;

    private static final Logger logger= LogManager.getLogger();

    public ParticipantDBRepository(Properties props) {
        logger.info("Initializing ParticipantDBRepository with properties: {} ",props);
        dbUtils=new JdbcUtils(props);
    }

    @Override
    public List<Participant> filterByTeam(long teamId) {
        logger.traceEntry("filter by team Id {}", teamId);
        Connection con = dbUtils.getConnection();
        List<Participant> participants = new ArrayList<>();
        try(PreparedStatement preStmt = con.prepareStatement("Select * from Participants where teamId=?");){
            preStmt.setInt(1,(int)teamId);
            try(ResultSet result = preStmt.executeQuery()){
                while(result.next()) {
                    long id = result.getLong("id");
                    int engineCapacity = result.getInt("engineCapacity");
                    String name = result.getString("name");
                    String CNP = result.getString("CNP");
                    int raceId = result.getInt("raceId");
                    participants.add(new Participant(id, engineCapacity, name, CNP, raceId, teamId));
                }

                try {
                    con.close();
                } catch (SQLException e) {  System.err.println("Error DB " + e );}
            }
        }
        catch(SQLException ex){
            logger.error(ex);
            System.err.println("Error DB " + ex );
            logger.traceExit();

            try {
                con.close();
            } catch (SQLException e) {  System.err.println("Error DB " + e );}

            throw new RepositoryException("Error Finding Participants");
        }
        logger.traceExit();
        return participants;
    }

    @Override
    public Participant findOne(Long aLong) {
        return null;
    }

    @Override
    public Iterable<Participant> findAll() {
        return null;
    }

    @Override
    public Participant save(Participant entity) {
        logger.traceEntry("saving task {}", entity);
        Connection con = dbUtils.getConnection();
        try(PreparedStatement preStmt = con.prepareStatement("insert into Participants(engineCapacity, name, CNP, raceId, teamId) values(?,?,?,?,?)",
                PreparedStatement.RETURN_GENERATED_KEYS)){
            preStmt.setInt(1, entity.getEngineCapacity());
            preStmt.setString(2, entity.getName());
            preStmt.setString(3, entity.getCnp());
            preStmt.setLong(4, entity.getRaceId());
            if(entity.getTeamId() == 0){
                preStmt.setNull(5, Types.NULL);
            }
            else {
                preStmt.setLong(5, entity.getTeamId());
            }
            int result = preStmt.executeUpdate();
            ResultSet resultSet = preStmt.getGeneratedKeys();
            if (resultSet.next()) {
                Long id = resultSet.getLong(1);
                entity.setId(id);
            }
            logger.traceExit("Saved {} instances", result);

//            try {
//                con.close();
//            } catch (SQLException e) {  System.err.println("Error DB " + e );}

        }
        catch(SQLException ex){
            logger.error(ex);
            System.err.println("Error DB " + ex );
            logger.traceExit();

//            try {
//                con.close();
//            } catch (SQLException e) {  System.err.println("Error DB " + e );}

            throw new RepositoryException("Error Saving Participant");
        }
        logger.traceExit();
        return entity;
    }

    @Override
    public Participant delete(Long aLong) {
        return null;
    }

    @Override
    public Participant update(Participant entity) {
        logger.traceEntry("updating task {}", entity);
        Connection con = dbUtils.getConnection();
        try(PreparedStatement preStmt = con.prepareStatement("update Participants set engineCapacity=?, name=?, CNP=?, teamId=?, raceId=? where id=?;")){
            preStmt.setInt(1, entity.getEngineCapacity());
            preStmt.setString(2, entity.getName());
            preStmt.setString(3, entity.getCnp());
            if(entity.getTeamId() == 0){
                preStmt.setNull(4, Types.NULL);
            }
            else {
                preStmt.setLong(4, entity.getTeamId());
            }
            preStmt.setLong(5, entity.getRaceId());
            preStmt.setLong(6, entity.getId());

            int result = preStmt.executeUpdate();
            logger.traceExit("Updated {} instances", result);

//            try {
//                con.close();
//            } catch (SQLException e) {  System.err.println("Error DB " + e );}

        }
        catch(SQLException ex){
            logger.error(ex);
            System.err.println("Error DB " + ex );
            logger.traceExit();

//            try {
//                con.close();
//            } catch (SQLException e) {  System.err.println("Error DB " + e );}

            throw new RepositoryException("Error Updating Office Person");
        }
        logger.traceExit();
        return entity;
    }
}
