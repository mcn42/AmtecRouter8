/*
 *  DBManager.java
 * 
 *   2/8/2010  P Argenio  Remove illegal "enum" keyword
 *  1/29/2010     "       Make JDBC failure non-fatal [SPR-U144]
 * 01/11/2022 BB  UN-2495 update to log4j2
 *
 *  True Info: %W% %G% (%H%) %U%
*/

package com.amtrak.database;

import java.text.*;
import java.io.*;
import java.sql.*;
import java.util.*;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.amtrak.accessmodel.*;
/**
 * Manages the connections to an SQL database, compiles, and executes SQL
 * statements.
 *
 * The DBManager class is a singleton class, which pools connections to
 * the SQL database, compiles and stores SQL statements, and executes
 * the statements on behalf of SQL access models.
 *
 * The class requires that the configuration be loaded into the
 * System.properties.  It uses a configuration file which is documented
 * below to load the properties.
 * 
 * @author: Ron Ploeg
 * 04/29/09 Aarti/Pas    Explicit connect to JDBC driver; enhanced logging & exit if fail
 *
 * Copyright (c) 2000, 2001, 2002
 * Trilobyte Consulting Partners, LLC.
 *
 */
public final class DBManager {

/*

THIS CLASS USES A CONFIGURATION FILE.  
A DOCUMENTED SAMPLE OF THE FILE IS SHOWN BELOW:

##############################################################################
# DATABASE TYPE PARAMETERS
##############################################################################
# The following 2 parameters are required for each database type:
# <database type>.driver=<name of ODBC driver>
# <database type>.defaultURL=<default url text used when invoking the driver>
##############################################################################

# For Sybase databases:
SYBASE.driver=com.sybase.jdbc2.jdbc.SybDriver
SYBASE.defaultURL=sybase:Tds:172.18.60.55:5100?ServiceName=

# For Access databases:
ACCESS.driver=sun.jdbc.odbc.JdbcOdbcDriver
ACCESS.defaultURL=odbc:
##############################################################################


##############################################################################
#LOGICAL DATABASE PARAMETERS
##############################################################################
# The following 4 entries are required for each logical database:
# <logical database name>.externalName=<external or ODBC configuration name>
# <logical database name>.type=<type (must be one of the above database types)
# <logical database name>.user=<user name used when connecting>
# <logical database name>.password=<password user when connecting>
# The following entry is optional for each logical database:
# <logical database name>.URL=<url text used when invoking the driver 
#								for this database>
#
# One set of 4 or 5 entries is required for each logical database.
# Each logical database may contain any number of database tables, views, etc.
##############################################################################
# For the LOOKUP database:
LOOKUP.externalName=TEST-CMR-TABLES
LOOKUP.type=ACCESS
LOOKUP.user=admin
LOOKUP.password=

# For the TVDATA database:
TVDATA.externalName=TEST-CMR-TABLES
TVDATA.type=ACCESS
TVDATA.user=admin
TVDATA.password=

# For the UPDATED_ENTITY database:
UPDATED_ENTITY.externalName=TEST-CMR-TABLES
UPDATED_ENTITY.type=ACCESS
UPDATED_ENTITY.user=admin
UPDATED_ENTITY.password=

# For the CONSTRUCTOR database:
CONSTRUCTOR.externalName=TEST-CMR-TABLES
CONSTRUCTOR.type=ACCESS
CONSTRUCTOR.user=admin
CONSTRUCTOR.password=

# For the EVENT database:
EVENT.externalName=TEST-CMR-TABLES
EVENT.type=ACCESS
EVENT.user=admin
EVENT.password=

# For the WORK database:
WORK.externalName=TEST-CMR-TABLES
WORK.type=ACCESS
WORK.user=admin
WORK.password=

# For the LOG database:
LOG.externalName=TEST-CMR-TABLES
LOG.type=ACCESS
LOG.user=admin
LOG.password=

# For the BVS database:
BVS.externalName=TEST-BVS-TABLES
BVS.type=ACCESS
BVS.user=admin
BVS.password=

# For the CONSOLIDATED database:
CONSOLIDATED.externalName=CDB_DEV
CONSOLIDATED.type=SYBASE
CONSOLIDATED.user=rploeg
CONSOLIDATED.password=rploeg
CONSOLIDATED.URL=sybase:Tds:172.18.60.55:5100?ServiceName=
##############################################################################
*/	

