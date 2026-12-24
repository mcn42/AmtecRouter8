package com.amtrak.business;

import com.amtrak.accessmodel.*;
/**
 * Insert the type's description here.
 * Creation date: (10/16/2000 11:20:08 AM)
 * @author: 
 */
public interface FixedLengthParser {
/**
 * Returns the length of the unconverted record.  Used to "chunk" the
 * data into blocks to be converted.
 * @return int - the length of an unconverted record.
 */
public abstract int getLength();
/**
 * Converts and stores a record somewhere.
 *
 * This function will be given a String of data, getLength() bytes long, to
 * convert and store.
 *
 * @param in java.lang.String - The data to be converted.
 * @exception ParseException - thrown if the data cannot be converted.
 * @exception DataAccessException - thrown if the data cannot be stored.
 */
public abstract void parse(byte[] in) throws ParseException, DataAccessException;
}
