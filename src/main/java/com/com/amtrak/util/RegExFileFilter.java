/*
 * Created on Feb 7, 2004
 *
 * To change the template for this generated file go to
 * Window>Preferences>Java>Code Generation>Code and Comments
 */
package com.amtrak.util;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileFilter;
import java.io.InputStreamReader;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author jhoffmann
 *
 * FileFilter using reg-ex expressions.
 */
public class RegExFileFilter implements FileFilter {
	

	String pattern = ".*";
	Pattern regexPattern = null;	

	/**
	 * Constructor.
	 */
	public RegExFileFilter() {
		super();

	}
	
	

	/* (non-Javadoc)
	 * @see java.io.FileFilter#accept(java.io.File)
	 */
	public boolean accept(File pathname) {
		
		String filename = pathname.getPath();
		Matcher matcher = getRegexPattern().matcher(filename);
		return matcher.matches();
	}

	/**
	 * Gets the pattern
	 * @return - the pattern
	 */
	public String getPattern() {
		return pattern;
	}
	
	/**
	 * Gets the compiled pattern
	 */
	private Pattern getRegexPattern() {
		if (regexPattern == null) {
			regexPattern = Pattern.compile(getPattern());
		}
		return regexPattern;
	}

	/**
	 * Sets the pattern
	 * @param string
	 */
	public void setPattern(String string) {
		pattern = string;
		regexPattern = null;
	}

	public static void main (String[] argv) {
		
		String directory;
		String pattern;
		BufferedReader r = new BufferedReader(new InputStreamReader(System.in));
	
				
		while (true) {
			try {
				System.out.print("Directory: ");
				directory = r.readLine();
				if ( (directory == null) || 
				     (directory.length() == 0)) {
					return;
				}
				File f = new File(directory);
				if (!f.exists() || !f.isDirectory()) {
					System.out.println(directory + " is not a directory");
					continue;
				}
				System.out.print("Pattern: ");
				pattern = r.readLine();
				
				RegExFileFilter filter = new RegExFileFilter();
				filter.setPattern(pattern);
				
				File[] files = f.listFiles(filter);
				System.out.println("Files matching " + pattern + " in " + directory);
				for (int i=0; i<files.length; i++) {
					System.out.println("  " + files[i].getPath());
				}
			} catch (Exception e) {
				System.out.println("Exception thrown while trying to print directory");
				System.out.println(e.getMessage());
				e.printStackTrace();
			}
			
		}
		

	}
}
