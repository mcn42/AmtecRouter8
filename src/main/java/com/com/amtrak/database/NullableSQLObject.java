package com.amtrak.database;

/**
 * Contains information that allows DBManager to set the field to null.<br>
 *
 * Usage:<br>
 *   If a field is nullable (in the SQL sense), DBManager needs to know what SQL
 *   type the field is in order to set it to null.  For normal objects, the SQL
 *   type is not known, nor can it necessarily be derived from the Java type.<br>
 *
 *   This class provides a solution by creating a wrapper for the field that includes
 *   the field type.  DBManager will look for this class type while setting the parameters.
 *   When found, it will extract and use the value if not null, or will extract and
 *   use the SQL type if the value is null.<br>
 *
 *   To use, declare and instantiate an instance of this class for any of the parameters
 *   that you might want to provide a null value for when storing in an SQL table.  Modify
 *   the getter and setter for the field to pass the value through, casting appropriately.
 *
 *   For example, assuming that you want to be able set an Integer named foo to null in SQL, you'd
 *   do the following:<br>
 *
 *   class Example extends BusinessObject {
 *      public final NullableSQLObject foo = new NullableSQLObject(SQLType.INTEGER);
 *      Integer getFoo() { return (Integer) foo.getValue(); }
 *		void setFoo(Integer newValue) { foo.setValue(Integer); }
 *   } 
 * @author: 
 */
public class NullableSQLObject implements java.io.Serializable {
	private java.lang.Object value = null;
	private int sqlType;
/**
 * NullableSQLObject constructor.  SqlType should be one of the datatypes defined
 * by java.sql.Types
 */
public NullableSQLObject(int theSqlType) {
	super();
	sqlType = theSqlType;
}
/**
 * Override of object.equals
 */
public boolean equals(Object o) {

	Object value = o;
	if (o instanceof NullableSQLObject) {
		value = ((NullableSQLObject)o).getValue();
	}

	if (getValue()!=null) {
		return getValue().equals(value);
	} else {
		return (value==null);
	}
}
/**
 * Insert the method's description here.
 * Creation date: (4/28/2003 2:43:54 PM)
 * @return int
 */
public int getSqlType() {
	return sqlType;
}
/**
 * Gets the value of the object that this class wraps.
 * @return java.lang.Object
 */
public java.lang.Object getValue() {
	return value;
}
/**
 * Override of hashCode - delegates it to
 * the contained object.
 * @return int
 */
public int hashCode() {
	if (getValue()!=null) {
		return getValue().hashCode();
	}
	return 0;
}
/**
 * Sets the value of the object that this class wraps.
 * @param newValue java.lang.Object
 */
public void setValue(java.lang.Object newValue) {
	value = newValue;
}
}
