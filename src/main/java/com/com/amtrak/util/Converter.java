package com.amtrak.util;

/**
 * Insert the type's description here.
 * Creation date: (10/11/2002 1:54:24 PM)
 * @author: R. Ploeg
 */
public class Converter {
/**
 * Converter constructor comment.
 */
public Converter() {
	super();
}
/**
 * Converts an integer to a 2 byte byte array.
 * Creation date: (10/11/2002 1:54:57 PM)
 * @return byte[]
 * @param in int
 */
public static byte[] intTo2Bytes(int in) {
	return intTo2Bytes(in, false);
}
/**
 * Converts an integer to a 2 byte byte array.
 * Creation date: (10/11/2002 1:54:57 PM)
 * @return byte[]
 * @param in int
 * @param reverseBytes - set true to reverse high and low order bytes
 */
public static byte[] intTo2Bytes(int in, boolean reverseBytes) {

	// If the first operand of an >>> operator is either a byte or a short, 
	// it will be promoted to an int with sign extension. 
	int temp = in;
	byte[] bytes = new byte[2];
	if (reverseBytes) {
		bytes[0] = (byte) temp;
		bytes[1] = (byte) (temp >>> 8);
	}
	else {
		bytes[1] = (byte) temp;
		bytes[0] = (byte) (temp >>> 8);
	}
	return bytes;
}
}
