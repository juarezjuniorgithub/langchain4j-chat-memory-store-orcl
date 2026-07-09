package com.oracle.dev.jdbc.langchain4j;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;
import javax.sql.DataSource;

import oracle.net.nt.TimeoutInterruptHandler;
import oracle.ucp.UniversalConnectionPoolException;
import oracle.ucp.admin.UniversalConnectionPoolManager;
import oracle.ucp.admin.UniversalConnectionPoolManagerImpl;
import oracle.ucp.jdbc.PoolDataSource;
import oracle.ucp.jdbc.PoolDataSourceFactory;

public class OracleDbUtils {

  // JDBC connection details
  private final static String URL = System.getenv("DB_URL");
  private final static String USERNAME = System.getenv("DB_USERNAME");
  private final static String PASSWORD = System.getenv("DB_PASSWORD");
  private final static String POOL_NAME = "langchain4j-chat-memory-store-orcl";

  private static PoolDataSource pooledDataSource;

  public static Connection getConnectionFromPooledDataSource() throws SQLException {
    return getPooledDataSource().getConnection();
  }

  public static synchronized DataSource getPooledDataSource() throws SQLException {
    validateConnectionEnvironment();
    if (pooledDataSource != null) {
      return pooledDataSource;
    }

    System.setProperty(PoolDataSource.SYSTEM_PROPERTY_ENABLE_SHUTDOWN_HOOK, "false");

    // Create pool-enabled data source instance
    PoolDataSource pds = PoolDataSourceFactory.getPoolDataSource();
    // set connection properties on the data source
    pds.setConnectionPoolName(POOL_NAME);
    pds.setConnectionFactoryClassName("oracle.jdbc.pool.OracleDataSource");
    pds.setURL(URL);
    pds.setUser(USERNAME);
    pds.setPassword(PASSWORD);
    // Configure pool properties with a Properties instance
    Properties prop = new Properties();
    prop.setProperty("oracle.jdbc.vectorDefaultGetObjectType", "String");
    pds.setConnectionProperties(prop);
    // Override any pool properties directly
    pds.setInitialPoolSize(1);
    pds.setMinPoolSize(1);
    pds.setMaxPoolSize(4);
    pds.setInactiveConnectionTimeout(30);
    pds.setTimeoutCheckInterval(5);
    pooledDataSource = pds;
    return pds;
  }

  public static synchronized void shutdownPooledDataSource() {
    if (pooledDataSource == null) {
      return;
    }
    try {
      UniversalConnectionPoolManager manager = UniversalConnectionPoolManagerImpl.getUniversalConnectionPoolManager();
      manager.destroyConnectionPool(pooledDataSource.getConnectionPoolName());
    } catch (UniversalConnectionPoolException e) {
      System.err.println("Warning: could not destroy Oracle UCP pool: " + e.getMessage());
    } finally {
      pooledDataSource = null;
    }
  }

  public static void shutdownForCommandLineExit() {
    shutdownPooledDataSource();
    TimeoutInterruptHandler.stopTimer();
  }

  private static void validateConnectionEnvironment() {
    if (isBlank(URL)) {
      throw new IllegalStateException("Environment variable DB_URL must be set.");
    }
    if (isBlank(USERNAME)) {
      throw new IllegalStateException("Environment variable DB_USERNAME must be set.");
    }
    if (isBlank(PASSWORD)) {
      throw new IllegalStateException("Environment variable DB_PASSWORD must be set.");
    }
  }

  private static boolean isBlank(String value) {
    return value == null || value.isBlank();
  }

}
