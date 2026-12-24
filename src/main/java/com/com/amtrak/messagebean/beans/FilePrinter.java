/*****
 **  01/11/2022 BB  UN-2495 update to log4j2
 *****/
package com.amtrak.messagebean.beans;

import org.apache.logging.log4j.*;
import java.io.*;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.StringTokenizer;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import com.amtrak.messagebean.*;
import com.amtrak.messageevent.*;
/**
 * Writes each message to a separate file.  
 * 
 * <p>Each message sent through processMessage() will be written to a separate 
 * file.  The filename will have the format 
 *   <b>[directory]/[filePrefix]-YYYYMMDD-HHMMSS-UUUU-[suffix].[extension]</b>
 * where the items in [...] are settable properties.  The UUUU is a uniquifier.
 * 
 * <p>Printing to the files can be enabled and disabled by setting the printingEnabled
 * property appropriately.
 * 
 * @author:
 *   John Hoffmann
 */
public class FilePrinter extends AbstractMessagePipe implements FileFilter{
	
	private static transient SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyyMMdd-HHmmss");
	private static transient DecimalFormat DECIMAL_FORMAT = new DecimalFormat("0000");

	private java.io.File directory = null;
	private java.lang.String filePrefix = "A";
	private String extension = "log";
	private boolean printingEnabled = true;
	private boolean messageHeaderIncluded = false;

	/** File name suffix */
	private String suffix = null;

	/**
	 * Printer constructor comment.
	 */
	public FilePrinter() {
		super();
	}
	/**
	 * Gets an logger (Log4J variety) for logging messages.
	 * @return org.apache.log4j.Logger
	 */
	protected Logger getLogger() {
		return LogManager.getLogger(this.getClass().getName());
	}
	/**
	 * Processes a message event.
	 *
	 * This function is called by MessageSource classes whenever a message is generated.
	 * 
	 * If printing is enabled, a file will be created and the message written to it
	 * prior to passing on.
	 * 
	 * @param message com.amtrak.messagebean.MessageEvent - the message to be processed.
	 */
	public MessageEvent processMessage(MessageEvent message) {
		if (isPrintingEnabled()) {
			try {
				File f = createNewFile();
				if (f != null) {
					BufferedOutputStream writer =
						new BufferedOutputStream(new FileOutputStream(f));
					byte[] b;
					if (isMessageHeaderIncluded()) {
						b = message.toString().getBytes();
					} else if (message.getXML() != null){
						b = message.getXML();
					} else {
						b = "*** No Data ***".getBytes();
					}
					writer.write(b);
					writer.close();
				} else {
					System.out.println(f.getPath() + ":");
					System.out.println(message.toString());
				}

			} catch (IOException ioe) {
				getLogger().error(
					"IOException thrown while trying to print message",
					ioe);
				getLogger().info(message.toString());
			}
		}
		return fireMessageEvent(message);
	}
	/**
	 * Gets the directory to save the files in.
	 * 
	 * @return - the directory property.
	 */
	public java.io.File getDirectory() {
		return directory;
	}

	/**
	 * Gets the extension to append to the end of the file.  Defaults
	 * to "log".
	 * @return - the extension property.
	 */
	public String getExtension() {
		return extension;
	}

	/**
	 * Gets the file prefix to be used in building the file name.  Defaults
	 * to "A".
	 * @return the file prefix property.
	 */
	public java.lang.String getFilePrefix() {
		return filePrefix;
	}

	/**
	 * Sets the directory to store the files in.
	 * @param file - the directory to be used.
	 */
	public void setDirectory(java.io.File file) {
		directory = file;
	}

	/**
	 * Sets the extension to use in building the file names.
	 * @param string - the extension property.
	 */
	public void setExtension(String string) {
		extension = string;
	}

	/**
	 * Sets the file prefix property.
	 * @param string - the file prefix property.
	 */
	public void setFilePrefix(java.lang.String string) {
		filePrefix = string;
	}

	/**
	 * Convenience method to create and set a new file in the directory specified and
	 * with the prefix specified.  The file name will be:
	 * [dir]/[prefix]-yyyymmdd-hhmmss-xxxx-[suffix].[extension].
	 * 
	 * Defaults to [dir]/A20030630-130133-0001.log
	 *
	 * @param dir java.io.File
	 * @param prefix java.lang.String
	 */
	private File createNewFile() throws IOException {

		int uniquifier = 1;

		String suffix = "";
		if (getSuffix() != null) {
			suffix = "-" + getSuffix();
		}

		for (;; uniquifier++) {
			String fileName =
				getFilePrefix()
					+ "-"
					+ DATE_FORMAT.format(java.util.Calendar.getInstance().getTime())
					+ "-"
					+ DECIMAL_FORMAT.format(uniquifier)
					+ suffix
					+ "."
					+ getExtension();
			File file = null;
			if (getDirectory() != null) {
				file = new File(getDirectory(), fileName);
			} else {
				file = new File(fileName);
			}
			if (!file.exists()) {
				file.createNewFile();
				return file;
			}
		}

	}

