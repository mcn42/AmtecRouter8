package com.amtrak.esb;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Collectors;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.amtrak.config.ArrowConfiguration;
import com.amtrak.config.OSLocation;
import com.amtrak.config.OSLocation.Train;
import com.amtrak.messages.CetcOsTimesRequest;

/**
 * A class that centralizes all functions and data related to Arrow OSLocations.
 */

public class LocationManager {
    private final Logger logger = LogManager.getLogger(LocationManager.class.getCanonicalName());

    private final ArrowConfiguration configuration;
    private final String territory;

    /** All OSLocations */
    private final Map<String, List<OSLocation>> locationsByTerritory = new HashMap<>();
    /** OSLocations for current Territory */
    private List<OSLocation> osLocations = null;
    private Map<String, Set<String>> reverseTrainsByLocation = new TreeMap<>();

    /**
     * Creates a new LocationManager. A singleton will be owned by
     * OSRequestFormatter
     * 
     * @param configuration - config from arrow.xml
     * @param territory     - Territory from Connections.xml
     * 
     */
    public LocationManager(ArrowConfiguration configuration, String territory) {
        this.configuration = configuration;
        this.territory = territory.toUpperCase();
        this.buildOSLocationMap();
    }

    /**
     * Retrieves all OSLocations for the OS Name
     * 
     * @param osName - The OSLocation name
     * @return A List of OSLocations which may be empty
     */
    public List<OSLocation> getLocationsForName(String osName) {
        return osLocations.stream()
                .filter((loc) -> loc.isUpdateArrow())
                .filter((loc) -> loc.getName().equalsIgnoreCase(osName))
                .collect(Collectors.toList());
    }

    /**
     * Tests if a Train Id is a 'reverse direction' Train for the OSLocation
     * 
     * @param trainId - the numeric Train Id
     * @param osname  - the OSLocation name
     * @return true if a Reverse Direction Train for the OSLocation
     */
    public boolean isReverseTrain(String trainId, String osname) {
        Set<String> rev_trains = this.reverseTrainsByLocation.get(osname.toUpperCase());
        if (rev_trains == null)
            return false;
        return rev_trains.contains(trainId);
    }

    /**
     * Adjusts the times one hour back for Michigan OS Locations that should report
     * in Central Time
     * 
     * @param cetcRequest - the request.
     * @param location    - the location of the request.
     */
    public void adjustTimeZoneForCSTLocations(CetcOsTimesRequest cetcRequest,
            OSLocation location) {
        if (location.getTimeZone() != null && location.getTimeZone().equalsIgnoreCase("CST")) {
            cetcRequest.getTime().add(Calendar.HOUR, -1);
            getLogger().info(String.format(
                    "Adjusting Time for Central Time location '%s' for Train '%s'",
                    location.getArrowCode(), cetcRequest.getTrainId()));
        }
    }

    /**
     * Initializes all Locaion data
     * The ArrowConfiguration and Territory String must be non-null
     * 
     */
    private void buildOSLocationMap() {
        this.locationsByTerritory.clear();
        this.reverseTrainsByLocation.clear();

        getLogger().info(
                String.format("Building OS Location map: %d entries", this.configuration.getOSLocation().length));
        for (OSLocation loc : this.configuration.getOSLocation()) {
            if (loc.getTerritory() == null || loc.getTerritory().isEmpty()) {
                getLogger().error(String.format("Empty Territory for OS  '%s'", loc.getName()));
                continue;
            }

            String loc_terr = loc.getTerritory().toUpperCase();

            List<OSLocation> list = this.locationsByTerritory.get(loc_terr);
            if (list == null) {
                list = new ArrayList<>();
                getLogger().debug(String.format("OS Location List added for Territory %s.", loc_terr));
                this.locationsByTerritory.put(loc_terr.toUpperCase(), list);
            }
            list.add(loc);

            // Handle any 'reverse direction' Trains listed for the Location
            List<Train> loc_trains = loc.getTrain();
            if (loc_trains == null || loc_trains.isEmpty())
                continue;

            List<Train> rev_trains = loc_trains.stream()
                    .filter((tr) -> tr.isReverse())
                    .collect(Collectors.toList());
            if (rev_trains.isEmpty())
                continue;

            Set<String> trains = this.reverseTrainsByLocation.get(loc.getName());
            if (trains == null) {
                trains = new TreeSet<>();
                this.reverseTrainsByLocation.put(loc.getName().toUpperCase(), trains);
            }
            trains.addAll(rev_trains.stream().map((tr) -> tr.getName()).collect(Collectors.toSet()));
            logger.info(String.format("Added %d Reverse Direction Trains for Location '%s'",
                    rev_trains.size(), loc.getName()));

        }

        this.osLocations = this.locationsByTerritory.get(this.territory);

        if (this.osLocations == null || this.osLocations.isEmpty()) {
            getLogger().fatal(String.format("No OS Locations found for Territory %s.  Exiting...", this.territory));
            System.exit(2);
        }
        getLogger().info(String.format("%d OSLocations found for Territory %s:\n%s",
                this.osLocations.size(), this.territory,
                this.osLocations.stream().map((loc) -> loc.getName()).collect(Collectors.joining(","))));
    }

    private Logger getLogger() {
        return this.logger;
    }

}
