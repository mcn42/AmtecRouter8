package com.amtrak.util;

import java.util.Optional;

/**
 * An enumeration of Amtec Territories with alternate names.
 * <br>
 * Usages:
 * <ul>
 * <li>ESB Router</li>
 * <li>CCTIP Router = all modes </li>
 * <li>RDT for Database Locations </li>
 * <li>The Attributes file</li>
 * <li>/L/router/router/config/Connections.xml</li>
 * </ul>
 *
 * MID and HUDSON are sourced from Confluence:
 * http://amtec-confluence:8090/spaces/AMTEC/pages/39649548/Unification+-+WS+attributes
 *
 * The rest must correspond to the RDT Database Territory names
 *
 * @author miken
 */
public enum Territory {
    CWEST(1, new String[]{"CETCW", "CETCWEST", "CW"}),
    PSCC(2, new String[]{"PS", "PENN"}),
    SED(3, new String[]{"SE"}),
    NED(4, new String[]{"NE"}),
    CND(5, new String[]{"CHI", "CN"}),
    MID(6, new String[]{"MI"}),
    HUDSON(7, new String[]{"HUD", "AH", "HUDSN"});

    private Territory(int code, String[] names) {
        this.code = code;
        this.altNames = names;
    }

    /**
     * Unique numeric Territory code. Codes 1 - 5 are used as TerritoryIds for
     * the RDT database
     */
    private final int code;

    /**
     * Alternate names/labels for this Territory
     */
    private final String[] altNames;

    public int getCode() {
        return code;
    }

    public String[] getAltNames() {
        return altNames;
    }

}
