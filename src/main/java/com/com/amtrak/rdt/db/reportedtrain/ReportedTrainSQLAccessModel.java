package com.amtrak.rdt.db.reportedtrain;

import java.sql.*;
import java.util.Iterator;

import com.amtrak.rdt.database.*;
import com.amtrak.accessmodel.DataAccessException;
/**
 * Insert the type's description here.
 * Creation date: (12/13/2002 9:52:34 AM)
 * @author: 
 */
public class ReportedTrainSQLAccessModel
	extends com.amtrak.accessmodel.SQLAccessModel
	implements ReportedTrainAccessModel {
	private static final String logicalDatabaseName = AccessModelFactory.RDT_DATABASE_LOGICAL_NAME;
	private static final String tableName = "ReportedTrain";
	private static final String columnNames =
		"TrainId, LocationId, TrackId, Time";
	private static final String[][] SQLStatements =
		{ { "selectAll", "SELECT " + columnNames + " FROM " + tableName }, 
		  {	"deleteTrain", "DELETE FROM " + tableName + " WHERE TrainId = ?" }, 
		  {	"add","INSERT INTO " + tableName + 
					" (" + columnNames + ") VALUES (?,?,?,?)" },
		  {	"selectByTrainId","SELECT " + columnNames + " FROM " + tableName + " WHERE TrainId = ?" },
		  {	"deleteAll", "DELETE FROM " + tableName },
		  { "deleteByTrainName", "DELETE " +
		  	                      tableName + 
		  	                      "FROM " + 
		  	                      tableName + 
								  ", Train  " +
								  "WHERE ReportedTrain.TrainId=Train.TrainId AND " +
								  "Train.RRAbbr = ? AND Train.TrainName=?"
		  }
	};
	/**
	 * CrewAssignmentSQLAccessModel constructor comment.
	 */
	public ReportedTrainSQLAccessModel(AccessModelFactory factory) {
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
		ReportedTrain rt = new ReportedTrain();
		try {
			rt.setTrainId(new Integer(resultSet.getInt("TrainId")));
			rt.setLocationId(new Integer(resultSet.getInt("LocationId")));
			rt.setTrackId(new Integer(resultSet.getInt("TrackId")));
			rt.setTime(resultSet.getTimestamp("Time"));
		} catch (SQLException e) {
			getLogger().error(e.getMessage() + ", error code: " + e.getErrorCode());
		} catch (IllegalArgumentException iae) {
			getLogger().error("Unable to convert ReportedTrain", iae);
		}
		return rt;
	}
	/**
	 * Delete all references to the given train.
	 * Creation date: (12/13/2002 9:58:29 AM)
	 * @param trainId java.lang.Integer
	 * @exception com.amtrak.accessmodel.DataAccessException The exception description.
	 */
	public void deleteTrain(java.lang.Integer trainId)
		throws com.amtrak.accessmodel.DataAccessException {
		params.clear();
		params.add(trainId);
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
		ReportedTrain rt = (ReportedTrain) businessObject;
		keyList.clear();
		keyList.add(rt.getTrainId());
		keyList.add(rt.getLocationId());
		keyList.add(rt.getTrackId());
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
	 * Creation date: (12/13/2002 10:15:47 AM)
	 * @param reportedTrain com.amtrak.rdt.db.reportedtrain.ReportedTrain
	 */
	public void insertReportedTrain(ReportedTrain reportedTrain)
		throws com.amtrak.accessmodel.DataAccessException {
		super.add(reportedTrain);
	}

	/**
	 * Finds the reported train, if it exists.
	 */
	public ReportedTrain findReportedTrain(Integer trainId) {
		params.clear();
		params.add(trainId);
		try {
			executeSQLStatement("selectByTrainId", params);
			Iterator i = this.getSelected();
			if (i.hasNext()) {
				return (ReportedTrain) i.next();
			}
		} catch (Exception e) {
			getLogger().error("Unable to read ReportedTrain by trainId for " + trainId, e);
		}
		return null;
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
	 * Delete all reported trains.
	 * @see com.amtrak.rdt.db.reportedtrain.ReportedTrainAccessModel#deleteAllReportedTrains()
	 */
	public void deleteAllReportedTrains() throws DataAccessException {
		params.clear();
		executeSQLStatement("deleteAll", params);

	}
	/* (non-Javadoc)
	 * @see com.amtrak.rdt.db.reportedtrain.ReportedTrainAccessModel#deleteReportedTrainByName(java.lang.String, java.lang.String)
	 */
	 /*
	public void deleteReportedTrainByName(String rrCompany, String name) throws DataAccessException {
		
		params.clear();
		params.add(rrCompany);
		params.add(name);
		executeSQLStatement("deleteByTrainName", params);

	} */

}
