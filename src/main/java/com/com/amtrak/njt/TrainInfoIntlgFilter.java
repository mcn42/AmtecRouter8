/**
 *
 * 04/24/2017 BB SPR-U565 Minor changes for JAXB 2.0
 */

package com.amtrak.njt;

import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;

import com.amtrak.config.NJTConfiguration;

/**
 * @author John
 *
 * Filters out trains.  A train is passed to NJT if either: it is on the territory we are sending or 
 * if it is an NJT train or it was on the territory we are sending.
 */
public class TrainInfoIntlgFilter extends AbstractTrainInfoIntlgFilter {
    
    /**
     * 
     */
    public TrainInfoIntlgFilter() {
        super();
    }

    public void setAllowedInterlockings(Collection c) {
        allowedInterlockings = new HashSet();
        Iterator i = c.iterator();
        while (i.hasNext()) {
            allowedInterlockings.add( ( (NJTConfiguration.Interlocking)i.next()).getName() );
        }
    }

}
