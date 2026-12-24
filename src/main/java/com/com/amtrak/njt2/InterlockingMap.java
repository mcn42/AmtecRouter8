/***************************************************************************
*  IDENTIFICATION:
*
*	.TITLE	InterlockingMap.java
*
* COPYRIGHT (C) 2005
* Amtrak
*
* THIS SOFTWARE IS FURNISHED UNDER A LICENSE FOR USE ONLY ON A
* SINGLE  COMPUTER  SYSTEM AND MAY BE  COPIED  ONLY  WITH  THE
* INCLUSION OF THE ABOVE COPYRIGHT NOTICE.   THIS SOFTWARE, OR
* ANY OTHER COPIES THEREOF,  MAY  NOT BE PROVIDED OR OTHERWISE
* MADE  AVAILABLE TO  ANY OTHER PERSON EXCEPT  FOR USE ON SUCH
* SYSTEM AND TO ONE WHO AGREES TO THESE LICENSE TERMS.   TITLE
* TO AND OWNERSHIP  OF  THE SOFTWARE SHALL AT ALL TIMES REMAIN
* IN QEI INC.
*
*
*  DESCRIPTION:
*  See class JAVADOC comment, below.
*
*  Revision:
*  04/24/2017 BB SPR-U565 Cloned from njt version
*
***************************************************************************/
package com.amtrak.njt2;

import java.util.HashMap;

/**
 * Provides a map of trains and devices to interlocking */
public class InterlockingMap {
    
    public static String NEW_TRAIN = "New";
    public static String EXITED_TRAIN = "Exited";
    
    private static InterlockingMap instance = new InterlockingMap();
    
    private HashMap map = new HashMap(10000);

    /**
     * Returns the one and only instance of this class
     */
    public static InterlockingMap getInstance() {
        return instance;
    }
    /**
     * Singleton constructor.
     */
    private InterlockingMap() {
        super();
    }
    
    private String buildKey(String deviceId) {
        return "D."+deviceId;
    }
    
    private String buildKey(String rrCo, String train) {
        return "T." + rrCo + "." + train;
    }
    
    /**
     * Adds a device to the table
     * @param deviceId - the device id
     * @param intlg - the interlocking
     */
    public synchronized void addDevice(String deviceId, String intlg) {
        map.put(buildKey(deviceId), intlg);
    }
    
    /**
     * Adds a train to the table
     * @param rrCo - the railroad company
     * @param trainId - the train id
     * @param intlg - the interlocking
     */
    public synchronized void addTrain(String rrCo, String trainId, String intlg) {
        map.put(buildKey(rrCo, trainId), intlg);
    }
    
    /**
     * Removes a train fro the table
     * @param rrCo - the railroad company
     * @param trainId - the train id
     */
    public synchronized void removeTrain(String rrCo, String trainid) {
        map.remove(buildKey(rrCo, trainid));
    }
    
    /**
     * Gets the interlocking the device belongs to.
     * @param deviceId - the device to lookup
     * @return - the interlocking - can be null
     */
    public synchronized String getDeviceIntlg(String deviceId) {
        return (String)map.get(buildKey(deviceId));
    }
    
    /**
     * Gets the interlocking the train is in.
     * @param rrCo - the railroad company
     * @param trainId - the train id
     * @return - the interlocking - can be null
     */
    public synchronized String getTrainIntlg(String rrCo, String trainId) {
        return (String)map.get(buildKey(rrCo, trainId));
    }


}