	private static final int MAX_STATEMENT_RETRIES = 3;
	private static final int VENDOR_CONNECTION_DOWN_ERROR_CODE = -1302;
	private static final int VENDOR_DUPLICATE_KEY_ERROR_CODE = -1605;

	// constants used in the configuration file
	private static final String EXTERNAL_NAME = "externalName";
	private static final String USER = "user";
	private static final String PASSWORD = "password";
	private static final String TYPE = "type";
	private static final String DRIVER = "driver";
	private static final String DEFAULT_URL = "defaultURL";
	private static final String URL = "URL";
	private static final String EMPTY_STRING = "";
	
	// me (the ONLY instance 
	private static DBManager instance = new DBManager();
	
	// stored data about databases, connections, SQL statements
	private Map databaseTable = new HashMap();
	private Hashtable connectionTable = new Hashtable();
	private Hashtable statementTable = new Hashtable();
	
	// a logger for me
	private static Logger logger = LogManager.getLogger(DBManager.class.getName());

	// inner classes
	private class StatementTableEntry {
		private String SQLSource;
		private String logicalDatabaseName;
		private boolean hasParams;
		private PreparedStatement preparedStatement;
		private long numberOfExecutions=0L;
		private long numberOfFailures=0L;
		private long elapsedTimeOfExecution=0L;
		private long maxElapsedTime=-1L;

		StatementTableEntry(String mySource, String myLogicalDatabaseName, boolean paramsFlag) {
			SQLSource = mySource;
			logicalDatabaseName = myLogicalDatabaseName;
			hasParams = paramsFlag;
			preparedStatement = null;
		};
	};

	private class DatabaseParams {
		private String logicalDatabaseName;
		private String externalDatabaseName;
		private String userName;
		private String password;
		private String driverName;
		private String URLText;

