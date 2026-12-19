package Repository;

import Domain.OfficePerson;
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

public class OfficePeopleDBRepository implements OfficePersonRepositoryInterface{


    private JdbcUtils dbUtils;


    private static final Logger logger= LogManager.getLogger();

    public OfficePeopleDBRepository(Properties props) {
        logger.info("Initializing OfficePeopleDBRepository with properties: {} ",props);
        dbUtils=new JdbcUtils(props);
    }

    @Override
    public OfficePerson findByName(String name) {
        logger.traceEntry();
        Connection con = dbUtils.getConnection();
        OfficePerson officePerson=null;
        try(PreparedStatement preStmt = con.prepareStatement("select * from OfficePeople where username=?")){
            preStmt.setString(1,name);
            try(ResultSet result = preStmt.executeQuery()){
                result.next();
                long id=result.getLong(1);
                String username = result.getString("username");
                String password = result.getString("password");
                officePerson = new OfficePerson(id,username,password);


            }
        }
        catch(SQLException e){
            logger.error(e);
            System.err.println("Error DB " + e);
            logger.traceExit(officePerson);

            try {
                con.close();
            } catch (SQLException ex) {  System.err.println("Error DB " + ex );}

            throw new RepositoryException("Office person not found");
        }
        logger.traceExit(officePerson);
        System.out.println(officePerson);
        return officePerson;
    }

    @Override
    public OfficePerson findOne(Long aLong) {
        logger.traceEntry();
        Connection con = dbUtils.getConnection();
        OfficePerson officePerson=null;
        try(PreparedStatement preStmt = con.prepareStatement("select * from OfficePeople where id=?")){
            preStmt.setLong(1,aLong);
            try(ResultSet result = preStmt.executeQuery()){
                result.next();
                String username = result.getString("username");
                String password = result.getString("password");
                officePerson = new OfficePerson(aLong,username,password);


//                try {
//                    con.close();
//                } catch (SQLException e) {  System.err.println("Error DB " + e );}

            }
        }
        catch(SQLException e){
            logger.error(e);
            System.err.println("Error DB " + e);
            logger.traceExit(officePerson);

//            try {
//                con.close();
//            } catch (SQLException ex) {  System.err.println("Error DB " + ex );}

            throw new RepositoryException("Office person not found");
        }
        logger.traceExit(officePerson);
        return officePerson;
    }



    @Override
    public Iterable<OfficePerson> findAll() {
        logger.traceEntry();
        Connection con = dbUtils.getConnection();
        List<OfficePerson> officePeople = new ArrayList<>();
        try(PreparedStatement preStmt = con.prepareStatement("select * from OfficePeople")){
            try(ResultSet result = preStmt.executeQuery()){
                while(result.next()){
                    long id = result.getInt("id");
                    String username = result.getString("username");
                    String password = result.getString("password");
                    officePeople.add(new OfficePerson(id,username,password));
                }

//                try {
//                    con.close();
//                } catch (SQLException e) {  System.err.println("Error DB " + e );}

            }
        }
        catch(SQLException e){
            logger.error(e);
            System.err.println("Error DB " + e);
            logger.traceExit(officePeople);

//            try {
//                con.close();
//            } catch (SQLException ex) {  System.err.println("Error DB " + ex );}

            throw new RepositoryException("Find All Failed");
        }
        logger.traceExit(officePeople);
        return officePeople;
    }

    @Override
    public OfficePerson save(OfficePerson entity) {
        logger.traceEntry("saving task {}", entity);
        Connection con = dbUtils.getConnection();
        try(PreparedStatement preStmt = con.prepareStatement("insert into OfficePeople(username, password) values(?,?) ",
                PreparedStatement.RETURN_GENERATED_KEYS)){
            preStmt.setString(1,entity.getUsername());
            preStmt.setString(2,entity.getPassword());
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

            throw new RepositoryException("Error Saving Office Person");
        }
        logger.traceExit();
        return entity;
    }

    @Override
    public OfficePerson delete(Long aLong) {
        logger.traceEntry("deleting task {}", aLong);
        OfficePerson officePerson = findOne(aLong);
        Connection con = dbUtils.getConnection();
        try(PreparedStatement preStmt = con.prepareStatement("delete from OfficePeople where id=?")){
            preStmt.setLong(1,aLong);
            int result = preStmt.executeUpdate();
            logger.traceExit("Deleted {} instances", result);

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

            throw new RepositoryException("Error Deleting Office Person");
        }
        logger.traceExit();
        return officePerson;
    }

    @Override
    public OfficePerson update(OfficePerson entity) {
        logger.traceEntry("updating task {}", entity);
        Connection con = dbUtils.getConnection();
        try(PreparedStatement preStmt = con.prepareStatement("update OfficePeople set username=?, password=? where id=?;")){
            preStmt.setString(1,entity.getUsername());
            preStmt.setString(2,entity.getPassword());
            preStmt.setLong(3,entity.getId());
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
