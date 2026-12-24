/*
 * Created on Oct 4, 2004
 *
 * To change the template for this generated file go to
 * Window>Preferences>Java>Code Generation>Code and Comments
 */
package com.amtrak.esb;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Iterator;

import com.amtrak.messagebean.beans.MessageQueue;
import com.amtrak.messageevent.MessageEvent;

/**
 * @author John Hoffmann
 *
 * Queues messages while the Arrow server is down for scheduled maintenance.
 */
public class XAAPIServerMaintenance extends MessageQueue {
    
    private class Outage {
        int day;
        int startMinutes;
        int endMinutes;
    }
    
    ArrayList outages = new ArrayList(10);

    /**
     * 
     */
    public XAAPIServerMaintenance() {
        super();
    }
    
    

    /* (non-Javadoc)
     * @see com.amtrak.messagebean.MessageListener#processMessage(com.amtrak.messageevent.MessageEvent)
     */
    public MessageEvent processMessage(MessageEvent message) {
        
        int newState = MessageQueue.PROCESS;
        
        if (outages.size()>0) {
            Calendar now = Calendar.getInstance();
            Iterator i = outages.iterator();
            while (i.hasNext()) {
                Outage outage = (Outage)i.next();
                if (now.get(Calendar.DAY_OF_WEEK) == outage.day) {
                    int minutes = now.get(Calendar.HOUR) * 60 + now.get(Calendar.MINUTE);
                    if ((minutes >= outage.startMinutes) && (minutes <= outage.endMinutes)) {
                        newState = MessageQueue.SUSPEND;
                    }
                }
            }
        }
        
        if (newState != getState()) {
            if (newState == MessageQueue.SUSPEND) {
                getLogger().info("XAAPI server unavailble due to scheduled maintenance, queuing requests");
            } else {
                getLogger().info("XAAPI scheduled maintenance complete, processing requests");
            }
        }
        
        
        setState(newState);
        return super.processMessage(message);
    }
    
    public void clearOutages() {
        outages.clear();
    }
    
    public void addOutage(int day, int startHour, int startMinutes, int endHour, int endMinutes) {
        Outage o = new Outage();
        o.day = day;
        o.startMinutes = startHour * 60 + startMinutes;
        o.endMinutes = endHour * 60 + endMinutes;
    }
}
