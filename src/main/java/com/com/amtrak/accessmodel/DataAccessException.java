package com.amtrak.accessmodel;


import java.sql.*;

/**
 * Exception to be thrown when an error occurs while accessing an SQL table or memory resident table.
 * @author: TCP LLC
 */
public class DataAccessException extends Exception {
	private int vendorSQLErrorCode = 0;
	private int myErrorCode = 0;
	public final static int OBJECT_NOT_FOUND = 1;
	public final static int DUPLICATE_KEY = 2;
	public final static int FIELD_NOT_FOUND = 3;
	public final static int SQL_ACCESS_ERROR = 4;
	public final static int INTERNAL_ACCESS_MODEL_ERROR = 5;
	public final static int PARAMETER_ERROR = 6;
	public final static int OBJECT_MODIFIED = 7;
	public final static int OBJECT_LOCKED = 8;
	public final static int OPERATION_NOT_SUPPORTED = 9;
	public final static int BATCH_OPERATION_FAILED = 10;
/**
 * DataAccessException - no message, error code is set to INTERNAL_ACCESS_MODEL_ERROR
 */
public DataAccessException() {
	super();
	myErrorCode = INTERNAL_ACCESS_MODEL_ERROR;
}
/**
 * DataAccessException constructed with message in s, and an error code of INTERNAL_ACCESS_MODEL_ERROR.
 * @param s java.lang.String - error message.
 */
public DataAccessException(String s) {
	super(s);
	myErrorCode = INTERNAL_ACCESS_MODEL_ERROR;
}
/**
 * Constructor setting both the error string and the error code.
 * @param message java.lang.String - the error message
 * @param dataAccessCode int - the error code.
 */
public DataAccessException(String message, int dataAccessErrorCode) {
	super(message);
	this.vendorSQLErrorCode = 0;
	this.myErrorCode = dataAccessErrorCode;
}
/**
 * Creates a DataAccessException based upon an SQL exception
 * @param message java.lang.String - error message
 * @param exception java.sql.SQLException - the source SQL exception
 */
public DataAccessException(String message, SQLException exception) {
	super(message);
	vendorSQLErrorCode = exception.getErrorCode();
	myErrorCode = translateSQLErrorCode(exception);

}
/**
 * Creates a DataAccessException based upon an SQL exception
 *
 * @param exception java.sql.SQLException - the source SQL exception
 */
public DataAccessException(SQLException exception) {
	super(exception.getMessage());
	vendorSQLErrorCode = exception.getErrorCode();
	myErrorCode = translateSQLErrorCode(exception);

}
/**
 * Returns true if the exception was created because a duplicate object was found.
 * 
 * @return boolean:  TRUE - duplicate object found
 */
public boolean duplicateObject() {
	return (myErrorCode==DUPLICATE_KEY);
}
/**
 * Returns the standardized error code
 * @return int - the error code.
 */
public int getErrorCode() {
	return myErrorCode;
}
/**
 * Returns the vendor specific error code.
 * @return int - the vendor specific error code.
 */
public int getVendorSQLErrorCode() {
	return vendorSQLErrorCode;
}
/**
 * Returns true if the exception was created because the object was previously modified.
 * 
 * @return boolean:  TRUE - object was modified
 */
public boolean modified() {
	return (myErrorCode==OBJECT_MODIFIED);
}
/**
 * Returns true if the exception was created because the object was not found.
 * 
 * @return boolean:  TRUE - object not found
 */
public boolean notFound() {
	return (myErrorCode==OBJECT_NOT_FOUND);
}
/**
 * Returns true if the exception was created because an SQL error occurred.
 * 
 * @return boolean:  TRUE - SQL error occurred.
 */
public boolean notSupported() {
	return (myErrorCode==SQL_ACCESS_ERROR);
}
/**
 * Translates an SQL exception to a DataAccessException error code.
 *
 * Good idea - but never implemented.
 *
 * @return int - the translated error code
 * @param exception SQLException  - the SQL exception to translate
 */
private int translateSQLErrorCode(SQLException e) {
	return SQL_ACCESS_ERROR;
}
}
