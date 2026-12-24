package com.amtrak.rdt.db.trainstatus;

import java.sql.*;
import java.util.Iterator;

import com.amtrak.rdt.database.*;
import com.amtrak.rdt.db.train.Train;
import com.amtrak.accessmodel.DataAccessException;
/**
 * Insert the type's description here.
 * Creation date: (12/13/2002 9:52:34 AM)
 * @author: 
 */
public class TrainStatusSQLAccessModel
	extends com.amtrak.accessmodel.SQLAccessModel
	implements TrainStatusAccessModel {
	private static final String logicalDatabaseName = AccessModelFactory.RDT_DATABASE_LOGICAL_NAME;
	private static final String tableName = "TrainStatus";
	private static final String columnNames =
		"TrainId, TerritoryId, EntryTime, ExitTime, LocationId, TrackId, LastOSTime, OffTerrFlag";
	private static final String[][] SQLStatements =
		{ { "selectAll", "SELECT " + columnNames + " FROM " + tableName }, 
		  {	"deleteTrain", "DELETE FROM " + tableName + " WHERE TrainId = ? and TerritoryId = ?" },
		  {	"add", "INSERT INTO " + tableName + " (" + columnNames + ") VALUES (?,?,?,?,?,?,?,?)" },
		  { "offTerritory", "UPDATE " + tableName +	" SET OffTerrFlag = 1" },
		  { "selectByTrainId", "SELECT " + columnNames + " FROM " + tableName +
		  			" WHERE TrainId = ?"  }
		};
	/**
	 * CrewAssignmentSQLAccessModel constructor comment.
	 */
	public TrainStatusSQLAccessModel(AccessModelFactory factory) {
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
	protected com.amtrak.business.BusinessObject convertCurrentRecord(
		java.sql.ResultSet resultSet) {
		TrainStatus ts = new TrainStatus();
		try {
			ts.setTrainId(new Integer(resultSet.getInt("TrainId")));
			ts.setTerritoryId(new Integer(resultSet.getInt("TerritoryId")));
			ts.setEntryTime(resultSet.getTimestamp("EntryTime"));
			ts.setExitTime(resultSet.getTimestamp("ExitTime"));
			ts.setLocationId(new Integer(resultSet.getInt("LocationId")));
			ts.setTrackId(new Integer(resultSet.getInt("TrackId")));
			ts.setLastOSTime(resultSet.getTimestamp("LastOSTime"));
			ts.setOffTerrFlag(resultSet.getString("OffTerrFlag"));
		} catch (SQLException e) {
			getLogger().error(e.getMessage() + ", error code: " + e.getErrorCode());
		}
		return ts;
	}
	/**
	 * Delete all references to the given train.
	 * Creation date: (12/13/2002 9:58:29 AM)
	 * @param trainId java.lang.Integer
	 * @exception com.amtrak.accessmodel.DataAccessException The exception description.
	 */
	public void deleteTrain(java.lang.Integer trainId, Integer territoryId)
		throws com.amtrak.accessmodel.DataAccessException {
		params.clear();
		params.add(trainId);
		params.add(territoryId);
		super.executeSQLStatement("deleteTrain", params);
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
	protected java.util.ArrayList getPrimaryKey(
		com.amtrak.business.BusinessObject businessObject) {
		TrainStatus ts = (TrainStatus) businessObject;
		keyList.clear();
		keyList.add(ts.getTrainId());
		keyList.add(ts.getTerritoryId());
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
	 * Creation date: (12/13/2002 11:48:40 AM)
	 * @param trainStatus com.amtrak.rdt.db.lastos.TrainStatus
	 * @exception com.amtrak.accessmodel.DataAccessException The exception description.
	 */
	public void insertTrainStatus(TrainStatus trainStatus)
		throws com.amtrak.accessmodel.DataAccessException {
		super.add(trainStatus);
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
	 * Make all the trains off territory (to reset the database).
	 * @see com.amtrak.rdt.db.trainstatus.TrainStatusAccessModel#takeTrainsOffTerritory()
	 */
	public void takeTrainsOffTerritory() throws DataAccessException {
		
		params.clear();
		executeSQLStatement("offTerritory", params);
	}
	/* (non-Javadoc)
	 * @see com.amtrak.rdt.db.trainstatus.TrainStatusAccessModel#findTrainStatus(java.lang.Integer)
	 */
	public TrainStatus findTrainStatus(Train t) {
		// Find the train status.
		params.clear();
		params.add(t.getTrainId());
		
		try {
			executeSQLStatement("selectByTrainId", params);
			Iterator i = getSelected();
			if (i.hasNext()) {
				return (TrainStatus)i.next();
			}
		
		} catch (DataAccessException dae) {
			getLogger().error("Error finding train status for " + t.getRrAbbr() + " " + t.getTrainName(), dae);
			return null;
		
		}

		return null;
	}

}
