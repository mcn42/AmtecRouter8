/*
 * Created on Jul 16, 2003
 *
 * To change the template for this generated file go to
 * Window>Preferences>Java>Code Generation>Code and Comments
 */
package com.amtrak.messagebean.beans;

import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.amtrak.messagebean.AbstractTCPServerManager;
import com.amtrak.messagebean.TCPConnection;
import com.amtrak.messageevent.MessageEvent;
import com.amtrak.messageevent.ReplyMessageEvent;
import com.amtrak.messageevent.RequestMessageEvent;

/**
 * @author jhoffmann
 *
 * Publishes on a specified port and allows multiple connections from other
 * systems.   Use this bean if:
 *   1)  there can be multiple simultaneous connections
 *   2)  messages to the foreign system are in response to requests (ie no unsolicited writes).
 * 
 * Properties:
 *   AllowedClients - if not empty, provides the list of client addresses allowed to connect.
 *   MaxConnections - if > 0, is the maximun number of simultenous connections allowed.
 */
public class TCPServerManager extends AbstractTCPServerManager {
	
	private List allowedClients = new ArrayList(); 
	private int maxConnections = 0;
	private Map idSet = new HashMap();
	private Set connectionSet = new HashSet();

	/**
	 * TCPServerManager constructor.
	 */
	public TCPServerManager() {
		super();
	}

	/** 
	 * Implementation of AbstractTCPConnectionManager.addMessage().
	 * 
	 * If the type of message is a request, it will put the id in the ids map, and change the source
	 * to the connection to provide two mechanisms for mapping the reply to the correct connection.
	 * @see com.amtrak.messagebean.AbstractTCPConnectionManager#addMessage(com.amtrak.messagebean.TCPConnection, com.amtrak.messageevent.MessageEvent)
	 */
	protected void addMessage(TCPConnection connection, MessageEvent message) {
		if (message instanceof RequestMessageEvent) {
			idSet.put(message.getMessageId(), connection);
			message.setSource(connection);
		}

	}

	/**
	 * Implementation of the AbstractTCPConnectionManager.connectionAccepted() method.  
	 * 
	 * Just increments the number of active connections.
	 * 
	 * @see com.amtrak.messagebean.AbstractTCPConnectionManager#connectionAccepted(com.amtrak.messagebean.TCPConnection)
	 */
	protected synchronized void connectionAccepted(TCPConnection connection) {
		connectionSet.add(connection);
		return;
	}

	/* Implementation of the AbstractTCPConnectionManager.connectionAllowed() method.
	 *  
	 * Verifies that the maxConnections have not been exceeded, and that the client is one that
	 * is allowed to connect.
	 * 
	 * @see com.amtrak.messagebean.AbstractTCPConnectionManager#connectionAllowed(java.net.Socket)
	 */
	protected boolean connectionAllowed(Socket connectionSocket) {
		if ((getMaxConnections()>0) && (getMaxConnections() >= connectionSet.size())) {
			getLogger().info(getName() + 
								": connection rejected - would exceed the maximum allowed connections (" + 
								getMaxConnections() +")");
			return false;
		}
		
		// see if the request is from an allowed client
		if (getAllowedClients().size()>0) {
			
			InetAddress addr = connectionSocket.getInetAddress();
			InetAddress allowAddr;
			boolean validClient = false;
			for (int i=0; (i<getAllowedClients().size()) && (!validClient); i++) {
				allowAddr = (InetAddress)getAllowedClients().get(i);
				if ( addr.getHostAddress().equals(allowAddr.getHostAddress()) ) {
					validClient=true;
				}
			}
			
			if (!validClient) {
				getLogger().error(getName() + ": connection rejected - client " +
						  addr.getHostAddress() + " is not on the list of allowed clients");	
				return false;
			}
		} 

	      
		return true;
	}

	/**
	 * Implementation of AbstractTCPConnectionManager.connectionDropped.  Decrements the number of active connections.
	 * 
	 * @see com.amtrak.messagebean.AbstractTCPConnectionManager#connectionDropped(com.amtrak.messagebean.TCPConnection)
	 */
	protected synchronized void connectionDropped(TCPConnection connection) {
		connectionSet.remove(connection);
		
		Set keys = idSet.keySet();
		for (Iterator i = keys.iterator(); i.hasNext();) {
			Object element = (Object) i.next();;
			if (idSet.get(element)==connection) {
				idSet.remove(element);
			}		
		}
	}

	/* (non-Javadoc)
	 * @see com.amtrak.messagebean.AbstractTCPConnectionManager#findConnection(com.amtrak.messageevent.MessageEvent)
	 */
	protected synchronized TCPConnection[] findConnection(MessageEvent message) {
		
		TCPConnection connection = null;
		if (message instanceof ReplyMessageEvent) {
			ReplyMessageEvent reply = (ReplyMessageEvent) message;
			if (connectionSet.contains(reply.getRequestMessage().getSource())) {
				connection = (TCPConnection) reply.getRequestMessage().getSource();
			} else if (idSet.containsKey(reply.getRequestMessage().getMessageId())) {
				connection = (TCPConnection) idSet.get(reply.getRequestMessage().getMessageId());
			}			
		}
		
		if (connection != null) {
			TCPConnection connectionArray[] = new TCPConnection[1];
			connectionArray[0] = connection;
			return connectionArray;
		}
		

		return null;
	}

	/* (non-Javadoc)
	 * @see com.amtrak.messagebean.AbstractTCPConnectionManager#getDefaultName()
	 */
	protected String getDefaultName() {
		return "TCPServerManager:" + getPort();
	}

	/**
	 * @return
	 */
	private List getAllowedClients() {
		return allowedClients;
	}


	/**
	 * @return
	 */
	public int getMaxConnections() {
		return maxConnections;
	}


	/**
	 * @param i
	 */
	public void setMaxConnections(int i) {
		maxConnections = i;
	}

	/**
	 * Adds an allowed client
	 * @param url java.lang.String
	 */
	public void addAllowedClient(String url) throws UnknownHostException {

		InetAddress addr[] = InetAddress.getAllByName(url);
		for (int i=0; i<addr.length; i++) {
			addAllowedClient(addr[i]);
		}
	
	
	}
	/**
	 * Adds an allowed client
	 * @param url java.lang.String
	 */
	public void addAllowedClient(InetAddress addr)  {

		getAllowedClients().add(addr);

	}
	/**
	 * Allows all clients by emptying the allowedClient list.
	 */
	public void allowAllClients() {

		getAllowedClients().clear();	
	}
}
