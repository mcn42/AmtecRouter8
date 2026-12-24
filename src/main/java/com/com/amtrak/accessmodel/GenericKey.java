package com.amtrak.accessmodel;


import com.amtrak.business.*;

/**
 * Implements a key for the memory access model.
 *
 * GenericKey implements a common way for building a comparible key for
 * business objects.  Each generic key has one or more Comparable fields
 * specified, which are used to provide ordering and selection.
 *
 * Each GenericKey object also includes the type of key, primary (index=0),
 * and alternate (index > 1)
 * 
 * @author: TCP LLC
 * 
 * Copyright (c) 2000, 2001
 */
public class GenericKey implements Filter, Comparable {
	private Comparable[] values = null;
	private MemoryAccessModel myModel = null;
	public int key = -1;
/**
 * GenericKey constructor - default.
 */
protected GenericKey() {
	super();
}
/**
 * Creates a key from an array of values.
 *
 * Allows a key consisting of any number of fields to be constructed.
 * 
 * @param model com.x.accessmodel.MemoryAccessModel - access model being used.
 * @param key int - key number
 * @param values[] java.lang.Comparable  objects making up the key.
 */
public GenericKey(MemoryAccessModel model, int key, Comparable[] values) {
	super();
	this.myModel = model;
	this.key = key;
	this.values = new Comparable[values.length];
	for (int i=0; i<values.length; i++) {
		this.values[i] = values[i];
	}
}
/**
 * Creates a key with one compariable field.
 * 
 * @param model com.x.accessmodel.MemoryAccessModel - access model being used.
 * @param key int - key number
 * @param o1...on java.lang.Comparable  objects making up the primary key.
 */
public GenericKey(MemoryAccessModel model, int key, Comparable o1) {
	super();
	this.myModel = model;
	this.key = key;
	this.values = new Comparable[1];
	this.values[0] = o1;
}
/**
 * Creates an key with two fields from the business object.
 * 
 * @param model com.x.accessmodel.MemoryAccessModel - access model being used.
 * @param key int - key number
 * @param o1...on java.lang.Comparable  objects making up the primary key.
 */
public GenericKey(MemoryAccessModel model, int key, Comparable o1, Comparable o2) {
	super();
	this.myModel = model;
	this.key = key;
	this.values = new Comparable[2];
	this.values[0] = o1;
	this.values[1] = o2;
}
/**
 * Creates a key with three fields from the business object.
 * 
 * @param model com.x.accessmodel.MemoryAccessModel - access model being used.
 * @param key int - key number
 * @param o1...on java.lang.Comparable  objects making up the primary key.
 */
public GenericKey(MemoryAccessModel model, int key, 
	              Comparable o1, 
	              Comparable o2,
	              Comparable o3) {
	super();
	this.myModel = model;
	this.key = key;
	this.values = new Comparable[3];
	this.values[0] = o1;
	this.values[1] = o2;
	this.values[2] = o3;
	
}
/**
 * Creates a key with four fields from the business object.
 * 
 * @param model com.x.accessmodel.MemoryAccessModel - access model being used.
 * @param key int - key number
 * @param o1...on java.lang.Comparable  objects making up the primary key.
 */
public GenericKey(MemoryAccessModel model, int key, 
	              Comparable o1, 
	              Comparable o2,
	              Comparable o3,
	              Comparable o4) {
	super();
	this.myModel = model;
	this.key = key;
	this.values = new Comparable[4];
	this.values[0] = o1;
	this.values[1] = o2;
	this.values[2] = o3;
	this.values[3] = o4;
	
}
/**
 * Creates a key with five fields from the business object.
 * 
 * @param model com.x.accessmodel.MemoryAccessModel - access model being used.
 * @param key int - key number
 * @param o1...on java.lang.Comparable  objects making up the primary key.
 */
public GenericKey(MemoryAccessModel model, int key, 
	              Comparable o1, 
	              Comparable o2,
	              Comparable o3,
	              Comparable o4,
	              Comparable o5) {
	super();
	this.myModel = model;
	this.key = key;
	this.values = new Comparable[5];
	this.values[0] = o1;
	this.values[1] = o2;
	this.values[2] = o3;
	this.values[3] = o4;
	this.values[4] = o5;
	
}
/**
 * Compares the object to another GenericKey.
 *
 * The comparison is done by comparing each field specified in the constructor
 * with the corresponding field in the passed object.
 *
 * Implements the compareTo interface.
 */
public int compareTo(Object o) {
	
	GenericKey k = (GenericKey) o;
	
	if ((this.values==null) || (k.values==null)) {
		throw new NullPointerException("Generic key not initialized");
	}

	if (!this.myModel.getClass().equals(k.myModel.getClass())) {
		throw new IllegalArgumentException("MemoryAccessModel does not match");
	}

	if (this.key != k.key) {
		throw new IllegalArgumentException("Invalid / non matching key numbers");
	}

	if (this.values.length != k.values.length) {
		throw new IllegalArgumentException("Invalid / non matching number of keys");
	}

	int result=0;
	for (int i=0; i<this.values.length; i++) {
		result = MemoryAccessModel.nullCompareTo(this.values[i], k.values[i]);
		if (result != 0) {
			// System.out.println(toString() + ".compareTo(" + k.toString() +") yeilds " + result);
			return (result);
		}
	}
	// System.out.println(toString() + ".compareTo(" + k.toString() +") yeilds " + result);
	return 0;
}
/**
 * Check to see if this object should be included
 * 
 * @return int MemoryAccessModel.Filter.INCLUDE, EXCLUDE or EXCLUDE_STOP
 * @param b com.amtrak.business.BusinessObject - the object to check.
 */
public int include(BusinessObject b) {
	GenericKey k = (GenericKey) myModel.getKey(b, this.key);

	// do some sanity checking against programmer error
	if ((this.values==null) || (this.values==null)) {
		throw new NullPointerException("Generic key not initialized");
	}

	if (!this.myModel.getClass().equals(k.myModel.getClass())) {
		throw new IllegalArgumentException("MemoryAccessModel does not match");
	}

	if (this.key != k.key) {
		throw new IllegalArgumentException("Invalid / non matching key numbers");
	}
	
	int result;
	for (int i=0; i<values.length; i++) {
		result = MemoryAccessModel.nullFieldMatch(this.values[i], 
			                                      k.values[i]);
		if ((result!=Filter.INCLUDE) || this.values[i] == null) {
			return result;
		}
	}
		
		
	return Filter.INCLUDE;
}
/**
 * Standard toString method.
 * 
 */
public String toString() {
	StringBuffer sb = new StringBuffer(myModel.getClass().getName() + " " + this.key + ": ");
	sb.append(values[0]!=null ? values[0].toString() : " null ");
	for (int i=0; i<this.values.length; i++) {
		sb.append("-");
		sb.append(values[i] != null ? values[i].toString() : " null ");
	}
	return sb.toString();
}
}
