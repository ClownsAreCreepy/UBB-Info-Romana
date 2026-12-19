package repository;

import domain.Entity;
import db_utils.JdbcUtils;

import java.util.Properties;

public abstract class DBRepository<ID, E extends Entity<ID>> implements Repository<ID, E>{
    protected JdbcUtils jdbcUtils;

    public DBRepository(Properties properties) {
        this.jdbcUtils = new JdbcUtils(properties);
    }
}
