/*****
 **  01/11/2022 BB  UN-2495 update to log4j2
 *****/
package com.amtrak.esb;

import java.util.Calendar;

import javax.xml.datatype.DatatypeConfigurationException;
import javax.xml.datatype.DatatypeFactory;
import javax.xml.datatype.XMLGregorianCalendar;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class DateTimeFormatter {

	public enum TimeConvertType {
		DATE,
		TIME
	}
	

	public DateTimeFormatter() {
		super();
	}

	protected Logger getLogger() {
		return LogManager.getLogger(this.getClass().getName());
	}


	public XMLGregorianCalendar convertDate(Calendar c, TimeConvertType convertType) {
		XMLGregorianCalendar xgc = null;
		if (convertType == TimeConvertType.DATE) {
			String sd = new String();
			int yyyy = c.get(Calendar.YEAR);
			int mm = c.get(Calendar.MONTH) + 1;
			int dd = c.get(Calendar.DAY_OF_MONTH);
			sd = String.format("%04d-%02d-%02d",yyyy, mm, dd);
			try {
				xgc = DatatypeFactory.newInstance().newXMLGregorianCalendar(sd);
			} catch (DatatypeConfigurationException e2) {
				getLogger().error("Error creating gregorian calendar object for date: " + e2.getClass().getName());
			}
		}
		else if (convertType == TimeConvertType.TIME) {
			String st = new String();
			int hh = c.get(Calendar.HOUR_OF_DAY);
			int min = c.get(Calendar.MINUTE);
			int sec = c.get(Calendar.SECOND);
			st = String.format("%02d:%02d:%02d.000Z",hh, min, sec);
			try {
				xgc = DatatypeFactory.newInstance().newXMLGregorianCalendar(st);
			} catch (DatatypeConfigurationException e1) {
				getLogger().error("Error creating gregorian calendar object for time: " + e1.getClass().getName());
			}
		}
		return xgc;
	}




}
