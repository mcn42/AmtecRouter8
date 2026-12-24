package com.amtrak.util;

import java.io.*;

public class LineInputStream extends BufferedInputStream {

	private boolean lookingForLineFeed = false;
  
public LineInputStream(InputStream in) {
	super(in, 1024);
}
public LineInputStream(InputStream in, int bufferSize) {
	super(in, bufferSize);
}
/**
 * Read a line from the reader.
 *
 * Creation date: (2/6/2003 12:16:58 PM)
 */
public String readLine() throws IOException {
	StringBuffer sb = new StringBuffer("");
	while (true) {
		int c = this.read();
		switch (c) {

			case -1:
				// end of stream
				return null;

			case '\n':
				if (lookingForLineFeed) {
					lookingForLineFeed = false;
					break;
				}
				else {
					return sb.toString();
				}

			case '\r': 
				lookingForLineFeed = true;
				return sb.toString();

			default:
				lookingForLineFeed = false;
				sb.append((char) c);

		}
	}
}
}
