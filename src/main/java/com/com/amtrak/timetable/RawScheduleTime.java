package com.amtrak.timetable;

/**
 * Insert the type's description here. Creation date: (9/26/2002 11:35:39 AM)
 * 
 * @author:
 */
public class RawScheduleTime {
    private java.lang.String locationName = null;

    private java.util.Calendar scheduledArrivalTime = null;

    private int sequenceNumber = -1;

    private java.util.Calendar departureTime = null;

    private String track = null;

    /**
     * RawScheduleTime constructor.
     */
    public RawScheduleTime() {
        super();
    }

    /**
     * Gets the departure time.
     * @return java.util.Calendar
     */
    public java.util.Calendar getDepartureTime() {
        return departureTime;
    }

    /**
     *Gets the location name.
     * @return java.lang.String
     */
    public java.lang.String getLocationName() {
        return locationName;
    }

    /**
     * Gets the arrival time.
     * 
     * @return java.util.Calendar
     */
    public java.util.Calendar getScheduledArrivalTime() {
        return scheduledArrivalTime;
    }

    /**
     * Gets the sequence number
     * @return int - the sequence number
     */
    public int getSequenceNumber() {
        return sequenceNumber;
    }

    /**
     * Sets the departure time.
     * 
     * @param newDepartureTime
     *                 java.util.Calendar
     */
    public void setDepartureTime(java.util.Calendar newDepartureTime) {
        departureTime = newDepartureTime;
    }

    /**
     * Sets the location name
     * 
     * @param newLocationName
     *                 java.lang.String
     */
    public void setLocationName(java.lang.String newLocationName) {
        locationName = newLocationName;
    }

    /**
     * Sets the scheduled arrival time.
     * @param newScheduledArrivalTime
     *                 java.util.Calendar
     */
    public void setScheduledArrivalTime(
            java.util.Calendar newScheduledArrivalTime) {
        scheduledArrivalTime = newScheduledArrivalTime;
    }

    /**
     * Sets the sequence number.
     * 
     * @param newSequenceNumber
     *                 
     */
    public void setSequenceNumber(int newSequenceNumber) {
        sequenceNumber = newSequenceNumber;
    }

    /**
     * Gets the track
     * 
     * @return Returns the track.
     */
    public String getTrack() {
        return track;
    }

    /**
     * Sets the track
     * 
     * @param track
     *                 The track to set.
     */
    public void setTrack(String track) {
        this.track = track;
    }
}
