package com.amtrak.business;

import com.amtrak.accessmodel.*;
/**
 * Interface to be implemented by a class that parses a deliminated string, where
 * each variable length String corresponds to a single object and the fields are
 * delimited in some way.
 *
 * @author: TCP LLC
 */
public interface DelimitedParser {
/**
 * Parse a single line.
 *
 * This function should parse a line, and store the data as needed.
 *
 * @param in java.lang.String
 */
public abstract void parse(String in) throws ParseException, DataAccessException;
}
