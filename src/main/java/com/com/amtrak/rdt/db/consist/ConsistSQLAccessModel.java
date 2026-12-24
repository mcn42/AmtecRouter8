package com.amtrak.rdt.db.consist;

import java.sql.*;
import com.amtrak.rdt.database.*;
/**
 * Insert the type's description here.
 * Creation date: (12/13/2002 8:49:41 AM)
 * @author: 
 */
public class ConsistSQLAccessModel extends com.amtrak.accessmodel.SQLAccessModel implements ConsistAccessModel {
	private static final String logicalDatabaseName = AccessModelFactory.RDT_DATABASE_LOGICAL_NAME;
	private static final String tableName = "Consist";
	private static final String columnNames = "TrainId, TerritoryId, EngineNum, NumOfEngs, NumOfCars";
	private static final String[][] SQLStatements = {
		{"selectAll", "SELECT " + columnNames + " FROM " + tableName},
		{"deleteTrain", "DELETE FROM " + tableName + " WHERE TrainId = ?"},
		{"add", "INSERT INTO " + tableName + " (" + columnNames + ") VALUES (?,?,?,?,?)"},
	};
/**
 * ConsistSQLAccessModel constructor comment.
 */
public ConsistSQLAccessModel(AccessModelFactory factory) {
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
	Consist c = new Consist();
	try {
		c.setTrainId(new Integer(resultSet.getInt("TrainId")));
		c.setTerritoryId(new Integer(resultSet.getInt("TerritoryId")));
		c.setEngineNum(resultSet.getString("EngineNum"));
		c.setNumOfEngs(new Integer(resultSet.getInt("NumOfEngs")));
		c.setNumOfCars(new Integer(resultSet.getInt("NumOfCars")));
	}
	catch (SQLException e) {
		getLogger().error (e.getMessage() + ", error code: " + e.getErrorCode());
	}
	return c;
}
/**
 * Delete all references to the given train.
 * Creation date: (12/13/2002 8:49:41 AM)
 * @param trainId java.lang.Integer
 * @exception com.amtrak.accessmodel.DataAccessException The exception description.
 */
public void deleteTrain(Integer trainId) throws com.amtrak.accessmodel.DataAccessException {
	params.clear();
	params.add(trainId);
	super.executeSQLStatement("deleteTrain",params);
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
	Consist c = (Consist) businessObject;
	keyList.clear();
	keyList.add(c.getTrainId());
	keyList.add(c.getTerritoryId());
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
 * Insert the method's description here.
 * Creation date: (12/13/2002 8:49:41 AM)
 * @param consist com.amtrak.rdt.db.consist.Consist
 * @exception com.amtrak.accessmodel.DataAccessException The exception description.
 */
public void insertConsist(Consist consist) throws com.amtrak.accessmodel.DataAccessException {
	super.add(consist);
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
}
