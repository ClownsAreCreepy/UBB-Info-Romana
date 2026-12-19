package Repository;

import Domain.Participant;
import Domain.Team;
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

public class TeamDBRepository implements TeamRepositoryInterface {

    private JdbcUtils dbUtils;

    private static final Logger logger= LogManager.getLogger();

    public TeamDBRepository(Properties props) {
        logger.info("Initializing RaceDBRepository with properties: {} ",props);
        dbUtils=new JdbcUtils(props);
    }

    @Override
    public Team findOne(Long aLong) {
        return null;
    }

    private List<Participant> filterByTeam(long teamId) {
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
            }
        }
        catch(SQLException ex){
            logger.error(ex);
            System.err.println("Error DB " + ex );
            logger.traceExit();
            throw new RepositoryException("Error Finding Participants");
        }
        logger.traceExit();
        return participants;
    }

    @Override
    public Iterable<Team> findAll() {
        logger.traceEntry();
        Connection con = dbUtils.getConnection();
        List<Team> teams = new ArrayList<>();
        try(PreparedStatement preStmt = con.prepareStatement("select * from Teams")){
            try(ResultSet result = preStmt.executeQuery()){
                while(result.next()){
                    long id = result.getInt("id");
                    String name = result.getString("name");

                    teams.add(new Team(id, name, filterByTeam(id)));
                }

//                try {
//                    con.close();
//                } catch (SQLException ex) {  System.err.println("Error DB " + ex );}

            }
        }
        catch(SQLException e){
            logger.error(e);
            System.err.println("Error DB " + e);
            logger.traceExit(teams);

//            try {
//                con.close();
//            } catch (SQLException ex) {  System.err.println("Error DB " + ex );}

            throw new RepositoryException("Find All Failed");
        }
        logger.traceExit(teams);
        return teams;
    }

    @Override
    public Team save(Team entity) {
        return null;
    }

    @Override
    public Team delete(Long aLong) {
        return null;
    }

    @Override
    public Team update(Team entity) {
        return null;
    }

    @Override
    public Team findByName(String name) {
        logger.traceEntry("find by team name {}", name);
        Connection con = dbUtils.getConnection();
        List<Participant> participants = new ArrayList<>();
        try(PreparedStatement preStmt = con.prepareStatement("Select * from Teams where name=?");){
            preStmt.setString(1,name);
            try(ResultSet result = preStmt.executeQuery()){
                if(result.next()) {
                    long id = result.getInt("id");
                    logger.traceExit();
                    return new Team(id, name, filterByTeam(id));
                }
            }
        }
        catch(SQLException ex){
            logger.error(ex);
            System.err.println("Error DB " + ex );
            logger.traceExit();
            throw new RepositoryException("Error Finding Team");
        }
        throw new RepositoryException("No team was found");
    }
}
