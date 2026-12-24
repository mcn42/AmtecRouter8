package com.amtrak.business;

import java.io.*;
import com.amtrak.accessmodel.*;

/**
 * Class to import and translate data from a stream into a series of
 * instances of a class.
 *
 * StreamImporter uses a parser to do the actual translation of the data.
 * StreamImporter manages the stream, "chunking" up the data and passing the
 * it to the parser as required.
 *
 * SteamImporter supports both fixed length and delimited parsers.
 */
public class StreamImporter {
	InputStream stream = null;
	DelimitedParser delimitedParser = null;
	FixedLengthParser fixedLengthParser = null;
	public long count = 0;
/**
 * Standard constructor for a stream importer
 */
protected StreamImporter() {
}
/**
 * Returns the number of records imported.
 * @return long - the number of records imported.
 */
public long getCount() {
	return count;
}
/**
 * Gets the stream to inport from.
 * @return java.io.InputStream - the stream to import from.
 */
protected InputStream getStream() {
	return stream;
}
/**
 * Imports the data from the specified stream.
 *
 * This method merely sets the stream, and delegates the work to the ImportData()
 * method.
 *
 * @param streamIn - the stream to be converted.
 * @exception com.amtrak.business.DataAccessException - an error occurred storing the data.
 * @excpetion com.tcp_llc.businness.ParseExceptoin - an error occurred parsing the data.
 *
 */
public void importData(InputStream streamIn) throws DataAccessException, ParseException {
	setStream(streamIn);
	importStreamData();

}
/**
 * Imports the data.
 *
 * The stream is read until EOF is reached.  If the parser specified is
 * a delimited parser, with variable lenght records, a new buffered reader
 * is created from the stream to read the data in lines.  Each line is then
 * passed to the parser for parsing.
 *
 * If the parser is a fixed length parser, the stream is read in fixed length
 * chunks, using the length specified by the parser.  Again, the fixed length
 * chunks are passed to the parser for processing.
 *
 * @exception com.amtrak.business.DataAccessException - an error occurred storing the data.
 * @excpetion com.tcp_llc.businness.ParseExceptoin - an error occurred parsing the data.
 *
 */
private final void importStreamData() throws DataAccessException, ParseException {
	if (delimitedParser != null) {
		BufferedReader reader = null;
		try {
			reader = new BufferedReader(new InputStreamReader(getStream()));
			String record = null;
			while (null != (record = reader.readLine())) {
				delimitedParser.parse(record);
				count++;
			}
		}
		catch (IOException ioe) {
			throw new DataAccessException (ioe.getMessage(),DataAccessException.INTERNAL_ACCESS_MODEL_ERROR);
		}
		finally {
			if (reader != null) {
				try {
					reader.close();
				}
				catch (IOException e) {}
			}
		}
	}
	else {
		BufferedInputStream inputStream = null;
		try {
			inputStream = new BufferedInputStream(getStream());
			byte [] b = new byte[fixedLengthParser.getLength()];
			int lengthRead = 0;
			while (-1 == (lengthRead = inputStream.read(b, 0, b.length))) {
				if (lengthRead != b.length) {
					throw new DataAccessException ("File read expected " + b.length + " bytes, read " + lengthRead + " bytes", 
																						DataAccessException.INTERNAL_ACCESS_MODEL_ERROR);
				}
				fixedLengthParser.parse(b);
				count++;
			}
		}
		catch (IOException ioe) {
			throw new DataAccessException (ioe.getMessage(), DataAccessException.INTERNAL_ACCESS_MODEL_ERROR);
		}
		finally {
			if (inputStream != null) {
				try {
					inputStream.close();
				}
				catch (IOException e) {}
			}				
		}
	}
}
/**
 * Sets the input stream and parser.
 *
 * @param stream - the InputStream to read from.
 * @param parser com.x.business.DelimitedParser - the parser to use to parse the data.
 */
protected void setParams(InputStream stream, DelimitedParser parser) {
	this.stream = stream;
	this.delimitedParser = parser;
}
/**
 * Sets the input stream and parser.
 *
 * @param stream - the InputStream to read from.
 * @param parser com.x.business.FixedLengthParser - the parser to use to parse the data.
 *
 */
protected void setParams(InputStream stream, FixedLengthParser parser) {
	this.stream = stream;
	this.fixedLengthParser = parser;
}
/**
 * Sets the parser to use.
 * @param parser com.x.business.DelimitedParser - the parser to use.
 */
protected void setParser(DelimitedParser parser) {
	this.delimitedParser = parser;
}
/**
 * Sets the parser to use.
 * @param parser com.x.business.DelimitedParser - the parser to use.
 */
protected void setParser(FixedLengthParser parser) {
	this.fixedLengthParser = parser;
}
/**
 * Sets the stream to inport data from.
 *
 * @param theStream java.io.InputStream - the stream of data to be imported.
 */
public void setStream(InputStream theStream) {
	stream = theStream;
}
}
