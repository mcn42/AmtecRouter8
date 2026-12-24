package com.amtrak.interfaces;

/**
 * This class represents a response from CETC
 * to a transaction that has been sent.  
 * Creation date: (10/22/2002 1:51:56 PM)
 * @author: 
 */
public class CETCResponse {
	private int txType = 0;
	private int txSubType = 0;
	private java.lang.String name = null;
	private int identifier = 0;
	private java.lang.String data = null;
	private int result = 0;
	private boolean eof = false;
/**
 * CETCResponse constructor comment.
 */
public CETCResponse() {
	super();
}
/**
 * Insert the method's description here.
 * Creation date: (10/18/2002 1:11:33 PM)
 * @return java.lang.String
 */
public String getData() {
	return data;
}
/**
 * Insert the method's description here.
 * Creation date: (12/13/2001 8:43:02 AM)
 * @return int
 */
public int getIdentifier() {
	return identifier;
}
/**
 * Insert the method's description here.
 * Creation date: (10/18/2002 1:11:33 PM)
 * @return java.lang.String
 */
public String getName() {
	return name;
}
/**
 * Insert the method's description here.
 * Creation date: (12/13/2001 8:44:38 AM)
 * @return int
 */
public int getResult() {
	return result;
}
/**
 * Insert the method's description here.
 * Creation date: (12/13/2001 8:42:18 AM)
 * @return int
 */
public int getTxSubType() {
	return txSubType;
}
/**
 * Insert the method's description here.
 * Creation date: (12/13/2001 8:41:51 AM)
 * @return int
 */
public int getTxType() {
	return txType;
}
/**
 * Insert the method's description here.
 * Creation date: (10/31/2002 8:29:26 AM)
 * @return boolean
 */
public boolean isEof() {
	return eof;
}
/**
 * Insert the method's description here.
 * Creation date: (12/13/2001 8:43:02 AM)
 * @param newData java.lang.String
 */
public void setData(String newData) {
	data = newData;
}
/**
 * Insert the method's description here.
 * Creation date: (10/31/2002 8:29:26 AM)
 * @param newEof boolean
 */
public void setEof(boolean newEof) {
	eof = newEof;
}
/**
 * Insert the method's description here.
 * Creation date: (12/13/2001 8:43:02 AM)
 * @param newIdentifier int
 */
public void setIdentifier(int newIdentifier) {
	identifier = newIdentifier;
}
/**
 * Insert the method's description here.
 * Creation date: (12/13/2001 8:43:02 AM)
 * @param newIdentifier int
 */
public void setIdentifier(String newIdentifier) {
	identifier = Integer.parseInt( newIdentifier );
}
/**
 * Insert the method's description here.
 * Creation date: (12/13/2001 8:44:38 AM)
 * @param newResult int
 */
public void setResult(int newResult) {
	result = newResult;
}
/**
 * Insert the method's description here.
 * Creation date: (12/13/2001 8:44:38 AM)
 * @param newResult int
 */
public void setResult(String newResult) {
	result = Integer.parseInt( newResult );
}
/**
 * Insert the method's description here.
 * Creation date: (12/13/2001 8:42:18 AM)
 * @param newTxSubType int
 */
public void setTxSubType(int newTxSubType) {
	txSubType = newTxSubType;
}
/**
 * Insert the method's description here.
 * Creation date: (12/13/2001 8:42:18 AM)
 * @param newTxSubType int
 */
public void setTxSubType(String newTxSubType) {
	txSubType = Integer.parseInt( newTxSubType );
}
/**
 * Insert the method's description here.
 * Creation date: (12/13/2001 8:41:51 AM)
 * @param newTxType int
 */
public void setTxType(int newTxType) {
	txType = newTxType;
}
/**
 * Insert the method's description here.
 * Creation date: (12/13/2001 8:41:51 AM)
 * @param newTxType int
 */
public void setTxType(String newTxType) {
	txType = Integer.parseInt( newTxType );
}
}
