package com.amtrak.messagebean;

/**
 * Classes implementing this interface are controllable through ControlMessageEvents by exposing
 * a message pipe that processes the control messages.
 *
 * @author: John Hoffmann
 */
public interface Controllable extends java.util.EventListener {
/**
 * Insert the method's description here.
 * Creation date: (1/18/2002 1:01:36 PM)
 * @return boolean
 * @param event com.amtrak.messageevent.ControlMessageEvent
 */
boolean processControlMessage(com.amtrak.messageevent.ControlMessageEvent event);
}
