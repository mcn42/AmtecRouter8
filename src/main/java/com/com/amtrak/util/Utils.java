package com.amtrak.util;

import java.util.Optional;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * A class to consolidate various generic utility methods for Amtec Routers
 *
 * @author miken
 */
public class Utils {

    private static final Logger logger = LogManager.getLogger(Utils.class);

    /**
     * This method attempts to determine the appropriate Amtec Territory from
     * the supplied String. It allows for the common abbreviation variants
     *
     * @param terrStr - A potential Territory String
     * @return An Optional Territory
     */
    public static Optional<Territory> determineTerritory(String terrStr) {
        if (terrStr == null || terrStr.isEmpty()) {
            return Optional.empty();
        }
        terrStr = terrStr.toUpperCase().replace(" ", "");
        Territory res = Territory.valueOf(terrStr);
        if (res != null) {
            return Optional.of(res);
        }
        for (Territory t : Territory.values()) {
            for (String name : t.getAltNames()) {
                if (terrStr.equals(name)) {
                    res = t;
                    break;
                }
            }
        }
        return Optional.ofNullable(res);
    }

    /**
     * Attempts to validate a Territory read from configuration. It will find
     * the appropriate Territory String if necessary, or return the original
     * value.
     *
     * @param terrIn A potential Territory String
     * @return The corrected or original Territory String
     */
    public static String validateTerritory(String terrIn) {
        Optional<Territory> oTerr = determineTerritory(terrIn);

        if (!oTerr.isPresent()) {
            logger.warn(String.format("Could not determine normalized Territory from Connections.xml: %s", terrIn));
        } else if (!terrIn.equalsIgnoreCase(oTerr.get().toString())) {
            logger.warn(String.format("The Connections.xml Territory value was changed from %s to %s", terrIn, oTerr.get().toString()));
            terrIn = oTerr.get().toString();
        }
        return terrIn;
    }
}
