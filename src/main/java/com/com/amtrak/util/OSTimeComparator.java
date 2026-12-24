package com.amtrak.util;

import com.amtrak.messages.OSTime;
import java.util.Calendar;
import java.util.Comparator;
import java.util.GregorianCalendar;

import javax.xml.datatype.XMLGregorianCalendar;

/**
 * A timestamp-based comparator used to find the most recent OSTime 
 * 
 * @author MCN
 */
public class OSTimeComparator implements Comparator<OSTime> {

    @Override
    public int compare(OSTime os1, OSTime os2) {
        GregorianCalendar cal1 = (GregorianCalendar)os1.getTime();
        GregorianCalendar cal2 = (GregorianCalendar)os2.getTime();
        return cal1.compareTo(cal2);
    }

}
