package com.amtrak.util;

/**
 * Insert the type's description here.
 * @author: 
 */
public class SQLSelection {
	public static final char MATCH_ANY = '%';
	public static final char MATCH_ONE = '-';
	public static final String MATCH_EXACT = ".";
	public static final String WILDCARDS = "%_";

/**
 * SQLSelection constructor comment.
 */
public SQLSelection() {
	super();
}
/**
 * Creates a selection string based upon the minPrefixLength, appendWildCard, and exactMatchChar properties.
 * 
 * @return java.lang.String - an expanded selection screen.
 * @param src java.lang.String - the string to expand
 * @param minWildCardLength int - the minimum length of the string to append a wild card.
 */
public static String createSelectionString(String src, int minWildCardLength) {

	if (src == null) return null;
	if (src.length() < 1) return null;
	
	StringBuffer work = new StringBuffer(src);

	//// Filter out wildcards
	//for (int i=0; i<work.length(); i++) {
		//if (WILDCARDS.indexOf(work.charAt(i))>=0) {
			
	//for (int i=0; (i<minWildCardLength) && (i<work.length()); i++) {
		//if (WILDCARDS.indexOf(work.charAt(i)) >= 0) {
			//return "";
		//}
	//}

	// let's see if we want to add the wild card - look for the exactMatchChar (really string)
	boolean exactMatch = false;
	if (src.length() > 1) {
		if (MATCH_EXACT.equals(src.substring(src.length()-1))) {
			exactMatch = true;
			work.setLength(work.length()-1);
		}
	}
	
	if ((work.length()>minWildCardLength) && (!exactMatch)) {
		work.append(MATCH_ANY);
	}
	return work.toString();


}
}
