package com.amtrak.esb;

import javax.xml.datatype.XMLGregorianCalendar;

import com.amtrak.UpdateTrainStatus.UpdateTrainStatusRQ.TrainStatusInfo;
import com.amtrak.UpdateTrainStatus.*;
import com.amtrak.UpdateTrainStatus.UpdateTrainStatusRQ.TrainStatusInfo.Status;
import com.amtrak.UpdateTrainStatus.UpdateTrainStatusRQ.TrainStatusInfo.Status.Arrival;
import com.amtrak.UpdateTrainStatus.UpdateTrainStatusRQ.TrainStatusInfo.Status.Departure;
import com.amtrak.esb.DateTimeFormatter.TimeConvertType;
import com.amtrak.util.*;
import com.amtrak.config.ArrowConnection;
import com.amtrak.config.ArrowOffset;
import com.amtrak.config.OSLocation;
import com.amtrak.config.OSLocation.Train;

import java.util.*;
import java.util.stream.Collectors;
import java.math.BigDecimal;

import com.amtrak.messageevent.*;
import com.amtrak.messages.CetcOsTimesRequest;

/**
 * Formats an OS request to the Arrow server.
 *
 * Requests other than a CetcOsTimesRequest message are ignored.
 *
 * @author: Ron Ploeg / John Hoffmann
 */
