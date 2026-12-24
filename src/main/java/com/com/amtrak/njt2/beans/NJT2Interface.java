/**
 * 
 */
package com.amtrak.njt2.beans;

import com.amtrak.messagebean.beans.SimpleTCPClientConnection;
import com.amtrak.messageevent.MessageEvent;

/**
 * @author Ron Ploeg
 *
 */
public class NJT2Interface extends SimpleTCPClientConnection {
	
	public boolean connect() {
		getLogger().info("Start connect " + this.getName() + " " + this.getUrl() + "::" + this.getPort());
		super.connect();
		return true;
	}

	public MessageEvent processMessage(MessageEvent message) {
		super.processMessage(message);
		return message;
	}
}
