package com.amtrak.rdt.entity.track;

import com.amtrak.rdt.database.*;
import com.amtrak.accessmodel.*;
import java.sql.*;
/**
 * Represents the Railroad table in the RDT SQL database.
 * Creation date: (12/10/2002 3:25:22 PM)
 * @author: 
 */
public class TrackSQLAccessModel extends com.amtrak.accessmodel.SQLAccessModel implements TrackAccessModel {
	private static final String logicalDatabaseName = AccessModelFactory.RDT_DATABASE_LOGICAL_NAME;
	private static final String tableName = "Track";
	private static final String columnNames = "TrackId, LocationId, TrackName";
	private static final String[][] SQLStatements = {
		{"selectAll", "SELECT " + columnNames + " FROM " + tableName},
		{"selectByLocationAndName", "SELECT " + columnNames + " FROM " + tableName + " WHERE LocationId = ? AND TrackName = ?"},
	};
/**
 * RailroadSQLAccessModel constructor comment.
 */
public TrackSQLAccessModel(AccessModelFactory factory) {
	super();
	initialize();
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
	Track t = new Track();
	try {
		t.setTrackId(new Integer(resultSet.getInt("TrackId")));
		t.setLocationId(new Integer(resultSet.getInt("LocationId")));
		t.setTrackName(resultSet.getString("TrackName"));
	}
	catch (SQLException e) {
		getLogger().error (e.getMessage() + ", error code: " + e.getErrorCode());
	}
	return t;
}
/**
 * Insert the method's description here.
 * Creation date: (12/16/2002 3:39:12 PM)
 * @return com.amtrak.rdt.entity.track.Track
 * @param locationId java.lang.Integer
 * @param trackName java.lang.String
 */
public Track findByLocationAndName(java.lang.Integer locationId, java.lang.String trackName) {
	DataAccessIterator d;
	try {
		selectByLocationAndName(locationId, trackName);
		d = getSelected();
	}
	catch (DataAccessException e) {
		return null;
	}
	
	if (d.hasNext()) {
		return (Track) d.next();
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
 * Abstract method to extract the primary key from a business object.
 *
 * Returns a list of the values that make up the primary key the business object.
 * 
 * @return ArrayList - list of the values that make up the primary key.
 * @param businessObject com.amtrak.business.BusinessObject - the referenced object.
 */
protected java.util.ArrayList getPrimaryKey(com.amtrak.business.BusinessObject businessObject) {
	Track t = (Track) businessObject;
	keyList.clear();
	keyList.add(t.getTrackId());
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
 * Used to determine whether rows in the underlying table contain a version number -
 * if so, the version number must be the last column in the table
 *
 * @return boolean - true, the table has a version column.  false, it does not.
 */
protected boolean isVersioned() {
	return false;
}
/**
 * Insert the method's description here.
 * Creation date: (11/06/2000 3:49:47 PM)
 */
public void selectByLocationAndName(Integer locationId, String trackName) throws DataAccessException {
	params.clear();
	params.add(locationId);
	params.add(trackName);
	super.executeSQLStatement("selectByLocationAndName",params);
}
}
