package com.amtrak.rdt.db.pendingreports;

import java.sql.*;
import java.util.Calendar;

import com.amtrak.rdt.database.*;
import com.amtrak.accessmodel.DataAccessException;
/**
 * Insert the type's description here.
 * Creation date: (12/13/2002 9:52:34 AM)
 * @author: 
 */
public class PendingTrainReportSQLAccessModel
	extends com.amtrak.accessmodel.SQLAccessModel
	implements PendingTrainReportAccessModel {
	private static final String logicalDatabaseName = AccessModelFactory.RDT_DATABASE_LOGICAL_NAME;
	private static final String tableName = "PendingTrainReports";
	private static final String columnNames =
		"SessionId, TrainName, RRAbbr, LocationId, TrackId, ReportTime, ReportStatus, RequestStatus, RequestType, ErrorText, TimeAdded";
	private static final String[][] SQLStatements =
		{ { "selectAll", "SELECT " + columnNames + " FROM " + tableName }, 
		  {	"add","INSERT INTO " + tableName + 
					" (" + columnNames + ") VALUES (?,?,?,?,?,?,?,?,?,?,?)" },
		  { "deleteOlderThan", "DELETE " +
		  	                      "FROM " + 
		  	                      tableName + 
								  " WHERE TimeAdded <= ?"
		  },
		  { "failIfPending", 
					"UPDATE " + tableName +
		  			" SET ReportStatus = ?, ErrorText = ?, " + 
			        " ReportTime = ReportTime " +
		  			"WHERE TrainName = ? and RRAbbr = ? and ReportStatus = ?" 
		  },
		  { "updateStatus",
		  			"Update " + tableName +
		  			" SET ReportStatus = ?," +		  			" ReportTime = ReportTime " +
		  			" WHERE TrainName = ? and RRAbbr = ? and RequestType = ?"
		  }
	};
	
	/**
	 * PendingTrainReportSQLAccessModel.
	 */
	public PendingTrainReportSQLAccessModel(AccessModelFactory factory) {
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
		PendingTrainReport pending = new PendingTrainReport();
		try {
			pending.setSessionId(resultSet.getString("SessionId"));
			pending.setTrainName(resultSet.getString("TrainName"));
			pending.setRrAbbr(resultSet.getString("RRAbbr"));
			pending.setLocationId(new Integer(resultSet.getInt("LocationId")));
			pending.setTrackId(new Integer(resultSet.getInt("TrackId")));
			pending.setTime(resultSet.getTimestamp("ReportTime"));
			pending.setReportStatus(resultSet.getString("ReportStatus"));
			pending.setRequestStatus(resultSet.getString("RequestStatus"));
			pending.setRequestType(resultSet.getString("RequestType"));
			pending.setErrorText(resultSet.getString("ErrorText"));
			pending.setTimeAdded(resultSet.getTimestamp("TimeAdded"));
		} catch (SQLException e) {
			getLogger().error(e.getMessage() + ", error code: " + e.getErrorCode());
		} catch (IllegalArgumentException iae) {
			getLogger().error("Unable to convert ReportedTrain", iae);
		}
		return pending;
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
		PendingTrainReport pending = (PendingTrainReport) businessObject;
		keyList.clear();
		keyList.add(pending.getSessionId());
		keyList.add(pending.getTrainName());
		keyList.add(pending.getRrAbbr());
		keyList.add(pending.getLocationId());
		keyList.add(pending.getTrackId());
		keyList.add(pending.getTime());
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

	/* (non-Javadoc)
	 * @see com.amtrak.rdt.db.pendingreports.PendingTrainReportAccessModel#deleteOlderThan(int)
	 */
	public int deleteOlderThan(int minutes) throws DataAccessException {

		Calendar c = Calendar.getInstance();
		c.add(Calendar.MINUTE, -minutes);
		Timestamp ts = new Timestamp(c.getTime().getTime());
		
		params.clear();
		params.add(ts);
		executeSQLStatement("deleteOlderThan", params);
		
		return getUpdateCount();

	}


	/* (non-Javadoc)
	 * @see com.amtrak.rdt.db.pendingreports.PendingTrainReportAccessModel#updateTrainStatus(java.lang.String, java.lang.String, com.amtrak.rdt.db.pendingreports.PendingTrainReport.ReportStatus)
	 */
	public int failIfPending(String trainName, String rrAbbr, String errorText) throws DataAccessException{
		
		params.clear();
		params.add(PendingTrainReport.FAILED.toString());
		params.add(errorText);
		params.add(trainName);
		params.add(rrAbbr);
		params.add(PendingTrainReport.PENDING.toString());
		
		executeSQLStatement("failIfPending", params);
		
		return getUpdateCount();

	}
	/* (non-Javadoc)
	 * @see com.amtrak.rdt.db.pendingreports.PendingTrainReportAccessModel#succeedIfDeleteRequest(java.lang.String, java.lang.String)
	 */
	public int succeedIfDeleteRequest(String trainName, String rrAbbr)
		throws DataAccessException {
		
		params.clear();
		params.add(PendingTrainReport.COMPLETED.toString());
		params.add(trainName);
		params.add(rrAbbr);
		params.add(PendingTrainReport.DELETE.toString());
		
		executeSQLStatement("updateStatus", params);
		
		return getUpdateCount();

	}

	/* (non-Javadoc)
	 * @see com.amtrak.rdt.db.pendingreports.PendingTrainReportAccessModel#succeedIfReportRequest(java.lang.String, java.lang.String)
	 */
	public int succeedIfReportRequest(String trainName, String rrAbbr)
		throws DataAccessException {

		params.clear();
		params.add(PendingTrainReport.COMPLETED.toString());
		params.add(trainName);
		params.add(rrAbbr);
		params.add(PendingTrainReport.REPORT.toString());
	
		executeSQLStatement("updateStatus", params);
		return getUpdateCount();



	}

}
