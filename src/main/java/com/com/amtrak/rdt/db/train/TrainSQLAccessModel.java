package com.amtrak.rdt.db.train;

import com.amtrak.rdt.database.*;
import com.amtrak.accessmodel.*;

import java.sql.*;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.*;
/**
 * Represents the Train table in the RDT SQL database.
 * Creation date: (12/11/2002 11:47:10 AM)
 * @author: 
 */
public class TrainSQLAccessModel
	extends com.amtrak.accessmodel.SQLAccessModel
	implements TrainAccessModel {
	private static final String logicalDatabaseName = AccessModelFactory.RDT_DATABASE_LOGICAL_NAME;
	private static final String tableName = "Train";
	private static final String columnNames = "Train.TrainId, UniqueTrainId, TrainName, RRAbbr, Dir, RunDate, TrainType";
	private static final String[][] SQLStatements =
		{ { "selectAll", "" +
				"SELECT " + columnNames + " FROM " + tableName }, 
		  {	"selectByTrainNameRRRunDate",
				"SELECT "
					+ columnNames
					+ " FROM "
					+ tableName
					+ " WHERE TrainName = ? AND RRAbbr = ? AND RunDate = ?" },
		  {	"selectTrain",
				  "SELECT "
					  + columnNames
					  + " FROM "
					  + tableName
					  + " WHERE UniqueTrainId = ? " },
		  {"selectTrainByNameRR",
				"SELECT "
					+ columnNames
					+ " FROM "
					+ tableName
					+ " WHERE TrainName = ? AND RRAbbr = ?" },
		  {	"deleteTrain", 
				"DELETE FROM " + tableName + " WHERE TrainId = ?" }, 
		  {	"add", 
				"INSERT INTO " + tableName + " (" + columnNames + ") VALUES (?,?,?,?,?,?,?)" },
		  {	"selectMaxTrainId", "" +
		  		"SELECT MAX(trainId) AS ans FROM " + tableName },
		  {	"updateLastUpdateTime", 
				"UPDATE RouterUpdate SET UpdateTime = ?" },
		  { "selectOlderThan",
		  		"SELECT "
		  			+ columnNames 
		  			+ " FROM "
		  			+ tableName
		  			+ " WHERE RunDate <= ?"

		  },
		  { "selectPendingReport",
		  		"SELECT "
		  			+ columnNames
		  			+ " FROM "
		  			+ tableName 
		  			+", ReportedTrain"
		  			+ " WHERE TrainName = ? AND RRAbbr = ?"
		  }
		};

private static int nextTrainId = -1;
/**
 * TrainSQLAccessModel constructor comment.
 */
public TrainSQLAccessModel(AccessModelFactory factory) {
	super();
	initialize();
	// prime the pump.
	try {
		getNextTrainId();
	} catch (DataAccessException dae) {
		getLogger().error("Unable to get the next train id to prime the pump", dae);
	}

}
/**
 * Abstract method to convert a row in a workset to a business object.
 *
 * Derived classes override this method to create the appropriate business object
 * from the current row in the result set.  Typically, this requires extracting each
 * field by column name and setting the appropriate field or property in the
 * business object.
 *
 * @return com.amtrak.business.BusinessObject - the converted object.
 * @param resultSet java.sql.ResultSet - an SQL result set positioned to the row to
 *     be converted.
 */
protected com.amtrak.business.BusinessObject convertCurrentRecord(java.sql.ResultSet resultSet) {
	Train t = new Train();
	try {
		t.setTrainId(new Integer(resultSet.getInt("TrainId")));
		t.setUniqueTrainId(resultSet.getString("UniqueTrainId"));
		t.setTrainName(resultSet.getString("TrainName"));
		t.setRrAbbr(resultSet.getString("RRAbbr"));
		t.setDir(resultSet.getString("Dir"));
		t.setRunDate(resultSet.getTimestamp("RunDate"));
		t.setTrainType(resultSet.getString("TrainType"));
	} catch (SQLException e) {
		getLogger().error(e.getMessage() + ", error code: " + e.getErrorCode());
	}
	return t;
}
/**
 * Delete the train.
 * Creation date: (12/11/2002 11:47:10 AM)
 * @param trainId Integer
 */
public void deleteTrain(Integer trainId) throws com.amtrak.accessmodel.DataAccessException {
	params.clear();
	params.add(trainId);
	super.executeSQLStatement("deleteTrain", params);
}
/**
 * Find the train, returns null if not found.
 * Creation date: (12/11/2002 11:47:10 AM)
 * @return com.amtrak.rdt.db.train.Train
 * @param trainName java.lang.String
 * @param rrAbbrev java.lang.String
 * @param runDate java.sql.Timestamp
 */
public Train findTrain(String trainName, String rrAbbrev) {
	DataAccessIterator d;
	try {
		selectTrain(trainName, rrAbbrev);
		d = getSelected();
	} catch (DataAccessException e) {
		return null;
	}

	if (d.hasNext()) {
		return (Train) d.next();
	} else {
		return null;
	}
}

/**
 * Find the train, returns null if not found.
 * Creation date: (12/11/2002 11:47:10 AM)
 * @return com.amtrak.rdt.db.train.Train
 * @param uniqueTrainId - the unique train id.
 */
public Train findTrain(String uniqueTrainId) {
	DataAccessIterator d;
	try {
		selectTrain(uniqueTrainId);
		d = getSelected();
	} catch (DataAccessException e) {
		return null;
	}

	if (d.hasNext()) {
		return (Train) d.next();
	} else {
		return null;
	}
}
/**
 * Find the train, returns null if not found.
 * Creation date: (12/11/2002 11:47:10 AM)
 * @return com.amtrak.rdt.db.train.Train
 * @param trainName java.lang.String
 * @param rrAbbrev java.lang.String
 * @param runDate java.sql.Timestamp
 */
public Train findTrain(String trainName, String rrAbbrev, java.sql.Timestamp runDate) {
	DataAccessIterator d;
	try {
		selectTrain(trainName, rrAbbrev, runDate);
		d = getSelected();
	} catch (DataAccessException e) {
		return null;
	}

	if (d.hasNext()) {
		return (Train) d.next();
	} else {
		return null;
	}
}
/**
 * Abstract method to return the database name this access model is associated with.
 *
 * @return java.lang.String - the database name (not the table name) containing the
 *    tables this model references.
 */
protected String getLogicalDataBaseName() {
	return logicalDatabaseName;
}
/**
 * Gets the next available train id for insert a train.
 * @return int
 * @exception com.amtrak.accessmodel.DataAccessException. Thrown if you cannot get the maximum 
 * trainId from the table.
 */
public synchronized int getNextTrainId() throws com.amtrak.accessmodel.DataAccessException {
	if (nextTrainId == -1) {
		selectMaxTrainId();
		try {
			nextTrainId = getIntResult();
		} catch (SQLException e) {
			throw new DataAccessException(e);
		}
	}
	nextTrainId++;
	return (nextTrainId);
}
/**
 * Abstract method to extract the primary key from a business object.
 *
 * Returns a list of the values that make up the primary key the business object.
 * 
 * @return ArrayList - list of the values that make up the primary key.
 * @param businessObject com.amtrak.business.BusinessObject - the referenced object.
 */
protected java.util.ArrayList getPrimaryKey(com.amtrak.business.BusinessObject businessObject) {
	Train t = (Train) businessObject;
	keyList.clear();
	keyList.add(t.getTrainId());
	return keyList;

}
/**
 * Abstract method to return the sql statements supported by the derived AccessModel.
 *
 * The statements as a two dimensional string array - which is dimensioned as String[2][n],
 * where "n" is the number of statements supported.  getSQLStatement()[0][i] is the name of
 * the i'th statement, getSQLStatement()[1][i] is the actual SQL statement.
 *
 * A typical declaration for the SQL statements looks like:
 *
 *	private static final String[][] SQLStatements = {
 *		{"add", "INSERT INTO " + tableName + 
 *			" (" + columnNames + ") VALUES ( ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ? )"},
 *		{"cleanup", "DELETE FROM " + tableName + " WHERE ts < ?"},
 *	};
 *
 * @return java.lang.String[][] - the sql statements.
 */
protected java.lang.String[][] getSQLStatements() {
	return SQLStatements;
}
/**
 * Abstact method to return the table or query name.
 * @return java.lang.String - the table or query name.
 */
public String getTableName() {
	return tableName;
}
/**
 * Insert a train.
 * Creation date: (12/11/2002 11:47:10 AM)
 * @param train com.amtrak.rdt.db.train.Train
 */
public void insertTrain(Train train) throws com.amtrak.accessmodel.DataAccessException {
	super.add(train);
}
/**
 * Used to determine whether rows in the underlying table contain a version number -
 * if so, the version number must be the last column in the table
 *
 * @return boolean - true, the table has a version column.  false, it does not.
 */
protected boolean isVersioned() {
	return false;
}
/**
 * Select the maximum train id in the table to determine the next available one.
 * @exception com.amtrak.accessmodel.DataAccessException The exception description.
 */
private void selectMaxTrainId() throws com.amtrak.accessmodel.DataAccessException {
	params.clear();
	super.executeSQLStatement("selectMaxTrainId", params);
}
/**
 * Select the train, returns null if not found.
 * @return com.amtrak.rdt.db.train.Train
 * @param trainName java.lang.String
 * @param rrAbbrev java.lang.String
 * @param runDate java.sql.Timestamp
 */
public void selectTrain(String trainName, String rrAbbrev) throws DataAccessException {
	params.clear();
	params.add(Train.trim(trainName));
	params.add(rrAbbrev);
	super.executeSQLStatement("selectTrainByNameRR", params);
}
/**
 * Select the train, returns null if not found.
 * Creation date: (12/11/2002 11:47:10 AM)
 * @return com.amtrak.rdt.db.train.Train
 * @param trainName java.lang.String
 * @param rrAbbrev java.lang.String
 * @param runDate java.sql.Timestamp
 */
private void selectTrain(String trainName, String rrAbbrev, java.sql.Timestamp runDate)
	throws DataAccessException {
	params.clear();
	params.add(Train.trim(trainName));
	params.add(rrAbbrev);
	params.add(runDate);
	super.executeSQLStatement("selectByTrainNameRRRunDate", params);
}

/**
 * Select the train, returns null if not found.
 * Creation date: (12/11/2002 11:47:10 AM)
 * @return com.amtrak.rdt.db.train.Train
 * @param uniqueTrainName java.lang.String
 */
public void selectTrain(String uniqueTrainid)
	throws DataAccessException {
	params.clear();
	params.add(uniqueTrainid);
	super.executeSQLStatement("selectTrain", params);
}

/**
 * Sets the last updated time to now.
 * @see com.amtrak.rdt.db.train.TrainAccessModel#updateLastUpdateTime()
 */
public void updateLastUpdateTime() throws DataAccessException {
	//  CN-950 - Chicago TimeZone handling
	ZonedDateTime ldt = ZonedDateTime.now(ZoneId.systemDefault());
	Timestamp ts = new Timestamp(ldt.toInstant().toEpochMilli());
	params.clear();
	params.add(ts);
	executeSQLStatement("updateLastUpdateTime", params);

}
/* (non-Javadoc)
 * @see com.amtrak.rdt.db.train.TrainAccessModel#selectOlderThan(java.util.Calendar)
 */
public void selectOlderThan(Calendar cutoffDate) throws DataAccessException {

	cutoffDate.set(Calendar.HOUR_OF_DAY, 0);
	cutoffDate.set(Calendar.MINUTE, 0);
	cutoffDate.set(Calendar.SECOND, 0);
	cutoffDate.set(Calendar.MILLISECOND, 0);

	params.clear();
	params.add(new Timestamp(cutoffDate.getTime().getTime()));
	executeSQLStatement("selectOlderThan", params);
	
}
/* (non-Javadoc)
 * @see com.amtrak.rdt.db.train.TrainAccessModel#findReportedTrain(java.lang.String, java.lang.String)
 */
public Train findReportedTrain(String trainName, String rrAbbr) {
	
	params.clear();
	params.add(trainName);
	params.add(rrAbbr);
	try {
		executeSQLStatement("selectPendingReport", params);
		Iterator i = getSelected();
		if (i.hasNext()) {
			return (Train)i.next();
		}
		
	} catch (DataAccessException dae) {
		getLogger().error("Error finding reported trains for " + rrAbbr + " " + trainName, dae);
		return null;
		
	}
	return null;
}


}
