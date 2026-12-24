package com.amtrak.business;

import java.util.zip.*;
import java.util.*;
import java.io.*;
import com.amtrak.accessmodel.*;

/**
 * Class to import data to an AccessModel from a file.
 *
 * The file can be in zip'ed, in which the FileImporter will automatically
 * unzip the file.  The data in the file can either be in fixed length fields (which
 * supports "binary" type files) or in delimated text, with typically one line per
 * record.
 *
 * The class is constructed passing a parser, which must either implement the
 * FixedLengthParser or DelimitedParser iterface, the file name, and flag
 * to indicate whether or not the file is zip'd.
 *
 * 
 */
public class FileImporter extends StreamImporter {
	private boolean zipped = false;
	private ArrayList streamList = new ArrayList();
	private ZipFile zipFile = null;
/**
 * Create a FileImporter using a delimited parser.
 *
 * @param filename java.lang.String - the file name.
 * @param isZipped boolean - if true, the file is compressed.
 * @param parser com.amtrak.business.FixedLengthParser - the parser
 */
public FileImporter(String filename, boolean isZipped, DelimitedParser parser) throws DataAccessException {
	super();
	super.setParser(parser);
	this.zipped = isZipped;
	InputStream stream;
	try {
		if (zipped) {
			zipFile = new ZipFile(filename);
			while (zipFile.entries().hasMoreElements()) {
				ZipEntry ze = (ZipEntry)zipFile.entries().nextElement();
				if (ze.isDirectory() == false) {
					stream = zipFile.getInputStream(ze);
					streamList.add(stream);
				}
			}
		}
		else {
			stream = new FileInputStream(filename);
			streamList.add(stream);
		}
	}
	catch (IOException e) {
		throw new DataAccessException(e.getMessage(), DataAccessException.INTERNAL_ACCESS_MODEL_ERROR);
	}
		
}
/**
 * Create a FileImport using a FixedLengthParser.
 *
 * @param filename java.lang.String - the filename
 * @param isZipped boolean - if true, the file is zipped.
 * @param parser com.amtrak.business.FixedLengthParser - the parser.
 */
public FileImporter(String filename, boolean isZipped, FixedLengthParser parser) throws DataAccessException {
	super();
	super.setParser(parser);
	this.zipped = isZipped;
	try {
		InputStream stream = new FileInputStream(filename);
		streamList.add(stream);
	}
	catch (IOException e) {
		throw new DataAccessException(e.getMessage(), DataAccessException.INTERNAL_ACCESS_MODEL_ERROR);
	}
		
		
}
/**
 * Imports the data from the file.
 *
 * Note:  the actual translation and storage of the data is done within the parsers
 * used to construct the import function. The stream parsing functionality is
 * delegated to StreamImporter, the parent of this class.
 *
 * @exception com.amtrak.business.DataAccessException Thrown if an error occurs while saving the data.
 * @exception com.amtrak.business.ParseException Thrown if an error occurs while parsing the data.
 */
public void importData() throws DataAccessException, ParseException {
	for (int i=0; i<streamList.size(); i++) {
		InputStream stream = (InputStream)streamList.get(i);
		super.importData(stream);
		try {
			stream.close();
		}
		catch (IOException ioe) {
		}
	}
	if (zipFile != null) {
		try {
			zipFile.close();
		}
		catch (IOException ioe) {
		}
	}
}
}