public class OSRequestFormatter extends
    com.amtrak.messagebean.AbstractMessagePipe {

    private static final String[] ALLOWED_SUFFIXES = {"SA", "SAT", "SU", "SUN", "SS", "SSH"};
    private static final com.amtrak.esb.DateTimeFormatter dtFormatter = new DateTimeFormatter();
    private static final BigDecimal osUpdateVersion = new BigDecimal("1.0");

    // MID-209 Added Territory attribute to OSLocation schema, new Map and List for
    // OS Locations by Territory
    // UN-4806 - Now centralized in LocationManager
    private LocationManager locManager;
    private POSFormatter posFormatter = null;
    private String territory;

    private ObjectFactory factory = new com.amtrak.UpdateTrainStatus.ObjectFactory();
    private com.amtrak.config.ArrowConfiguration fieldConfiguration = null;
    private ArrowConnection arrowConnection = null;
    private final CacheMap<String, Calendar> arrivalCache = new CacheMap<>();

    private Set<String> allowedSuffixes = null;

    /**
     * ArrowOSRequestFormatter constructor comment.
     */
    public OSRequestFormatter(String territory) {
        super();
        this.territory = territory;

        com.amtrak.config.ObjectFactory cof = new com.amtrak.config.ObjectFactory();
        fieldConfiguration = cof.createArrowConfiguration();
    }

    /**
     * Gets the configuration property (com.amtrak.config.ArrowConfiguration)
     * value.
     *
     * @return The configuration property value.
     * @see #setConfiguration
     */
    public com.amtrak.config.ArrowConfiguration getConfiguration() {
        return fieldConfiguration;
    }

    /**
     * Processes a message event.
     *
     * This function is called by MessageSource classes whenever a message is
     * generated.
     *
     * Convert a cetcRequest from CETC system (notification of change in OS
     * status) to one or more UpdateTrainStatusRQ messages to send to Arrow
     *
     * @param message com.amtrak.messagebean.MessageEvent - the message to be
     * processed.
     */
    public com.amtrak.messageevent.MessageEvent processMessage(
        com.amtrak.messageevent.MessageEvent message) {

        CetcOsTimesRequest cetcRequest;

        // getLogger().debug("ArrowSOAPOSRequestFormatter got a message\n");
        // is this a request from CETC?
        try {
            cetcRequest = (CetcOsTimesRequest) message.getContents();
        } catch (Exception e) {
            getLogger().error("Unexpected request type", e);
            return null;
        }
        getLogger().debug(() -> "ArrowSOAPOSRequestFormatter cetcRequest\n" + cetcRequest.toString());

        String trainId = trainName(cetcRequest.getTrainId());
        if (trainId == null) {
            getLogger().debug(() -> String.format("Skipping OS Update for non-numeric Train Id '%s'",
                cetcRequest.getTrainId()));
            return message;
        }

        // ok, we may have multiple Arrow locations mapped to a single
        // CETC West location, so we need to fire multiple messages.
        List<OSLocation> list = locManager.getLocationsForName(cetcRequest.getLocation());

        if (list.isEmpty()) {
            getLogger().debug(() -> String.format("Location '%s' is not an Arrow reporting location",
                cetcRequest.getLocation()));
            return message;
        }

        for (OSLocation location : list) {
            UpdateTrainStatusRQ request = factory.createUpdateTrainStatusRQ();
            TrainStatusInfo tsi = factory.createUpdateTrainStatusRQTrainStatusInfo();
            LocationType arrowLoc = new LocationType();

            request.setPOS(posFormatter.getPos());
            tsi.setUpdateType(TrainStatusUpdateType.MODIFY);
            request.setVersion(osUpdateVersion);
            arrowLoc.setLocationCode(location.getArrowCode());
            tsi.setStation(arrowLoc);
            tsi.setTrainNumber(trainId);

            // Used for arrivalCache
            String key = String.format("%s.%s", trainId, arrowLoc.getLocationCode());

            if (!isTrainTimed(trainId, location)) {
                continue;
            }

            // MID-188 Adjust time for Eastern Time requests that should report Central Time
            this.locManager.adjustTimeZoneForCSTLocations(cetcRequest, location);

            // build and add the status
            Status status = new Status();
            if (location.getArrowType().equalsIgnoreCase("ARRIVAL")
                || location.getArrowType().equalsIgnoreCase("BOTH")) {
                Arrival arrival = new Arrival();

                // adjust the time
                Calendar c;
                c = adjustTime(trainId, cetcRequest, location);
                if (c == null) {
                    continue;
                }

                // save the information to insure that we do not do
                // something real stupid
                // like update the times so that the departure time is
                // earlier than the
                // arrival time.
                if (location.getArrowType().equalsIgnoreCase("ARRIVAL")) {

                    arrivalCache.put(key, c);
                }

                XMLGregorianCalendar xgcDate = dtFormatter.convertDate(c, TimeConvertType.DATE);
                XMLGregorianCalendar xgcTime = dtFormatter.convertDate(c, TimeConvertType.TIME);
                getLogger().debug(() -> String.format("Train %s Run Date/Arrival Time at %s: %s / %s",
                    trainId,
                    xgcDate.toXMLFormat(),
                    xgcTime.toXMLFormat(),
                    location.getName()));

                arrival.setValue(xgcTime);
                status.setArrival(arrival);
                tsi.setPassingDate(xgcDate);
            }

            if (location.getArrowType().equalsIgnoreCase("DEPARTURE")
                || location.getArrowType().equalsIgnoreCase("BOTH")) {
                Departure departure = new Departure();

                // adjust the time
                Calendar c = adjustTime(trainId, cetcRequest, location);
                if (c == null) {
                    continue;
                }

                // save the information to insure that we do not do
                // something real stupid
                // like update the times so that the departure time is
                // earlier than the
                // arrival time. In general, we have accurate times for
                // arrivals, but
                // not necessarily for departures.
                if (location.getArrowType().equalsIgnoreCase(
                    "DEPARTURE")) {
                    Calendar arrivalTime = (Calendar) arrivalCache
                        .get(key);
                    if (arrivalTime != null) {
                        if (arrivalTime.after(c)) {
                            // use the arrival time.
                            c = arrivalTime;
                        }
                        arrivalCache.remove(key);
                    }
                }

                XMLGregorianCalendar xgcTime = dtFormatter.convertDate(c, TimeConvertType.TIME);
                getLogger().debug(() -> String.format("Train %s Departure Time at %s: %s",
                    trainId,
                    xgcTime.toXMLFormat(),
                    location.getName()));
                departure.setValue(xgcTime);
                status.setDeparture(departure);

                if (tsi.getPassingDate() == null) {
                    XMLGregorianCalendar xgcDate = dtFormatter.convertDate(c, TimeConvertType.DATE);
                    tsi.setPassingDate(xgcDate);
                    getLogger().debug(() -> trainId + " passing date based on departure: " + xgcDate.toXMLFormat());
                }
            }
            tsi.setStatus(status);
            request.setTrainStatusInfo(tsi);
            // Schedule date is not set (also was not set in previous version of code)

            JAXBXMLSource jaxb = new JAXBXMLSource(request);
            if (!jaxb.validateAndLog()) {
                continue;
            }

            // create an event and fire it.
            MessageEvent e = (MessageEvent) message.clone();
            e.setXmlSource(jaxb);
            fireMessageEvent(e);
        } // end of while loop.

        return message;

    }

    private boolean isTrainTimed(String train, OSLocation location) {
        if (location.getTrain().size() == 0) {
            return true;
        }

        Iterator<Train> i = location.getTrain().iterator();
        boolean hasNoIncludes = true;

        while (i.hasNext()) {
            Train trainType = (Train) i.next();
            //  Reverse trains should not be considered an Include
            if(trainType.isReverse()) continue;
            if (trainType.isInclude()) {
                hasNoIncludes = false;
                if (train.equals(trainType.getName())) {
                    return true;
                }
            } else {
                // excluded
                if (train.equals(trainType.getName())) {
                    getLogger()
                        .info(
                            "Arrow OS update for "
                            + train
                            + " at "
                            + location.getArrowCode()
                            + " cancelled - train is excluded for location ");
                    return false;
                }
            }

        }

        if (hasNoIncludes) {
            // there were no included trains, so all pass by default
            return true;
        }

        getLogger().info(
            "Arrow OS update for " + train + " at "
            + location.getArrowCode()
            + " cancelled - train is not included at location ");
        return false;
    }

    /**
     * Attempts to calculate the direction of a Train
     *
     * @param trainId - The nummeric Train Id
     * @param osName - the OS Name of the location
     * @return - the adjusted time, or null if we cannot determine the train
     * direction or track.
     */
    private Optional<String> determineTrainDirection(String trainId, String osName) {

        String direction = null;
        try {
            int numericId = Integer.parseInt(trainId);
            // Even/odd rule
            if (numericId % 2 == 0) {
                direction = "EAST";
            } else {
                // Currently checks the 30th St. exception for Keystone NY-bound Trains
                if (locManager.isReverseTrain(trainId, osName)) {
                    getLogger().info(String.format("Changing direction of 'reverse' train %s at %s to EAST", trainId,
                        osName));
                    direction = "EAST";
                } else {
                    direction = "WEST";
                }
            }
        } catch (NumberFormatException nfe) {
            getLogger().error("TrainID " + trainId + " is not numeric");
            return Optional.empty();
        }

        return Optional.ofNullable(direction);
    }

    /**
     * Adjusts the time based upon the location.
     *
     * @param trainId - the train id.
     * @param cetcRequest - the request.
     * @param location - the location of the request.
     * @return - the adjusted time, or null if we cannot determine the train
     * direction or track. Returning null stops message processing.
     */
    private Calendar adjustTime(String trainId, CetcOsTimesRequest cetcRequest,
        OSLocation location) {
        if (cetcRequest.getTime() == null) {
            return null;
        }

        Calendar c = new GregorianCalendar();
        c.setTimeInMillis(cetcRequest.getTime().getTimeInMillis());

        if (location.getArrowOffset() == null || location.getArrowOffset().length == 0) {
            // if there is no adjustment information, no adjustment is necessary.
            return roundTime(c);
        }

        // Adjustment information provided, look for it by track.
        String track = cetcRequest.getTrack();
        if (track == null || track.isEmpty()) {
            getLogger().error("TrainId " + trainId + " does not have a track");
            return null;
        }

        Optional<String> odir = this.determineTrainDirection(trainId, location.getName());
        if (!odir.isPresent()) {
            getLogger().warn(String.format("Couldn't determine direction for Train Id '%s'", trainId));
            return null;
        }

        for (ArrowOffset offset : location.getArrowOffset()) {
            String locationTrack = offset.getTrack();
            if ((track.equalsIgnoreCase(locationTrack) || locationTrack.equalsIgnoreCase("ALL"))
                && odir.get().equalsIgnoreCase(offset.getDirection())) {

                c.add(Calendar.SECOND, offset.getOffset());
                getLogger().info(String.format("Adjusted time for Train %s on Trk %s(%s) %s at '%s'/%s by %d",
                    trainId,
                    track,
                    offset.getTrack(),
                    odir.isPresent() ? odir.get() : "?",
                    location.getName(),
                    location.getArrowCode(),
                    offset.getOffset()));

                return roundTime(c);
            }
        }

        // No matching track/direction information, this train does not report
        //  at this Location
        return null;
    }

    /**
     * Rounds the calendar so that it is accurate to a second.
     *
     * @param c - the calendar to be rounded.
     * @return - a reference to c.
     */
    private Calendar roundTime(Calendar c) {
        // UN-4828 - Only round off milliseconds
        c.set(Calendar.MILLISECOND, 0);
        return c;
    }

    /**
     * Converts a raw name into a name recognized by Arrow: 1) Trims the name
     * from PSCC/CETC 2) Breaks it into 2 parts - the leading digits and the
     * suffix, which starts with first non-digit. 3) Verifies that suffix is
     * either empty or is a valid suffix by looking it up in the allowedSuffixes
     * set. 4) If it is allowed, and if there is at least 1 digit, returns the
     * digits as the parsed train name.
     *
     * @param rawName
     * @return - null: name is invalid not-null: train name (number).
     */
    public String trainName(String rawName) {
        String trainId = rawName.trim();
        StringBuffer digits = new StringBuffer();
        StringBuffer suffix = new StringBuffer();

        int i;
        for (i = 0; i < trainId.length(); i++) {
            if (Character.isDigit(trainId.charAt(i))) {
                digits.append(trainId.charAt(i));
            } else {
                break;
            }
        }

        for (; i < trainId.length(); i++) {
            suffix.append(trainId.charAt(i));
        }

        if ((suffix.length() > 0)
            && (!getAllowedSuffixes().contains(suffix.toString().toUpperCase()))) {
            // not a valid suffix
            return null;
        }

        if (digits.length() == 0) {
            // no digits
            return null;
        }

        return digits.toString();

    }

    /**
     * Sets the configuration property (com.amtrak.config.ArrowConfiguration)
     * value.
     *
     * This property must be set prior to message processing.
     *
     * @param configuration The new value for the property.
     * @see #getConfiguration
     */
    public void setConfiguration(com.amtrak.config.ArrowConfiguration configuration) {
        fieldConfiguration = configuration;
        if (this.fieldConfiguration != null) {
            locManager = new LocationManager(configuration, territory);
        }
    }

    /**
     * Gets the connection information
     *
     * @return - the connection information
     */
    public ArrowConnection getArrowConnection() {
        return arrowConnection;
    }

    /**
     * Sets the connection information
     *
     * @param connection - the connection information.
     */
    public void setArrowConnection(ArrowConnection connection) {
        arrowConnection = connection;
        posFormatter = new POSFormatter(connection);
    }

    /**
     * Contains a set of the valid suffixes for train name. If the suffix is not
     * valid, the train will not be passed to Arrow. Valid - 198SU (passed as
     * 198) Invalid - 198MO (not passed).
     *
     * @return Returns the allowedSuffixes.
     */
    private Set<String> getAllowedSuffixes() {
        if (allowedSuffixes == null) {
            allowedSuffixes = Arrays.stream(ALLOWED_SUFFIXES).collect(Collectors.toSet());
        }
        return allowedSuffixes;
    }

    private static class POSFormatter {

        private static ArrowConnection connectParams;
        private static POSType pos;

        public POSFormatter() {
            super();
        }

        public POSFormatter(ArrowConnection connectParams) {
            super();
            this.setConnectParams(connectParams);
        }

        public static ArrowConnection getConnectParams() {
            return connectParams;
        }

        public void setConnectParams(ArrowConnection connectParams) {
            POSFormatter.connectParams = connectParams;
        }

        private POSType getPos() {
            if (pos == null) {
                pos = new POSType();
                SourceType source = new SourceType();
                UniqueIDType u = new UniqueIDType();
                CompanyNameType co = new CompanyNameType();
                co.setCompanyShortName(getConnectParams().getPartnerName());
                u.setID(getConnectParams().getPartnerId());
                u.setType("WMI");
                u.setCompanyName(co);
                source.setRequestorID(u);
                pos.getSource().add(source);
            }
            return pos;
        }
    }
}