	/**
	 * Convenience method to create and set a new file in the directory specified and
	 * with the prefix specified.  The file name will be:
	 * [dir]/[prefix]-yyyymmdd-hhmmss-xxxx-[suffix].[extension].
	 * 
	 * Defaults to [dir]/A20030630-130133-0001.log
	 *
	 * @param dir java.io.File
	 * @param prefix java.lang.String
	 */
	private File createZipFile() throws IOException {

		String suffix = "";
		if (getSuffix() != null) {
			suffix = "-" + getSuffix();
		}
	
		String fileName =
				getFilePrefix()
					+ "-"
					+ DATE_FORMAT.format(java.util.Calendar.getInstance().getTime())
					+ suffix
					+ ".zip";
		File file = null;
		if (getDirectory() != null) {
			file = new File(getDirectory(), fileName);
		} else {
			file = new File(fileName);
		}
		file.createNewFile();
		return file;
	
	}
	
	/**
	 * Zip all matching files.
	 * @param delete - if true, the zip'd file will be removed.
	 * @return void
	 */
	public void zipFiles(boolean delete) {
		try {
			File file = createZipFile();
			ZipOutputStream zipOS = new ZipOutputStream(
						new BufferedOutputStream(
								new FileOutputStream(file)));
			File d = getDirectory();
			if (d == null) {
				File test = new File("");
				d = test.getParentFile();
			}
			
			File files[] = d.listFiles(this);
			byte[] buffer = new byte[1000];
			for (int i=0; i<files.length; i++) {
				ZipEntry zipEntry = new ZipEntry(files[i].getName());
				zipEntry.setComment(files[i].getPath());
				zipEntry.setTime(files[i].lastModified());
				zipOS.putNextEntry(zipEntry);
				
				InputStream is = new BufferedInputStream(new FileInputStream(files[i]));
				int length;
				do {
					length = is.read(buffer);
					if (length>0) {
						zipOS.write(buffer, 0, length);
					}
				} while (length >= 0);
				
				zipOS.closeEntry();
			}
			zipOS.close();
			
			if (delete) {
				for (int i=0; i<files.length; i++) {
					files[i].delete();
				}
			}
		} catch (Exception e) {
			getLogger().error("Unable to zip files", e);
		}
	}
	/**
	 * Gets the suffix used in building the file name.  Defaults to none.
	 * @return the suffix property.
	 */
	public String getSuffix() {
		return suffix;
	}

	/**
	 * Sets the suffix used in building the file name.
	 * @param string the suffix property.
	 */
	public void setSuffix(String string) {
		suffix = string;
	}

	/**
	 * Returns a flag indiicating whether or not printing is enabled. 
	 * @return the printingEnabled property.
	 */
	public boolean isPrintingEnabled() {
		return printingEnabled;
	}

	/**
	 * Sets the printing enabled flag.
	 * @param b - the printing enabled flag.
	 */
	public void setPrintingEnabled(boolean b) {
		printingEnabled = b;
	}

	/**
	 * @return
	 */
	public boolean isMessageHeaderIncluded() {
		return messageHeaderIncluded;
	}

	/**
	 * @param b
	 */
	public void setMessageHeaderIncluded(boolean b) {
		messageHeaderIncluded = b;
	}
	/**
	 *  Implementation of java.io.FileFilter.accept.  Returns true
	 * if the passed file information matches a name generated by this FilePrinter.
	 * @see java.io.FileFilter#accept(java.io.File)
	 */
	public boolean accept(File pathname) {
		if (getDirectory() != null) {
			if (pathname.getParentFile() != null) {
				if (!getDirectory().equals(pathname.getParentFile())) {
					return false;
				}
				return false;
			}
		}
		
		// check the file
		try {
			StringTokenizer tokenizer = new StringTokenizer(pathname.getName(), "-");
			String prefix = tokenizer.nextToken();
			String time = tokenizer.nextToken();
			String uniquifier = tokenizer.nextToken();
			String suffix = null;
			if (getSuffix() != null) {
				suffix = tokenizer.nextToken();
			}
			String ext = tokenizer.nextToken().substring(1);	// skip the "."
			
			if (!getFilePrefix().equalsIgnoreCase(prefix) || !getExtension().equalsIgnoreCase(ext) ) {
				return false;
			}
			
			int u = DECIMAL_FORMAT.parse(uniquifier).intValue();
			Date d = DATE_FORMAT.parse(time);
			
			if (getSuffix() != null) {
				if (!getSuffix().equalsIgnoreCase(suffix)) {
					return false;
				}
			}
				
		} catch (Exception e) {
			return false;
		}
		
		return true;
	}

}
