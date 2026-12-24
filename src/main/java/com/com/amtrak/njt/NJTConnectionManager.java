/***************************************************************************
 *  IDENTIFICATION:
 *
 *	.TITLE	NJTStreamFormatterFactory.java
 *
 * COPYRIGHT (C) 2004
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
 *  IDENTIFICATION:                                            
 *  Id = $Id$
 * 
 *  DESCRIPTION:
 *  See class JAVADOC comment, below.
 *
 * 09/05/2017 BB/RP SPR-U598 Modifications for unit testing receiving data from NJT 
***************************************************************************/
package com.amtrak.njt;

import java.net.Socket;
import java.util.ArrayList;
import java.util.Arrays;

import com.amtrak.messagebean.AbstractTCPServerManager;
import com.amtrak.messagebean.IOStreamFormatter;
import com.amtrak.messagebean.IOStreamFormatterFactory;
import com.amtrak.messagebean.TCPConnection;
import com.amtrak.messageevent.MessageEvent;

/**
 * @author John Hoffmann
 * 
 * Factory for creating NJTStreamFormmaters
 */
public class NJTConnectionManager extends AbstractTCPServerManager implements
        IOStreamFormatterFactory {

    TCPConnection[] connections = new TCPConnection[0];

    String origin;

    /**
     *  
     */
    public NJTConnectionManager(String origin) {
        super();
        this.origin = origin;
    }

    protected void addMessage(TCPConnection connection, MessageEvent message) {
        return;
    }

    protected synchronized void connectionAccepted(TCPConnection connection) {
        ArrayList<TCPConnection> list = new ArrayList<TCPConnection>(Arrays.asList(connections));
        list.add(connection);
        connections = (TCPConnection[]) list.toArray(new TCPConnection[list
                .size()]);
    }

    protected boolean connectionAllowed(Socket connectionSocket) {
        return true;
    }

    protected synchronized void connectionDropped(TCPConnection connection) {
        ArrayList<TCPConnection> list = new ArrayList<TCPConnection>(Arrays.asList(connections));
        list.remove(connection);
        connections = (TCPConnection[]) list.toArray(new TCPConnection[list.size()]);
    }

    protected synchronized TCPConnection[] findConnection(MessageEvent message) {
        return connections;
    }

    protected String getDefaultName() {
        return "NJTransit";
    }

    /*
     * (non-Javadoc)
     * 
     * @see com.amtrak.messagebean.IOStreamFormatterFactory#getInstance()
     */
    public IOStreamFormatter getInstance() {
        NJTOutStreamFormatter formatter = new NJTOutStreamFormatter();
        formatter.setOrigin(origin);
        return formatter;
    }

    public IOStreamFormatterFactory getIoStreamFormatterFactory() {
        return this;
    }

    public void setIoStreamFormatterFactory(IOStreamFormatterFactory factory) {
        throw new UnsupportedOperationException(
                "setIOStreamFormatter() not supported");
    }

	public String toString() {
		// TODO Auto-generated method stub
		return null;
	}

}
