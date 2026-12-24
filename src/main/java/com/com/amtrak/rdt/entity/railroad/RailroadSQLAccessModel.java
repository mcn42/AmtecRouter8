package com.amtrak.rdt.entity.railroad;
/**
 * 
 * 06/29/2017 BB SPR-U205 Add checking to avoid Null Pointer Exceptions.
 */
import com.amtrak.rdt.database.*;
import com.amtrak.accessmodel.*;
import java.sql.*;
/**
 * Represents the Railroad table in the RDT SQL database.
 * Creation date: (12/10/2002 3:25:22 PM)
 * @author: 
 */
public class RailroadSQLAccessModel
	extends com.amtrak.accessmodel.SQLAccessModel
	implements RailroadAccessModel 
{
	private static final String UNKNOWN_RAILROAD_NAME = "Unknown";
	private static final String UNKNOWN_RAILROAD_ABBREVIATION = "  ";

	private static final String logicalDatabaseName = AccessModelFactory.RDT_DATABASE_LOGICAL_NAME;
	private static final String tableName = "RailRoad";
	private static final String columnNames = "SerialNum, RRAbbr, ShortName, FullName";
	private static final String[][] SQLStatements =
		{ { "selectAll", "SELECT " + columnNames + " FROM " + tableName }, {
			"selectByAbbrev",
				"SELECT " + columnNames + " FROM " + tableName + " WHERE RRAbbr = ?" },
				{
			"selectByName",
				"SELECT " + columnNames + " FROM " + tableName + " WHERE ShortName = ?" }
	};
	/**
	 * RailroadSQLAccessModel constructor comment.
	 */
	public RailroadSQLAccessModel(AccessModelFactory factory) {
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
		// SPR-U205 - Don't process if the resultSet is null.
		if(resultSet == null) {
			getLogger().error("result from query is null, cannot convert to RailRoad class");
			return null;
		}			
		Railroad r = new Railroad();
		try {
			r.setSerialNum(new Integer(resultSet.getInt("SerialNum")));
			r.setRrAbrev(resultSet.getString("RRAbbr"));
			r.setShortName(resultSet.getString("ShortName"));
			r.setFullName(resultSet.getString("FullName"));
		} 
		catch (SQLException e) {
			getLogger().error(e.getMessage() + ", error code: " + e.getErrorCode());
		}
		// SPR-U205 - Catch NullPointer and any other exception, just in case.
     	catch (Exception e) {
	    	getLogger().error("execption processing RailRoad class query :" + e.getMessage(), e);
	    	return null;
	    }
		return r;
	}
	/**
	 * Lookup Railroad by abbreviation.
	 * Return the railroad data if found,
	 * return null if not found.
	 * Creation date: (12/10/2002 3:25:22 PM)
	 * @return com.amtrak.rdt.entity.railroad.Railroad
	 * @param rrAbbrev java.lang.String
	 */
	public Railroad findByAbbrev(String rrAbbrev) {
		DataAccessIterator d;
		try {
			selectByAbbrev(rrAbbrev);
			d = getSelected();
		} catch (DataAccessException e) {
			return null;
		}

		if (d.hasNext()) {
			return (Railroad) d.next();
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
	protected java.util.ArrayList getPrimaryKey(
		com.amtrak.business.BusinessObject businessObject) {
		Railroad r = (Railroad) businessObject;
		keyList.clear();
		keyList.add(r.getRrAbrev());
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
	 * Find the railraod information by abbreviation.
	 */
	public void selectByAbbrev(String rrAbbrev) throws DataAccessException {
		params.clear();
		params.add(rrAbbrev);
		super.executeSQLStatement("selectByAbbrev", params);
	}
	/* (non-Javadoc)
	 * @see com.amtrak.rdt.entity.railroad.RailroadAccessModel#findByName(java.lang.String)
	 */
	public Railroad findByName(String rrName) {
		params.clear();
		params.add(rrName);

		DataAccessIterator d;
		try {
			super.executeSQLStatement("selectByName", params);
			d = getSelected();
		} catch (DataAccessException e) {
			return null;
		}

		if (d != null && d.hasNext()) { // SPR-U205 defend against null exceptions
			return (Railroad) d.next();
		} else {
			return null;
		}

	}
	
	/**
	 * Translates the full rr company name to the abbreviation.
	 * @param rrCompany - the name to be translated
	 * @return - the abbreviaion.
	 */
	public String translateRRCompany(String rrCompany) {
		if(rrCompany.equals(UNKNOWN_RAILROAD_NAME)) return UNKNOWN_RAILROAD_ABBREVIATION;
		Railroad r = findByName(rrCompany);
		if (r != null) {
			return r.getRrAbrev();
		} else {
			getLogger().error(String.format("Unable to find railroad information for '%s'", rrCompany));
			return UNKNOWN_RAILROAD_ABBREVIATION;
		}
		
	}
}
