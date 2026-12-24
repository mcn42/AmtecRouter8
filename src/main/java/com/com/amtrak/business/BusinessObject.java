/*****
 **  01/11/2022 BB  UN-2495 update to log4j2
 *****/
package com.amtrak.business;

import org.apache.logging.log4j.*;
import java.util.ArrayList;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.io.Serializable;
/**
 * The base class for entities in the application.
 *
 * All business data objects are derived from this class, including class representations.
 * All business objects are visitable (implementing the Visitable interface), serializable
 * implementing the serializable interface, and cloneable (implementing the Cloneable interface.
 *
 * 04/24/2017 BB SPR-U565 Minor changes for java 1.8
 */
public abstract class BusinessObject implements Serializable, Visitable, Cloneable {
	private transient java.lang.reflect.Field[] myFields = null;
	private int myVersion;
	private static transient Logger logger = LogManager.getLogger(BusinessObject.class.getName());

	private final static long serialVersionUID = 5242844637582006309L;
/**
 * BusinessObject constructor
 */
public BusinessObject() {
	super();
}
/**
 * Compares this business object to another, and creates a list of ChangeInfo objects for
 * fields that are are different.
 *
 * Each ChangeInfo object contains the field name, the current value, and the value in the
 * passed buisness object.
 *
 * @return java.util.Vector - a vector of change objects (for auditing)
 *    specifying the fields that changed.  The original field of the change
 *    object represents the "this" value, the new field of the represents the
 *    value in "obj".
 * @param obj com.amtrak.business.BusinessObject - the object to compare
 */
public java.util.ArrayList changesTo(BusinessObject obj) {

	ArrayList l = new ArrayList();
	for (int i=0; i<getFields().length; i++) {
		Object myFieldValue;
		Object objFieldValue;
		try {
			myFieldValue = getFields()[i].get(this);
			objFieldValue = getFields()[i].get(obj);
		}
		catch (IllegalArgumentException iae) {
			logger.error(iae.getMessage(), iae);
			throw new ClassCastException();
		}
		catch (Exception e) {
			logger.error(e.getMessage(), e);
			return null;
		}

		// do null checks
		if ((myFieldValue==null) || (objFieldValue==null)) {
			if ((myFieldValue!=null) || (objFieldValue!=null)) {
				l.add(new ChangeInfo(getFields()[i].getName(), myFieldValue, objFieldValue));
			}
		} else {
			if (!myFieldValue.equals(objFieldValue)) {
				l.add(new ChangeInfo(getFields()[i].getName(), myFieldValue, objFieldValue));
			}
		}
	}
	return l;
		
}
/**
 * Cloneable.clone() implementation.
 *
 * The default implementation creates a clone and copies all public, non-transient,
 * cloneable fields, plus the private "version" field.
 *
 * @return java.lang.Object - the copy.
 */
public Object clone() throws CloneNotSupportedException {
	BusinessObject myClone  = (BusinessObject)copyCloneableFields(this, true);
	if (myClone != null) {
		copyAncestorFields(myClone);
	}
	
	return myClone;
}
/**
 * Convenience method to clone the current object, catching CloneNotSupported exceptions.
 * @return com.amtrak.business.BusinessObject - the clone.
 */
public BusinessObject cloneNoException() {
	try {
		return ((BusinessObject)this.clone());
	}
	catch (CloneNotSupportedException e) {
		logger.fatal("Unable to clone " + this.getClass().getName(), e);
		System.exit(1);
	}
	return null;
}
/**
 * Clones one field from this to the destination object.
 * 
 * @return Object - reference to cloned value.
 * @param dest java.lang.Object - object to clone.
 * @param field java.lang.reflect.Field - field to clone.
 * @param ignoreError boolean - true if errors should be ignored
 */
private static Object cloneOneField(Object src, Field field) throws IllegalAccessException, CloneNotSupportedException {

	// test objects that we know how to clone.

	Class c = field.getType();

	// just copy null fields
	Object source = null;

	source = field.get(src);
	if (source == null) {
		return null;
	}

	// try to clone the the guy directly
	try {
		java.lang.reflect.Method method = c.getMethod("clone", (Class<?>)null);
		if (method != null) {
			return method.invoke(source, (Object)null);
		}
	}
	catch (Exception e) {}


	// copy primitive fields directly

	if (c.isPrimitive()) {
		return (field.get(src));
	}

	// if it is one of the basic types we can copy, do it.
	if (source instanceof Boolean) {
		return new Boolean(((Boolean)source).booleanValue());
		
	} else if (source instanceof Byte) {
		return new Byte(((Byte)source).byteValue());
		
	} else  if (source instanceof Character) {
		return new Character(((Character)source).charValue());
		
	} else if (source instanceof Double) {
		return new Double(((Double)source).doubleValue());
		
	} else if (source instanceof Float) {
		return new Float(((Float)source).floatValue());
		
	} else if (source instanceof Integer) {
		return new Integer(((Integer)source).intValue());

	} else if (source instanceof Long) {
		return new Long(((Long)source).longValue());
		
	} else if (source instanceof Short) {
		return new Short(((Short)source).shortValue());
		
	} else if (source instanceof String) {
		return new String((String)source);
		
	} else if (source instanceof StringBuffer) {
		return new StringBuffer(((StringBuffer) source).toString());	
	}

	// ok, now lets try to clone it the hard way - call copyCloneableFields
	return copyCloneableFields(source, false);
}
/**
 * Copies the fields maintained by the BusinessObject abstract object to
 * the destination.  Typically used as part of a clone operation 
 * 
 * @param dest com.amtrak.business.BusinessObject - the destination object.
 * @param dest com.amtrak.business.BusinessObject - destination business object
 */
protected BusinessObject copyAncestorFields(BusinessObject dest) {
	dest.setVersion(this.getVersion());
	return dest;
}
/**
 * Copies all public, non-transient fields from (this) to the passed
 * destination object.  
 *
 * This method uses introspection to get a list of all public, non-transient
 * fields and copies them to dest.  Also will copy the BusinessObject private
 * fields.  Typically used in the clone() operator for derived BusinessObjects.
 * A simple clone, which can be used if the object (X) only has public, non-transient
 * fields to be copied is as follows:
 *
 * public object clone() {
 *     return copyPublicFields(new X());
 * }
 * 
 * @return com.x.business.BusinessObject - reference to dest.
 * @param ignoreErrors - if true, and an uncloneable field is found, the problem will be ignored.
 *                       if false, an CloneNotSupported exception will be thrown.
 */
protected static Object copyCloneableFields(Object toBeCloned, boolean ignoreErrors) throws CloneNotSupportedException {


	Object dest;
	try {
		dest = (Object) toBeCloned.getClass().newInstance();
	}
	catch (Exception e) {
		throw new CloneNotSupportedException(toBeCloned.getClass().getName() + ".clone() not supported: " +
			                                 "class does not have a null constructor\n" + 
			                                 "   " + e.getMessage());
	}


	// try to clone each field
	java.lang.reflect.Field[] fields;
	try {
		fields = toBeCloned.getClass().getDeclaredFields();
	}
	catch (Exception e) {
		throw new CloneNotSupportedException(toBeCloned.getClass().getName() + ".clone() not supported: " +
			                                 "cannot get declared fields\n" + 
			                                 "   " + e.getMessage());
	}
			

	for (int i=0; i<fields.length; i++) {

		// skip static fields
		if (java.lang.reflect.Modifier.isStatic(fields[i].getModifiers()) ||
			java.lang.reflect.Modifier.isFinal(fields[i].getModifiers())) {
			continue;
		}

		// if it isn't public, we can't deal with it apparently.
		if (!java.lang.reflect.Modifier.isPublic(fields[i].getModifiers())) {
			if (fields[i].getName().equals("myVersion") ||
				fields[i].getName().equals("myFields")) {
			} else {
				if (!ignoreErrors) {
					throw new CloneNotSupportedException(toBeCloned.getClass().getName() + ".clone() not supported: " +
			                                 fields[i].getName() + " is not public");
				}
			}
			continue;
		}				
		
		Class c = fields[i].getType();
		try {
			if (c.isArray()) {
				// clone everything in the array
				Object[] srcArray = (Object[]) fields[i].get(toBeCloned);
				Object[] destArray = new Object[srcArray.length];
				for (int j=0; j<srcArray.length; j++) {
					destArray[j] = copyCloneableFields(srcArray[j], ignoreErrors);
				}
				fields[i].set(dest, destArray);
			} else {
				fields[i].set(dest, cloneOneField(toBeCloned, fields[i]));
			}	
		}
		catch (CloneNotSupportedException cnse) {
			if (!ignoreErrors) {
				throw cnse;
			}
		}
		catch (Exception e) {
			throw new CloneNotSupportedException(toBeCloned.getClass().getName() + ".clone() not supported: " +	
				"unable to clone field " + fields[i].getName() + "\n" + 
		        "   " + e.getMessage());
		}
	}
	
	return dest;
}
/**
 * Gets the fields associated with this class, eliminating the transient fields.
 * @return java.lang.reflect.Field[]
 */
public Field[] getFields() {
	if (myFields == null) {
		ArrayList fieldList = new ArrayList();
		Class myClass = this.getClass();

		// get the fields
		Field[] f;
		try {
			f = myClass.getDeclaredFields();
		}
		catch (Exception e) {
			logger.error(e.getMessage(), e);
			return null;
		}

		// filter out transients		
		for (int i=0; i<f.length; i++) {
			if (!Modifier.isTransient(f[i].getModifiers()) ) {
				fieldList.add(f[i]);
			}
		}	

		myFields = new Field[fieldList.size()];
		for (int i=0; i<fieldList.size(); i++) {
			myFields[i] = (Field) fieldList.get(i);
		}
	}
	return myFields;
}
/**
 * Gets the version.
 *
 * Each business object maintains a version number.  When the object is stored, the version number
 * can be checked against the stored number to insure other changes have not been made.
 *
 * @return - the version number.
 */
public final int getVersion() {
	return myVersion;
}
/**
 * Sets the version number.
 *
 * @param newVersion  - the new version.
 */
public final void setVersion(int newVersion) {
	myVersion = newVersion;
}
/**
 * Default implementation of the toString method.
 *
 * This version prints the values of each field, in quotes, separated by commas.
 *
 * @return - the ascii representation.
 */
public String toString() {
	StringBuffer sb = new StringBuffer();
	java.lang.reflect.Field[] fields = this.getFields();
	int i;
	for (i=0; i<fields.length; i++) {
		try {
			sb.append("\"");
			if (i>0) sb.append(",\"");
			if (fields[i].isAccessible()) {
				if (fields[i].get(this) != null) {
					sb.append(fields[i].get(this).toString());
				}
				else {
					sb.append("null");
				}
			}
		}
		catch (IllegalAccessException e) {
			System.out.println("Illegal access exception: " + e.getMessage() + ": " + getClass().getName());
		}
	}
	if (i>0) sb.append("\""); 
	return sb.toString();
}
/**
 * Implementation of the Visitee.visit() method.
 *
 * This turns around and calls the "process" method of the vistor with
 * this as the parameter.
 *
 * @param command - the visitor.
 */
public boolean visit(Visitor command) throws VisitException {
	return command.process(this);
}
}
