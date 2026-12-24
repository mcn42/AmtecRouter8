package com.amtrak.messagebean;

/**
 * Handles a full duplex channel (such as TCP/IP) by providing
 * a formatter for both incoming and outgoing messages.
 *
 * @author: John Hoffmann
 */
public interface IOStreamFormatter extends InputStreamFormatter, OutputStreamFormatter {
}
