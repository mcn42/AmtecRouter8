/**
 * 
 * 04/24/2017 BB SPR-U565 Changes for JAXB 2.0
 *  08/22/2017 BB/RP SPR-U598 Modifications for unit testing receiving data from NJT
 */
package com.amtrak.njt2;

import java.util.Iterator;
import java.util.ListIterator;
import java.util.List;

import com.amtrak.messagebean.beans.Log4JPrinter;
import com.amtrak.messageevent.MessageEvent;
import com.amtrak.messages.AuditMessage;
import com.amtrak.messages.TrainInfo;
import com.amtrak.messages.impl.AuditMessageImpl;
import com.amtrak.messages.impl.TrainInfoImpl;
import com.amtrak.njt2msgs.DeviceStatus;
import com.amtrak.njt2msgs.InitConnection;
import com.amtrak.njt2msgs.InitConnection.Intlg;
import com.amtrak.njt2msgs.Train;
import com.amtrak.njt2msgs.TrainStatus;
import com.amtrak.njt2msgs.DeviceStatus.Bridge;
import com.amtrak.njt2msgs.DeviceStatus.Circuit;
import com.amtrak.njt2msgs.DeviceStatus.ExitBlock;
import com.amtrak.njt2msgs.DeviceStatus.InterlockingTrackBlock;
import com.amtrak.njt2msgs.DeviceStatus.Signal;
import com.amtrak.njt2msgs.DeviceStatus.Switch;
import com.amtrak.njt2msgs.DeviceStatus.TrackBlock;
import com.amtrak.njt2msgs.DeviceStatus.Traffic;
import com.amtrak.njt2msgs.impl.DeviceStatusImpl;
import com.amtrak.njt2msgs.impl.InitConnectionImpl;
import com.amtrak.njt2msgs.impl.TrainImpl;
import com.amtrak.njt2msgs.impl.TrainStatusImpl;
import com.amtrak.util.NoMarshallableAvailable;

/**
 * @author Ron
 * 
 *
 */
public class SimPrinter extends Log4JPrinter {
	
	private String aka = "";
	
	public MessageEvent processMessage(MessageEvent me) {
		
		try {
			Object o = me.getContents();
			if (me.getMessageSource().compareTo("GIPInterface") == 0){
				getLogger().debug("Ignoring message received from " + me.getMessageSource() + " " + me.getContentName() + " " + me.getMessageType() + " " + o.getClass().getName());
				return me;
			}
			if (o instanceof DeviceStatusImpl) {
				DeviceStatus ds = (DeviceStatus) o;
				getLogger().info(this.getClass().getName() + " " + this.getName() + " device status message " + ds.getSeqNo() + " with " + ds.getSignalOrSwitchOrCircuit().size() + " devices");
		        List<Object> l = ds.getSignalOrSwitchOrCircuit();
		        ListIterator<Object> iter = l.listIterator(l.size());
				
				//Iterator iter = ds.getSignalsAndSwitchesAndCircuits().iterator();
				while (iter.hasNext()) {
					Object je = iter.next();
					
					if (je instanceof Circuit) {
						Circuit dev = (Circuit) je;
						getLogger().info("Circuit: " + dev.getId() + " " + dev.getFlags());
					}
					else if (je instanceof ExitBlock) {
						ExitBlock dev = (ExitBlock) je;
						getLogger().info("ExitBlock: " + dev.getId() + " " + dev.getFlags());
					}
					else if (je instanceof InterlockingTrackBlock) {
						InterlockingTrackBlock dev = (InterlockingTrackBlock) je;
						getLogger().info("InterlockingTrackBlock: " + dev.getId() + " " + dev.getFlags());
					}
					else if (je instanceof Signal) {
						Signal dev = (Signal) je;
						getLogger().info("Signal: " + dev.getId() + " " + dev.getFlags());
					}
					else if (je instanceof Switch) {
						Switch dev = (Switch) je;
						getLogger().info("Switch: " + dev.getId() + " " + dev.getFlags());
					}
					else if (je instanceof TrackBlock) {
						TrackBlock dev = (TrackBlock) je;
						getLogger().info("TrackBlock: " + dev.getId() + " " + dev.getFlags());
					}
					else if (je instanceof Traffic) {
						Traffic dev = (Traffic) je;
						getLogger().info("Traffic: " + dev.getId() + " " + dev.getFlags());
					}
					else if (je instanceof Bridge) {
						Bridge dev = (Bridge) je;
						getLogger().info("Bridge: " + dev.getId() + " " + dev.getFlags());
					}

				}
			} else if (o instanceof TrainStatusImpl) {
				TrainStatus ts = (TrainStatus) o;
				getLogger().info("TrainStatus " + this.getName() + " train status message " + ts.getSeqNo() + " with " + ts.getTrain().size() + " trains");
				Iterator<Train> iter = ts.getTrain().iterator();
				while (iter.hasNext()) {
					Object o2 = iter.next();
					if (o2 instanceof TrainImpl) {
						Train t = (Train) o2;
						String tc = new String();
						if (t.getCircuit() != null) {
//							tc = " " + ts.getOrigin()+ "-" + t.getCircuit().getId().substring(4);
							tc = " " + t.getCircuit().getId();
						}
						getLogger().info(aka + "TrainStatus RR=" + t.getRR() + ", TrainID=" + t.getId() + ", Dir=" + t.getDir()+ ", Circuit=" + tc + ", Status=" + t.getStatus() + ", Delete=" + t.isDelete());
					}
				}
			} else if (o instanceof TrainInfoImpl) {
				TrainInfo ti = (TrainInfo) o;
				String tc = new String();
				if (ti.getCircuit() != null) {
					tc = " " + ti.getCircuit().getIntlg() + "-" + ti.getCircuit().getId(); 
				}
				getLogger().info(aka + " TrainInfo RR=" + ti.getRRCompany() + ", TrainID=" + ti.getTrainID() + ", Dir=" + ti.getDirection() + ", Circuit=" + tc + ", Status=" + ti.getTrainStatus());
			} else if (o instanceof InitConnectionImpl) {
				InitConnection init = (InitConnection) o;
				getLogger().info(aka + " InitConnection " + init.getOrigin());
				Iterator<Intlg> iter = init.getIntlg().iterator();
				while (iter.hasNext()) {
					Object o3 = iter.next();
					getLogger().info(aka + " InitConnection " + o3.getClass().getName());
				}
			} else if (o instanceof AuditMessageImpl) {
				AuditMessage msg = (AuditMessage) o;
				getLogger().info(aka + " AuditMessage " + msg.getAuditCode() + " " + msg.getAuditText());
			} else {
				getLogger().info(aka + " Unexpected message type " + o.getClass().getName() + " received from " + me.getMessageSource());
			}
		} catch (NoMarshallableAvailable e) {
			getLogger().error("No marshallable available");
			e.printStackTrace();
		}
		super.processMessage(me);
		
		return me;
	}

	public void setAka(String aka) {
		this.aka = aka;
	}

	public String getAka() {
		return aka;
	}


}