		DatabaseParams (String myLogicalDBName, String myExternalDBName, String myUserName, String myPassword, String myDriverName, String myURLText) {
			logicalDatabaseName = myLogicalDBName;
			externalDatabaseName = myExternalDBName;
			userName = myUserName;
			password = myPassword;
			driverName = myDriverName;
			URLText = myURLText;
		};
	};
	
/**
 * DatabaseConnectionManager constructor.  
 *
 * Note that this is a private constructor to enforce the singleton pattern.
 * Other classes should use the static method getDBManger() to retrieve
 * the one instance of this class.
 *
 */
private DBManager() {
	super();
}
/**
 * Adds the parameters for a connection to the list of connections.
 *
 * @param myLogicalDBName java.lang.String
 * @param myExternalDBName java.lang.String
 * @param myUserName java.lang.String
 * @param myPassword java.lang.String
 * @param myDriverName java.lang.String
 * @param myURLText java.lang.String
 */
public void addConnection(String myLogicalDBName, 
						  String myExternalDBName, 
						  String myUserName, 
						  String myPassword, 
						  String myDriverName, 
						  String myURLText) throws DataAccessException  {

	// set the allowed defaults to empty strings if null
	if (myUserName==null) myUserName = "";
	if (myPassword==null) myPassword = "";

	// throw an acception for any unallowed nulls
	if (myLogicalDBName==null) throw new DataAccessException("Logical name cannot be null");
	if (myExternalDBName==null) throw new DataAccessException("External name cannot be null");
	if (myDriverName==null) throw new DataAccessException("Driver name cannot be null");	
	if (myURLText==null) throw new DataAccessException("URL cannot be null");

	// create an entry and add it to the table.
	DatabaseParams db = new DatabaseParams(myLogicalDBName,
												   myExternalDBName,
												   myUserName,
												   myPassword,
												   myDriverName,
												   myURLText);

	// initialize it
	databaseTable.put(myLogicalDBName, db);

	try {
		initJDBCConnection(myLogicalDBName);
	} catch (DataAccessException dae) {
		databaseTable.remove(myLogicalDBName);
		throw dae;
	}


}
/**
 * Stores an SQL statement in the statementTable hashTable.
 *
 * Stores the statement in a hashtable (which allow them to be prepared or compiled once, and
 * executed manytimes).  Uses the passed className (typically the AccessModel class name) and
 * the statement name to generate a unique hash key.
 *
 * @return boolean - always returns true.
 * @param className java.lang.String - the name of the access model class.
 * @param name java.lang.String - the statement name.
 * @param SQLSource java.lang.String - the source for the statement.
 * @param database java.lang.String - the name of the database the statement refers to.
 */
public boolean addSQLStatement(String className, String statementName, String SQLSource, String logicalDatabaseName) {

	boolean hasParams = false;
	if (SQLSource.lastIndexOf("?") > 0) {
		hasParams = true;
	}
		
	StatementTableEntry s = new StatementTableEntry(SQLSource, logicalDatabaseName, hasParams);

	// add only if entry does not already exist
	if (statementTable.get(className + "." + statementName) == null) {
		statementTable.put(className + "." + statementName, s);
	}
	
	return true;
}
/**
 * Closes all prepared statements and connections.
 */
public void closeAll() {
	Enumeration e = statementTable.elements();
	while (e.hasMoreElements()) {
		StatementTableEntry s = (StatementTableEntry) e.nextElement();
		if (s.preparedStatement != null) {
			try {
				s.preparedStatement.close();
			}
			catch (SQLException exc) {
				System.out.println ("Error closing prepared statement: " + exc.getMessage());
			}
		}
	}
	e = connectionTable.elements();
	int i = 0;
	while (e.hasMoreElements()) {
		Connection c = (Connection) e.nextElement();
		try {
			c.close();
		}
		catch (SQLException exc) {
			System.out.println ("Error closing database connection: " + exc.getMessage());
		}
	}
}
/**
 * Insert the method's description here.
 * Creation date: (12/17/2002 3:00:16 PM)
 * @param logicalDatabaseName java.lang.String
 */
public void commit(String logicalDatabaseName) throws DataAccessException {
	try {
		getConnection(logicalDatabaseName).commit();
	}
	catch (Exception e) {
		throw new DataAccessException("Unable to commit transaction on database: " + logicalDatabaseName + ": " + e.getMessage());
	}
}
/**
 * Dumps the statitics for each statement executed.
 * @param outFile java.io.PrintStream
 */
public void dumpStatistics(PrintStream outFile) {

	Enumeration sEnum = statementTable.elements();
	outFile.println("Statement,Executions,Failures,Elapsed,Average,Maximum");

	// 0.0 format
	NumberFormat f11 = NumberFormat.getInstance();
	f11.setMinimumFractionDigits(1);
	f11.setMaximumFractionDigits(1);
	f11.setMinimumIntegerDigits(1);

	// 0 format
	NumberFormat f10 = NumberFormat.getInstance();
	f10.setMinimumFractionDigits(0);
	f10.setMaximumFractionDigits(0);
	f10.setMinimumFractionDigits(1);
	

	while (sEnum.hasMoreElements()) {
		StatementTableEntry s = (StatementTableEntry) sEnum.nextElement();
		if (s.numberOfExecutions>0) {
			float total = ((float) s.elapsedTimeOfExecution);
			float average = total / ((float) s.numberOfExecutions);
			float max = (float) s.maxElapsedTime;
			total /= 1000f;
			outFile.println("\"" + s.SQLSource + "\"," +
				            "\"" + f10.format(s.numberOfExecutions) + "\"," +
				            "\"" + f10.format(s.numberOfFailures) + "\"," +
				            "\"" + f11.format(total) + "\"," +
				            "\"" + f11.format(average) + "\"," +
				            "\"" + f11.format(max) + "\"");
		}
	}
	
}
/**
 * Executes a batch SQL statement (which can have multiple standard SQL statements).
 *
 * Executes a batch SQL statement to insert or delete multiple records.  The statement is retrieved from the
 * statement table.  If executing for the first time, it is prepared (compiled), and the prepared version is
 * stored in the table for future reference.  The statement is then executed.
 *
 * @param className java.lang.String - the name of the access model class.
 * @param statementName java.lang.String - the name of the statement.
 * @param paramsVector ArrayList - a list of parameter list4s used to execute the statement.  Each entry in the
 *    paramsVector list is another list, which corresponds to the values to be used in executing the statement once.
 * @exception com.amtrak.business.DataAccessException Thrown if any error occurs that prevents the statement from being executed.
 */
public void executeBatchSQLStatement(String className, String statementName, ArrayList paramsVector) throws DataAccessException {

	String lookupName = className + "." + statementName;
	StatementTableEntry s = (StatementTableEntry) statementTable.get(lookupName);
	if (s==null) {
		throw new DataAccessException("SQL Statement " + lookupName + " does not exist", 
																		 DataAccessException.INTERNAL_ACCESS_MODEL_ERROR);
	}
	

	if (s.preparedStatement == null) {
		try {
			DBManager dbManager = DBManager.getDBManager();
			Connection c = dbManager.getConnection(s.logicalDatabaseName);
			c.setAutoCommit(false);
			s.preparedStatement = c.prepareStatement(s.SQLSource);
		}
		catch (SQLException SQLe) {
			s.numberOfFailures++;
			throw new DataAccessException("Error preparing statement " + lookupName + " " + SQLe.getMessage(), SQLe);
		}
		catch (Exception e) {
			s.numberOfFailures++;
			throw new DataAccessException("Error preparing statement " + lookupName + " " + e.getMessage(), 
																				DataAccessException.INTERNAL_ACCESS_MODEL_ERROR);
		}
	}

	try {
		if (s.hasParams == true) {
			s.preparedStatement.clearParameters();
		}

		for (int j=0;j<paramsVector.size(); j++) {
			Vector params = (Vector) paramsVector.get(j);
			for (int i=0; i<params.size(); i++) {
				s.preparedStatement.setObject(i+1, params.elementAt(i));
			}
			s.preparedStatement.addBatch();
		}
	}
	catch (SQLException e) {
		throw new DataAccessException("Error setting parameters on SQL statement: " +
			                                                             lookupName + ": " + 
			                                                             e.getMessage() + ": " + 
			                                                             e.getSQLState() + " " + 
			                                                             e.getErrorCode(), 
			                                                             e);
	}
	int i=0;
	boolean success = false;
	while (!success) {
		long startMilles = System.currentTimeMillis();
		s.numberOfExecutions++;

		try {
			System.out.println ("Invoking executeBatch()");
			int[] upCounts = s.preparedStatement.executeBatch();
			Connection c = getDBManager().getConnection(s.logicalDatabaseName);
			c.commit();
			success = true;
		}
		catch (SQLException e) {
			if (e.getErrorCode() != VENDOR_CONNECTION_DOWN_ERROR_CODE) {
				throw new DataAccessException("Error executing SQL statement: " + 
					                                                              lookupName + ": " + 
					                                                              e.getMessage() + ": " + 
					                                                              e.getSQLState() + " " + 
					                                                              e.getErrorCode(), 
					                                                              e);
			}
			if (i++>MAX_STATEMENT_RETRIES) {
				resetConnection(s.logicalDatabaseName);
				throw new DataAccessException("Error executing SQL statement: " +
																				 lookupName + ": " + 
																				 e.getMessage() + ": " + 
																				 e.getSQLState() + " " + 
																				 e.getErrorCode(), 
																				 e);
			}
		}
		catch (Exception e) {
			throw new DataAccessException("Error executing SQL statement: " + lookupName + ": " + e.getMessage(), 
																			DataAccessException.INTERNAL_ACCESS_MODEL_ERROR);
		
		}
		finally {
			long elapsed = System.currentTimeMillis() - startMilles;
			if (elapsed>s.maxElapsedTime) {
				s.maxElapsedTime = elapsed;
			}
			s.elapsedTimeOfExecution += elapsed;
		}
	}
	return;
	
}
/**
 * Executes a "query" type command.
 *
 * Executes a query (select) statement that returns a result set.  Looks the statement in the statementTable hash table,
 * prepares it if necessary (only required for the first call to this function for this statement), and executes it,
 * returning a result set.
 *
 * @return java.sql.ResultSet - the result of the query. 
 * @param className java.lang.String - the name of the access model.
 * @param statementName java.lang.String - the name of the statement.
 * @param params java.util.Vector - a list of values to be used in the query.
 * @exception com.amtrak.business.DataAccessException Thrown if the statement cannot be executed for any reason.
 */
public ResultSet executeSQLQuery(String className, String statementName, ArrayList params) throws DataAccessException {

	ResultSet resultSet = null;
	
	String lookupName = className + "." + statementName;
	StatementTableEntry s = (StatementTableEntry) statementTable.get(lookupName);
	if (s==null) {
		throw new DataAccessException("SQL Statement " + lookupName + " does not exist",
			                                                             DataAccessException.INTERNAL_ACCESS_MODEL_ERROR);
	}

	if (s.preparedStatement == null) {
		try {
			DBManager dbManager = DBManager.getDBManager();
			Connection c = dbManager.getConnection(s.logicalDatabaseName);
			s.preparedStatement = c.prepareStatement(s.SQLSource);
		}
		catch (Exception e) {
			throw new DataAccessException("Error preparing statement " + lookupName + " " + e.getMessage(), 
																			DataAccessException.INTERNAL_ACCESS_MODEL_ERROR);
		}
	}

	try {
		
		if (s.hasParams == true) {
			s.preparedStatement.clearParameters();
		}
	
		if (params != null) {
			for (int i=0; i<params.size(); i++) {
				// blobs and clobs are treated differently
				Object o = params.get(i);
				int paramX = i+1;
				if (o instanceof byte[]) {
					byte[] bArray = (byte[]) o;
					java.io.ByteArrayInputStream is = new java.io.ByteArrayInputStream(bArray);
					s.preparedStatement.setBinaryStream(paramX, is, bArray.length);
				} else if (o instanceof NullableSQLObject) {
					NullableSQLObject nso = (NullableSQLObject) o;
					if (nso.getValue() == null) {
						s.preparedStatement.setNull(paramX, nso.getSqlType());
					} else {
						s.preparedStatement.setObject(paramX, nso.getValue());
					}
				} else {
					s.preparedStatement.setObject(paramX, o);
				}

			}
		}
	}
	catch (SQLException e) {
		throw new DataAccessException("Error setting parameters on SQL query: " + 
			                                                             lookupName + ": " + 
			                                                             e.getMessage() + ": " + 
			                                                             e.getSQLState() + " " + 
			                                                             e.getErrorCode(), 
			                                                             e);
	}
	int i=0;
	boolean success = false;
	
	while (!success) {
		long startMilles = System.currentTimeMillis();
		s.numberOfExecutions++;
		try {
			resultSet = s.preparedStatement.executeQuery();
			success = true;
		}
		catch (SQLException e) {
			s.numberOfFailures++;
			if (e.getErrorCode() != VENDOR_CONNECTION_DOWN_ERROR_CODE) {
				throw new DataAccessException("Error executing SQL query: " + 
																				  lookupName + ": " + 
																				  e.getMessage() + ": " + 
																				  e.getSQLState() + " " + 
																				  e.getErrorCode(), e);
			}
			if (i++>MAX_STATEMENT_RETRIES) {
				resetConnection(s.logicalDatabaseName);
				throw new DataAccessException("Error executing SQL query: " + 
																				  lookupName + ": " + 
																				  e.getMessage() + ": " + 
																				  e.getSQLState() + " " + 
																				  e.getErrorCode(), e);
			}
		} catch (Exception e) {
			resetConnection(s.logicalDatabaseName);
			throw new DataAccessException("Unexpected exception: " +
			                               e.getClass().getName() +
			                               " caught during query: " +
			                               e.getMessage());
		}
		finally {
			long elapsed = System.currentTimeMillis() - startMilles;
			if (elapsed>s.maxElapsedTime) {
				s.maxElapsedTime = elapsed;
			}
			s.elapsedTimeOfExecution += elapsed;
		}
	}

	return resultSet;
	
}
/**
 * Executes a "update" type command.
 *
 * Executes a update (insert, delete, update) statement that returns a result set.  Looks the statement in the statementTable hash table,
 * prepares it if necessary (only required for the first call to this function for this statement), and executes it,
 * returningthe number of affected rows.
 *
 * @return int - the number of rows affected.. 
 * @param className java.lang.String - the name of the access model.
 * @param statementName java.lang.String - the name of the statement.
 * @param params java.util.Vector - a list of values to be used in the execution of the statement.
 * @exception com.amtrak.business.DataAccessException Thrown if the statement cannot be executed for any reason.
 * */
public int executeSQLUpdate(String className, String statementName, ArrayList params) throws DataAccessException {

	int updateCount = 0;
	int i =0;
	
	String lookupName = className + "." + statementName;
	StatementTableEntry s = (StatementTableEntry) statementTable.get(lookupName);
	if (s==null) {
		throw new DataAccessException("SQL Statement " + lookupName + " does not exist",
			         													 DataAccessException.INTERNAL_ACCESS_MODEL_ERROR);
	}

	if (s.preparedStatement == null) {
		try {
			DBManager dbManager = DBManager.getDBManager();
			Connection c = dbManager.getConnection(s.logicalDatabaseName);
			s.preparedStatement = c.prepareStatement(s.SQLSource);
		}
		catch (Exception e) {
			throw new DataAccessException("Error preparing statement " + lookupName + " " + e.getMessage());
		}
	}

	try {
		if (s.hasParams == true) {
			s.preparedStatement.clearParameters();
		}
	
		if (params != null) {
			for (i=0; i<params.size(); i++) {
				// blobs and clobs are treated differently
				Object o = params.get(i);
				int paramIndex = i+1;
				if (o instanceof byte[]) {
					byte[] bArray = (byte[]) o;
					java.io.ByteArrayInputStream is = new java.io.ByteArrayInputStream(bArray);
					s.preparedStatement.setBinaryStream(paramIndex, is, bArray.length);
				} else if (o instanceof NullableSQLObject) {
					NullableSQLObject nso = (NullableSQLObject) o;
					if (nso.getValue() == null) {
						s.preparedStatement.setNull(paramIndex, nso.getSqlType());
					} else {
						s.preparedStatement.setObject(paramIndex, nso.getValue());
					}
				} else {
					s.preparedStatement.setObject(paramIndex, o);
				}
			}
		}
	}
	catch (SQLException e) {
		throw new DataAccessException("Error setting parameters on SQL update statement: " +
																		 "param(0-based): " + i + " " +	
			                                                             lookupName + ": " + 
			                                                             e.getMessage() + ": " + 
			                                                             e.getSQLState() + " " + 
			                                                             e.getErrorCode(), e);
	}
	catch (ClassCastException cce) {
		throw new DataAccessException("Cast error setting parameters on SQL update statement: " +
			                                                             lookupName + ": " + 
			                                                             cce.getMessage(),
			                                                             DataAccessException.PARAMETER_ERROR);
	}
	catch (ArrayIndexOutOfBoundsException aiobe) {
		throw new DataAccessException ("Array index out of bounds error setting parameters on SQL update statement: " +
			                                                             lookupName + ": " + 
			                                                             aiobe.getMessage(),
			                                                             DataAccessException.PARAMETER_ERROR);
	}
			
			                                                            
	i=0;
	boolean success = false;
	while (!success) {
		long startMilles = System.currentTimeMillis();
		s.numberOfExecutions++;
		try {
			updateCount = s.preparedStatement.executeUpdate();
			success = true;
		}
		catch (SQLException e) {
			s.numberOfFailures++;
			if (e.getErrorCode() != VENDOR_CONNECTION_DOWN_ERROR_CODE) {
				throw new DataAccessException("Error executing SQL update: " + lookupName + ": " + e.getMessage() + ": " + e.getSQLState() + " " + e.getErrorCode(), e.getErrorCode());
			}
			if (i++>MAX_STATEMENT_RETRIES) {
				resetConnection(s.logicalDatabaseName);
				throw new DataAccessException("Error executing SQL update: " + lookupName + ": " + e.getMessage() + ": " + e.getSQLState() + " " + e.getErrorCode(), e.getErrorCode());
			}
		} catch (Exception e) {
			resetConnection(s.logicalDatabaseName);
			throw new DataAccessException("Unexpected exception: " +
								   e.getClass().getName() +
								   " caught during update: " +
								   e.getMessage());
		}

		finally {
			long elapsed = System.currentTimeMillis() - startMilles;
			if (elapsed>s.maxElapsedTime) {
				s.maxElapsedTime = elapsed;
			}
			s.elapsedTimeOfExecution += elapsed;
		}

	}

	return updateCount;
	
}

/**
 * Looks up the connection to a database.
 *
 * Looks the connection up in the connectionTable hash table.  If it is not there,
 * attempts to create a new connection.  There is one connection active per
 * database - keyed by logicalDatabaseName.
 *
 * @return java.sql.Connection - the connection.
 * @param logicalDatabaseName java.lang.String - the name of the database.
 * @throws Exception - thrown if any error occurs.
 */
public Connection getConnection(String logicalDatabaseName) throws DataAccessException {
	Connection newConnection = (Connection)connectionTable.get(logicalDatabaseName);
	if (newConnection != null) {
		// we have a connection  - make sure it isn't closed 
		//   (mysql closes connections after 8 hours of inactivity)
		try {
			if (newConnection.isClosed()) {
				logger.info("Connection to " +
				            logicalDatabaseName +
				            " closed by Database");
				resetConnection(newConnection, logicalDatabaseName);
				newConnection = null;
			}
		} catch (SQLException sqe) {
			try {
				// can't check state, assume that it is closed and reconnect.
				logger.info("Closing connection to " +
							logicalDatabaseName + 
							" due to " +
							sqe.getMessage());
				resetConnection(newConnection, logicalDatabaseName);
			} catch (Exception e) {};
			newConnection = null;
		}
	}
	
	// if we don't have a connection, create it.
	if (newConnection == null) {
		// attempt a new connection
		try {
			newConnection = initJDBCConnection(logicalDatabaseName);
		}
		catch (Exception e) {
			throw new DataAccessException (e.getMessage()); 
		}
		connectionTable.put(logicalDatabaseName, newConnection);
	}
	return newConnection;
}
/**
 * Gets the instance of this class.
 *
 * Part of the singleton pattern, returns the only allowed instance of
 * this class.  Static function.
 *
 * @return DBManger - the database connection manager.
 */
public static DBManager getDBManager() {
	return instance;
}
/**
 * Gets a unique instance o
 *
 * @return DBManager - the database connection manager
 */
public static DBManager getInstance() {
	return instance;
}
/**
 * Initializes a JDBC connection.
 *
 * Using the passed name, this method gets the database information from the databaseTable.  It then
 * creates and instance of the database driver to insure that the class can be loaded.  It then builds
 * a URL to do the connection, and attempts the connection.
 *
 * @param String myLogicalDatabaseName - the database name.
 * @returns Connection - an SQL connection object.
 * @throws DataAccessException - thrown if a connection can not be established for any reason.
 */
private synchronized Connection initJDBCConnection(String myLogicalDatabaseName) throws DataAccessException {

	DatabaseParams db = (DatabaseParams) databaseTable.get(myLogicalDatabaseName);
	if (db==null) {
		db = obtainDatabaseParams(myLogicalDatabaseName);
		if (db != null) {
			databaseTable.put(myLogicalDatabaseName, db);
		}
	}
	if (db == null) {	
		throw new DataAccessException ("Database name not found: " + myLogicalDatabaseName, DataAccessException.INTERNAL_ACCESS_MODEL_ERROR);
	}

	try {
		Class.forName(db.driverName);
	}
	catch (ClassNotFoundException e) {
		throw new DataAccessException ("Database " + myLogicalDatabaseName + " driver class not loaded: " + db.driverName + ": "  + e.getMessage(),
			                                                              DataAccessException.INTERNAL_ACCESS_MODEL_ERROR);
	}
	// create a connection
	Connection connection = null;
	String url = "jdbc:" + db.URLText + db.externalDatabaseName;

	// Connect to the JDBC MySql Driver [SPR-5: 4/29/09]
	try {
	   Class.forName(db.driverName).newInstance();
	   logger.info("Connected to JDBC MySql driver");
	} catch (Exception ex) {
	   logger.info("Error: Cannot connect to JDBC MySql driver");
	   logger.info("Have you set /usr/local/mysqlcfg/JDBC in your CLASSPATH?");
	}

	try {
		connection = DriverManager.getConnection(url, db.userName, db.password);
		logger.info("Connected to " + myLogicalDatabaseName + " " + url);
	}
	catch (SQLException e) {
	   logger.info("Error: Unable to create JDBC Connection for " + myLogicalDatabaseName + ": " + e.getMessage() + " SQLstate= " + e.getSQLState());
           throw new DataAccessException ("Unable to create JDBC Connection for " + myLogicalDatabaseName + ": " + e.getMessage() + " SQLstate= " + e.getSQLState(), e);
	}
	// SPR-U144: the above 2 errors cannot be fatal since
	//           the PC router does not use/need MySql
        // Still re-throw exception in case it is a real error
        
	return connection;
}
/**
 * Returns true if the passed SQL error code indicates a duplicate key.
 *
 * @return boolean - true, the error code indicates a duplicate key problem.
 * @param errorCode int - the SQL error code.
 */
public static boolean isDuplicateKeyError(int errorCode) {
	if (errorCode == VENDOR_DUPLICATE_KEY_ERROR_CODE) {
		return true;
	}
	return false;
}
/**
 * Reads the values required to specify an database from the System properties.
 *
 * Specifically, this function retrieves the following properties from the System properties:
 *   {name}.EXTERNAL_NAME
 *   {name}.USER
 *   {name}.PASSWORD
 *   {name}.TYPE
 *   {name},URL (Constant text portion of the URL)
 *   {name}.DRIVER
 *
 * @return com.x.database.DBManager.DatabaseTableEntry - the entry, if found and/or created.  Null if
 *   the entry can not be created due to missing properties.
 * @param logicalDatabaseName java.lang.String - the logical database name.
 */
private DBManager.DatabaseParams obtainDatabaseParams(String logicalDatabaseName) {
	String externalName = System.getProperty(logicalDatabaseName + "." + EXTERNAL_NAME);
	if (externalName != null) {
		String user = System.getProperty(logicalDatabaseName + "." + USER);
		if (user == null) user = EMPTY_STRING;
		String password = System.getProperty(logicalDatabaseName + "." + PASSWORD);
		if (password == null) password = EMPTY_STRING;
		String type = System.getProperty(logicalDatabaseName + "." + TYPE);
		if (type != null) {
			String url = System.getProperty(logicalDatabaseName + "." + URL);
			if (url == null) {
				url = System.getProperty(type + "." + DEFAULT_URL);
			}
			if (url != null) {
				String driver = System.getProperty(type + "." + DRIVER);
				if (driver != null) {
					return new DatabaseParams( logicalDatabaseName
											 	 , externalName
											 	 , user
											 	 , password
											 	 , driver
											 	 , url);
				}
			}
		}
	}
	return null;
}
/**
 * Resets the connection to the specified database.
 *
 * @param databaseName java.lang.String - the database name.
 */
private synchronized void resetConnection(Connection connection, String myLogicalDatabaseName) {
	// reset all prepared statements using this database name
	Enumeration e = statementTable.elements();
	while (e.hasMoreElements()) {
		StatementTableEntry s = (StatementTableEntry)e.nextElement();
		if (s.logicalDatabaseName.equals(myLogicalDatabaseName)) {
			s.preparedStatement = null; // cause the prepared statement to be regenerated
		}
	}
	try {
		connection.close();
	} catch (Exception ex) {};
	connectionTable.remove(myLogicalDatabaseName); // cause the connection to be re-tried on next use
}

/**
 * Resets the connection to the specified database.
 *
 * @param databaseName java.lang.String - the database name.
 */
public synchronized void resetConnection(String myLogicalDatabaseName) {
	// reset all prepared statements using this database name
	Connection c;
	try {
		c = getConnection(myLogicalDatabaseName);
	} catch (Exception ex) {
		return;
	};
	resetConnection(c, myLogicalDatabaseName); // cause the connection to be re-tried on next use
}
/**
 * Insert the method's description here.
 * Creation date: (12/17/2002 3:00:16 PM)
 * @param logicalDatabaseName java.lang.String
 */
public void rollback(String logicalDatabaseName) throws DataAccessException {
	try {
		getConnection(logicalDatabaseName).rollback();
	}
	catch (Exception e) {
		throw new DataAccessException("Unable to rollback transaction on database: " + logicalDatabaseName + ": " + e.getMessage());
	}
}
/**
 * Sets the autocommit value for the connection.  Will retry once by closing the connection
 * if the connection fails.
 * 
 * @param logicalDatabaseName java.lang.String
 * @param value boolean
 */
public void setAutoCommit(String logicalDatabaseName, boolean value) throws DataAccessException {
	try {
		getConnection(logicalDatabaseName).setAutoCommit(value);
	}
	catch (Exception e) {
		resetConnection(logicalDatabaseName);
		try {
			getConnection(logicalDatabaseName).setAutoCommit(value);
		} catch (Exception e1) {
			throw new DataAccessException("Unable to set autocommit flag on database: " + 
									   logicalDatabaseName + ": " + 
									   e.getMessage());
		}
	}
}
/**
 * Loads the system properties from the specified file.
 *
 * @param filename java.lang.String - the name of the file containing the properties.
 * @exception com.amtrak.accessmodel.DataAccessException Thrown if the file does not exist or
 *   is in the incorrect format.
 */
public void setDBConfigFile(String filename) throws DataAccessException {
	File f = new File(filename);
	if (f.exists() == false) {
		throw new DataAccessException ("Database configuration file not found: " + filename);
	}
	
	try {
		Properties props = new Properties();
		props.load(new BufferedInputStream(new FileInputStream(filename)));
		Enumeration pEnum = props.propertyNames();
		while (pEnum.hasMoreElements()) {
			String key = (String) pEnum.nextElement();
			if (System.getProperties().getProperty(key) == null) {
				System.getProperties().setProperty(key, props.getProperty(key));
			}
		}
	}
	catch (IOException e) {
		throw new DataAccessException ("Error reading database configuration file: " + filename);
	}
	
}
}
