/*
 * Created on Aug 4, 2003
 */
package com.amtrak.util;

import java.util.HashMap;
import java.util.Map;

/**
 * @author jhoffmann
 *
 * Abstract class to assist in the creation of a type-safe String enum.
 * 
 * To implement a typesafe enum:
 *   1)  override this class with a private constructor.
 *   2)  declare static final instances for each value the enum can take.
 */
public abstract class TypeSafeEnum {
	
	static final Map stringToEnumMap = new HashMap();
	private String name;

	/**
	 * Constructor - derived types should override with a private 
	 * constructor and call super(this).
	 */
	public TypeSafeEnum(String theName) {
		super();
		name = theName;
		stringToEnumMap.put(name, this);
	}
	
	/**
	 * Override of the toString method.
	 */
	public String toString() {
		return name;
	}
	
	/**
	 * Override of the equals method.
	 */
	public boolean equals(Object o) {
		return this==o;
	}
	
	/**
	 * Converts a string to the Enum type.
	 * @param s - the string.
	 * @return - the enum.
	 */
	public static final Object toEnum(String s) {
		return stringToEnumMap.get(s);
	}
}

