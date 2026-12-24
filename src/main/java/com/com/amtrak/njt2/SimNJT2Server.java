package com.amtrak.njt2;

import java.io.IOException;
import java.io.OutputStream;
import java.net.Socket;

import org.w3c.dom.Document;

import com.amtrak.messagebean.beans.SimpleTCPServerConnection;
import com.amtrak.messageevent.MessageEvent;

public class SimNJT2Server extends SimpleTCPServerConnection {
	
	public MessageEvent processMessage (MessageEvent me)
	{
		getLogger().info(getName() + ": processMessage: " + me.getMessageSource() + " " + me.getContentName());
		super.processMessage(me);
		return me;
	}
	
	public MessageEvent sendMessage (MessageEvent me) {
		getLogger().info(getName() + ": sendMessage:\n" + me.getMessageSource() + " " + me.getContentName());
		byte[] ba = me.getXML();
		try {
			this.getConnectionSocket().getOutputStream().write(ba);
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return me;
	}

	public void sendMessage (String s) {
		Socket socket = getConnectionSocket();
		int port = getConnectionSocket().getPort();
		byte[] ba = s.getBytes();
		int len = ba.length;
		getLogger().info(getName() + ": sendMessage " + len + " bytes on local port: " + port + "\n " + s);
		try {
			OutputStream os = socket.getOutputStream();
			os.write(ba);
			os.flush();
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return;
	}

}
