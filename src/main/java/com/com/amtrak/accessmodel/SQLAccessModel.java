/*****
 *  01/11/2022 BB  UN-2495 update to log4j2
 ****/
package com.amtrak.accessmodel;

import java.util.*;
/**
 * Base class for accessing data from SQL tables. All SQL table is done by classes
 * derived from this class.
 *
 * Based upon the AccessModel interface.  Uses the DBManager class to manage
 * connections and execute queries.
 *
 * 
 * @author: Ron Ploeg
 */
import java.sql.*;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import com.amtrak.business.*;
import com.amtrak.database.DBManager;
import java.io.*;
import org.apache.logging.log4j.*;

public abstract class SQLAccessModel implements AccessModel, Serializable {
	public static final transient String EMPTY_STRING = "";
	private transient ResultSet resultSet = null;
	private transient Field[] fields = null;
	private transient Hashtable statementTypeTable = new Hashtable();
	private transient boolean selectionVisited = false;
	// counts used for command processing
	private transient int countVisited = 0;
	private transient int countFailed = 0;
	// count returned by executeUpdate() 
	private transient int updateCount = 0;
	private transient com.amtrak.business.Filter filter = null;
	//
	protected ArrayList keyList = new ArrayList();
	protected ArrayList params = new ArrayList();
/**
 * AccessModel constructor comment.
 */
public SQLAccessModel() {
	super();
}
/**
 * Adds an object to the SQL table.  The object must not already exist in the table(eg,
 * the primary key must not be present).
 *
 * @param b com.amtrak.business.BusinessObject Object to be added
 */
public void add(BusinessObject b) throws DataAccessException {
	ArrayList params = buildParams(b);	
	executeSQLStatement("add", params);
}
/**
 * Adds a list of objects to the sql table.
 *
 * Note:  the business objects in the list should be of the same type and
 * compatible with the access model.
 *
 * @param businessObjects java.util.List - the objects to be added.
 * @exception com.amtrak.business.DataAccessException - Error occurred while adding
 * the objects to the table.
 */
public void add(ArrayList businessObjects) throws DataAccessException {
	ArrayList paramsArrayList = new ArrayList();
	for (int i=0;i<businessObjects.size();i++) {
		ArrayList params = buildParams((BusinessObject)businessObjects.get(i));
		paramsArrayList.add(params);
	}
	executeBatchSQLStatement("add", paramsArrayList);
}
/**
 * Adds an SQL statement to the list of known statements that can be executed.
 *
 * The SQL Access Models use a pre-determined and pre-compiled set of SQL statements
 * to access the SQL tables.  Each statement is referenced by a unique name (within the
 * specific access model) for the statement, and each statement refers to a specific
 * database.
 * 
 * @return boolean - statement was added.
 * @param name java.lang.String - the name used to refer to the statement
 * @param SQLSource java.lang.String - the SQL source for the statement
 * @param database java.lang.String - the name of the database the table(s) reside in.
 */
protected boolean addSQLStatement(String statementName, String SQLSource, String database) {
	
	Boolean isQuery = new Boolean(false);
	StringTokenizer st = new StringTokenizer(SQLSource," ");
	String SQLCommand = st.nextToken();
	if (SQLCommand.toUpperCase().equals("SELECT")) {
		isQuery = new Boolean(true);
	}
	statementTypeTable.put(statementName, isQuery);

	return DBManager.getInstance().addSQLStatement(getClass().getName(), statementName, SQLSource, database);

}
/**
 * Builds the list of parameters for SQL statements.
 *
 * The default implementation of this function gets the public fields for the
 * business object, and adds each public non-transient field as a param to the list.
 *
 * This implementation will suffice if the business object is declared so that all 
 * persistent fields are public and non-transient, and are in the same order as the
 * columns of the SQL table listed in the insert or update statements.
 *
 * If not, this method may be overridden in the derived class.
 *
 * @return java.util.ArrayList - an array of the values to be stored in the
 *                               SQL table, in column order.
 * @param b com.amtrak.business.BusinessObject - the business object to extract the
 *                             values from.
 */
public ArrayList buildParams(BusinessObject b) throws DataAccessException {
	ArrayList params = new ArrayList();
	if (fields == null) {
		fields = b.getFields();
	}
	for (int i=0; i<fields.length; i++) {
		// use every non-transient field as a parameter to the add statement
		if ((Modifier.isPublic(fields[i].getModifiers()) && (Modifier.isTransient(fields[i].getModifiers()) == false))) {
			try {
				params.add(fields[i].get(b));
			}
			catch (IllegalAccessException iae) {
				// this message results when attempting to access a private field
				getLogger().error("Software error:  unable to access data fields (check for private fields)", iae);
			}
		}
	}
	if (isVersioned()) {
		params.add(new Integer(b.getVersion()+1));
	}
	return params;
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
protected abstract BusinessObject convertCurrentRecord(java.sql.ResultSet resultSet);
/**
 * Deletes an object from the table
 *
 * The default implementation gets  the primary key values from the business object
 * by a call to the abstract function getPrimaryKey, and then executes the SQL instruction
 * named "delete".
 *
 * @param b com.amtrak.business.BusinessObject - the object to be deleted.
 * @exception DataAccessException - thrown if an error occurs during the deletion.
 */
public void delete(BusinessObject b) throws DataAccessException {
	
	ArrayList params = getPrimaryKey(b);
	
	// the version number is the last parameter
	if (isVersioned()) {
		params.add(new Integer(b.getVersion()));
	}
	
	executeSQLStatement("delete", params);
}
/**
 * Deletes the previous selected objects from the collection.
 *
 * @exception DataAccessException - thrown if an error occurs during the deletion.
 */
public void deleteSelected() throws DataAccessException {
	
	DataAccessIterator iterator = getSelected();

	while (iterator.hasNext()) {
		BusinessObject b = (BusinessObject) iterator.next();
		delete(b);
	}
}
/**
 * Executes a batch sql statement.
 *
 * The actual execution of the statement is delegated to the DBManager for execution.
 *
 * @param name java.lang.String - the name of the statement to be executed.
 * @param params ArrayList   - the parameters (values) to be used when executing the statement.
 * @see com.amtrak.database.DBManager
 */
protected void executeBatchSQLStatement(String name, ArrayList paramsArrayList) throws DataAccessException {
	selectionVisited = false;
	try {
		DBManager.getInstance().executeBatchSQLStatement(getClass().getName(), name, paramsArrayList);
	}
	catch (DataAccessException e) {
		throw e;
	}
}	
/**
 * Executes a sql statement.
 *
 * The actual execution of the statement is delegated to the DBManager for execution.
 *
 * @param name java.lang.String - the name of the statement to be executed.
 * @param params ArrayList   - the parameters (values) to be used when executing the statement.
 * @see com.amtrak.database.DBManager
 */
protected void executeSQLStatement(String statementName, ArrayList params) throws DataAccessException {

	Boolean isQuery = (Boolean) statementTypeTable.get(statementName);
	if (isQuery == null) {
		throw new DataAccessException ("SQL statement not found: " + statementName + ": " + getClass().getName());
	}

	if (isQuery.equals(Boolean.TRUE)) {
		selectionVisited = false;
		try {
			resultSet = DBManager.getInstance().executeSQLQuery(getClass().getName(), statementName, params);
			/*
			if (resultSet.getMetaData().getColumnCount() == 1) {
				String name = resultSet.getMetaData().getColumnName(1);
				if (resultSet.next()) {
					int ans = resultSet.getInt("ans");
				}
			}
			*/
		}
		catch (DataAccessException e) {
			throw e;
		}
		/*
		catch (SQLException e) {
			throw new DataAccessException (e);
		}
		*/
	}
	else {
		try {
			updateCount = DBManager.getInstance().executeSQLUpdate(getClass().getName(), statementName, params);
		}
		catch (DataAccessException e) {
			throw e;
		}
	}
		
}	
/**
 * gets the number of data objects visited in the last visitSelected that failed (return false)
 * 
 * @return int - number of objects visited that returned false.  -1 if no visit was performed.
 */
public int getCountFailed() {
	if (selectionVisited) {
		return countFailed;
	} else {
		return -1;
	}
}
/**
 * gets the number of data objects visited in the last visitSelected that succeeded (returned true)
 * 
 * @return int - number of objects visited that returned true.  -1 if no visit was performed.
 */
public int getCountSucceeded() {
	if (selectionVisited) {
		return countVisited - countFailed;
	} else {
		return -1;
	}
}
/**
 * Gets the number of data objects visited in the last visitSelected
 * 
 * @return int - number of objects visited.  -1 if no visit was performed.
 */
public int getCountVisited() {
	if (selectionVisited) {
		return countVisited;
	} else {
		return -1;
	}
}
/**
 * Gets the filter used to further restrict sql queries.
 * 
 * @return com.amtrak.business.Filter
 */
private com.amtrak.business.Filter getFilter() {
	return filter;
}
/**
 * Use this method to return the result of a query that 
 * returns a single integer value, for example results of 
 * functions like COUNT(), MIN(), MAX().  It is called
 * after executing a query that returns a single integer
 * result value.
 * Creation date: (12/17/2002 11:29:49 AM)
 * @return int
 */
public int getIntResult() throws SQLException {
	if (resultSet.getMetaData().getColumnCount() == 1 && resultSet.next()) {
		return resultSet.getInt(1);
	}
	else {
		return -1;
	}
}
/**
 * Insert the method's description here.
 * Creation date: (1/13/2003 3:54:00 PM)
 * @return org.apache.log4j.Logger
 */
protected Logger getLogger() {
	return LogManager.getLogger(this.getClass().getName());
}
/**
 * Abstract method to return the database name this access model is associated with.
 *
 * @return java.lang.String - the database name (not the table name) containing the
 *    tables this model references.
 */
protected abstract String getLogicalDataBaseName();
/**
 * Abstract method to extract the primary key from a business object.
 *
 * Returns a list of the values that make up the primary key the business object.
 * 
 * @return ArrayList - list of the values that make up the primary key.
 * @param businessObject com.amtrak.business.BusinessObject - the referenced object.
 */
protected abstract ArrayList getPrimaryKey(BusinessObject businessObject);
/**
 * Getter for the result set.
 * @return java.sql.ResultSet - the result set of the last query.
 */
protected java.sql.ResultSet getResultSet() {
	return resultSet;
}
/**
 * Gets the row count for a query that counts rows.
 *
 * The row count should be the first column returned by the query.
 *
 * @return int - the count of rows.
 */
public int getRowCountResult() {
	if (getResultSet() != null) {
		try {
			getResultSet().next(); 
			int count = getResultSet().getInt(1);
			getResultSet().close();
			return count;
		}
		catch (SQLException e) {
			getLogger().error("Error on getRowCountResult()" ,e);
			try {
				getResultSet().close();
			}
			catch (Exception e2) {
			}
		}
	}
	return 0;
}
/**
 * Creates an iterator for looping throw the selection of objects.
 * @return com.amtrak.business.DataAccessIterator
 * @exception DataAccessException - thrown if nothing has been previously selected.
 */
public DataAccessIterator getSelected() {
	DataAccessIterator iter = new SQLDataAccessIterator(this, this.getFilter());
	this.setFilter(null);
	return iter;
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
protected abstract String[][] getSQLStatements();
/**
 * Abstact method to return the table or query name.
 * @return java.lang.String - the table or query name.
 */
public abstract String getTableName();
/**
 * Gets the number of records updated by the last update query.
 *
 * @return int - the number of records updated.
 */
public int getUpdateCount() {
	return updateCount;
}
/**
 * Import persistent data
 *
 * This method is added as a convenience so that you do not have to differentiate between
 * a memory access and a sql access model.  The data is already imported.
 * @param importModel com.amtrak.accessmodel.AccessModel
 * @exception com.amtrak.accessmodel.DataAccessException The exception description.
 */
public void importPersistentData(AccessModel importModel) throws DataAccessException {
	/* do nothing */
	return;
}
/**
 * Helper method to initialize the access model after it has been created.
 */
protected void initialize() {
	String[][] statements = getSQLStatements();
	String DBName = getLogicalDataBaseName();

	boolean selectAllFound = false;
	if (statements != null) {
		for (int i=0; i<statements.length; i++) {
			addSQLStatement(statements[i][0], statements[i][1], DBName);
			if (statements[i][0].equals("selectAll")) selectAllFound = true;
		}
	}

	if (selectAllFound == false) {
		addSQLStatement("selectAll", "SELECT * FROM " + getTableName(), DBName);
	}
	
}
/**
 * Returns true if a selection has been set but not accessed, false otherwise.
 * 
 * @return boolean - true, selection is present.
 */
public boolean isSelected() {
	return (this.resultSet != null);
}
/**
 * Used to determine whether rows in the underlying table contain a version number -
 * if so, the version number must be the last column in the table
 *
 * @return boolean - true, the table has a version column.  false, it does not.
 */
protected abstract boolean isVersioned();
/**
 * Returns true if the primary key of the two business objects are identical.
 * 
 * @return boolean - true:  keys match.  false:  keys don't match or don't know.
 * @param obj1 com.amtrak.business.BusinessObject - first object to compare.
 * @param obj2 com.amtrak.business.BusinessObject - second object to compare.
 */
public boolean samePrimaryKey(BusinessObject obj1, BusinessObject obj2) {

	ArrayList key1 = getPrimaryKey(obj1);
	ArrayList key2 = getPrimaryKey(obj2);

	if ((key1==null) || (key2==null)) {
		return false;		// don't know if they match
	}

	if ((key1.size()==0) || (key2.size()==0) || (key1.size()!=key2.size())) {
		return false;		// don't know if the match.
	}

	for (int i=0; i<key1.size(); i++) {
		if ((key1.get(i)==null) || (key2.get(i)==null)) {
			return false;
		}

		if (!key1.get(i).equals(key2.get(i))) {
			return false;
		}
	}

	// we made it this far, we match.
	return true;
}
/**
 * Selects all of the rows in the table or query.
 *
 * This method executes the "selectAll" statement.  If one is not returned by the getSQLStatements(),
 * then a selectAll statement is created as part of the initialization.  In otherwords, derived
 * classes do not need to include the "selectAll" statement in the list of SQL statements.
 *
 * @exception com.amtrak.accessmodel.DataAccessException Thrown if an error occurs during selection.
 */
public void selectAll() throws DataAccessException {
	executeSQLStatement("selectAll",null);
}
/**
 * Sets a filter for further restriting records from a query.
 *
 * If the record set contains records that should not be returned by the iterator,
 * setting a filter allows the records to be further examined and winnowed.  This is
 * particularly useful when data that needs to be examined is stored in serialized form.
 * In this case, the query can access the data and the records need to be examined after
 * they are de-serialized.
 * 
 * @param newFilter com.amtrak.business.Filter
 */
protected void setFilter(com.amtrak.business.Filter newFilter) {
	filter = newFilter;
}
/**
 * Translates an input stream (typically a blob) into a byte array.  Used for
 * deserializing data.
 * 
 * @return byte[] - translated byte array.
 * @param is java.io.InputStream - input stream to be translated.
 */
public byte[] translateInputStream(InputStream is) {
	int len;
	int total_len = 0;
	ArrayList a = new ArrayList();

	// read in 100 byte chunks
	try {
		do {
			byte[] bytes = new byte[100];
			len=is.read(bytes);
			if (len>0) {
				a.add(bytes);
				a.add(new Integer(len));
				total_len+=len;
			}
		}
		while (len>=0);
	}
	catch (IOException ioe) {
		getLogger().error("Software error:  Unable to read data from table", ioe); 
	}
	finally {
		try {is.close();} catch (IOException e) {};
	}
		
	if (total_len > 0) {
		byte[] returnBytes = new byte[total_len];
		int index=0;
		for (int i=0;i<a.size();) {
			byte[] b = (byte[])a.get(i++);
			Integer bLen = (Integer)a.get(i++);
			
			for (int j=0; j<bLen.intValue(); j++) {
				returnBytes[index++] = b[j];
			}
		}
		return returnBytes;
	} else {
		return null;
	}

}
/**
 * Updates the SQL database with new data from the business object.  
 *
 * The default implementation gets the public, non-transient fields and applies
 * them to the "update" SQL statement.  This method may be overriden if this
 * is not sufficient - for example, if the table includes serialized data or data
 * that is not stored as a public field.
 *
 * @param b com.amtrak.business.BusinessObject - the object to be updated.
 */
public void update(BusinessObject b) throws DataAccessException {
	ArrayList params = buildParams(b);
	// the key fields are tacked onto the end
	ArrayList keyList = getPrimaryKey(b);
	for (int i=0; i<keyList.size(); i++) {
		params.add(keyList.get(i));
	}

	// the version number is the last parameter
	if (isVersioned()) {
		params.add(new Integer(b.getVersion()));
	}
	executeSQLStatement("update",params);
	
	if (isVersioned()) {
		b.setVersion(b.getVersion()+1);
	}
}
/**
 * Visits every object in the collection with the passed visitor.
 *
 * @param Visitor theVistor - the vistor to be applied to each object.
 * @exception DataAccessException - thrown if an error occurs while accessing the objects.
 * @exception VisitException - thrown if an error occurs while visiting the object.
 */
public void visitSelected(Visitor c) throws VisitException {
	countVisited = 0;
	countFailed = 0;
	selectionVisited = true;
	DataAccessIterator iterator = getSelected();
	while (iterator.hasNext()) {
		BusinessObject b = (BusinessObject) iterator.next();
		countVisited++;
		if (!b.visit(c)) {
			countFailed++;
		}
	}
}
}
