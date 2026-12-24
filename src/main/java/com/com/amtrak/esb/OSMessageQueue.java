/*
 * Created 07/28/2017 By Ron Ploeg
 * Extension of MessageQueue to improve Linkage of retry handling and the message queue.
 *  4/19/2023  PasA UN-3103 Replace com.sun library call with javax.xml.ws.WebServiceException
 * 
 */
package com.amtrak.esb;

import java.util.Iterator;

import com.amtrak.UpdateTrainStatus.UpdateTrainStatusRQ;
import com.amtrak.UpdateTrainStatus.UpdateTrainStatusRQ.TrainStatusInfo.Status.Arrival;
import com.amtrak.UpdateTrainStatus.UpdateTrainStatusRQ.TrainStatusInfo.Status.Departure;
import com.amtrak.messagebean.MessageListener;
import com.amtrak.messagebean.beans.AbstractRetryBean;
import com.amtrak.messagebean.beans.MessageQueue;
import com.amtrak.messageevent.MessageEvent;
import com.amtrak.util.NoMarshallableAvailable;



/**
 * @author Ron Ploeg
 *
 * Message queue for out bound OS messages including retry logic.
 */
public class OSMessageQueue extends MessageQueue {
    
	private OSRetryBean retryBean;
	
	
    public OSRetryBean getRetryBean() {
		return retryBean;
	}

	public void setRetryBean(OSRetryBean retryBean) {
		this.retryBean = retryBean;
	}



	public OSMessageQueue() {
        super();
    }
	
	/*
	 * For debugging only
	 */
	protected void displayList() {
		Iterator<MessageEvent> iter = getList().listIterator();
		int i = 0;
		while (iter.hasNext()) {
	        MessageEvent msg = iter.next();
	        Object obj;
	        StringBuffer sb = new StringBuffer("");
			try {
				obj = msg.getContents();
	            if ( obj instanceof UpdateTrainStatusRQ ) {
	 				UpdateTrainStatusRQ uts = (UpdateTrainStatusRQ) obj;
	            	sb.append(formatOSContext(uts));
	        		getLogger().info("--- " + getQueueName() + " Position: " + i + " " + sb);
	              }
			} catch (NoMarshallableAvailable e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
				sb.append(" Not able to unmarshal message contents");
	    		getLogger().info("--- Position: " + i + " " + sb);
			}
			i++;
		}
	    return;
	}
    

	protected String formatOSContext(UpdateTrainStatusRQ uts) {
		StringBuffer b = new StringBuffer("");
		b.append(uts.getTrainStatusInfo().getTrainNumber());
		b.append(" ");
		b.append(uts.getTrainStatusInfo().getStation().getLocationCode());
		b.append(" ");
		b.append(uts.getTrainStatusInfo().getPassingDate().toXMLFormat());
		b.append(" Arr: ");
	
		Arrival arrival = uts.getTrainStatusInfo().getStatus().getArrival();
		if (arrival==null) {
			b.append("none");
		} else {
			b.append(arrival.getValue().toXMLFormat());
		}
	
		b.append(" Dep: ");
	
		Departure depart = uts.getTrainStatusInfo().getStatus().getDeparture();
		if (depart==null) {
			b.append("none");
		} else {
			b.append(depart.getValue().toXMLFormat());
		}
		return b.toString();
	}

	
	public MessageEvent processMessage(MessageEvent message) {

	    // if we are processing messages, make sure the consumer thread is
	    //  alive
	    getLogger().debug("processMessage: state = " + getState() + 
	            " thread = " + getConsumerThread().getName() + 
	            " is alive = " + getConsumerThread().isAlive() +
	            " queue = " + getQueueName());
	     if ((getState()==PROCESS) && !getConsumerThread().isAlive()) {
	         getLogger().debug("processMessage: Calling startThread");
	        startThread();
	    }
	    
	    putMessage(message);
	    
	    return message;
	}

	public synchronized void putMessage(MessageEvent message) {

	    // first, add the message to the queue (don't bother if we are eating messages)
	    if (getState() != CONSUME) {
	    	if (getList().size() > 0) {
	            AbstractRetryBean.RetryTimerHandler handler = getRetryBean().getRetryTimers().get(message.getMessageId());
	            if (handler != null) {
		            if (handler.getRetryCount() < getRetryBean().getMaxRetries()) {
			            MessageEvent firstMsg = getList().get(0);
			    		if (firstMsg.getMessageId().compareTo(message.getMessageId()) != 0) {
			    	    	// if this is a retry message, we insert it at the beginning of the list
			    	   	   	if (firstMsg.getMessageId().after(message.getMessageId())) {
			        	   		getList().add(0, message);
			              	} else {
			            		getList().add(message);
			            	}
			    		}
		            }
	            } else { // No retry handler so just add it to the list.
            		getList().add(message);
	            }
	            
	       	} else { // Empty list, just add the new guy, if its not over the max retries.
	            AbstractRetryBean.RetryTimerHandler handler = getRetryBean().getRetryTimers().get(message.getMessageId());
	            if (handler != null) {
		            if (handler.getRetryCount() < getRetryBean().getMaxRetries()) {
			    		getList().add(message);
		            }
	            } else {
            		getList().add(message);
	            }
	    	}
	    } else { // State is CONSUME, nothing to do.
	        return;
	    }
	    
	    // next, check to see if we are processing messages.  If so, notify the 
	    //   consumer thread.
	    // getLogger().info("putMessage: List size = " + getList().size() + " waiting = " + waiting);
	    if ((getState()==PROCESS) && (getList().size()==1)) {
	        waiting=false;
	        notifyAll();
	        return;
	    }
	    
	    // finally, check to see if the list size is large and we are waiting for notification.
	    //   this indicates something bizarre happened.
	    if ( (getState()==PROCESS)  && (getList().size()>0)) {
	        if( waiting )
	            getLogger().info(getQueueName() + ": Odd state - it is waiting while it has " + getList().size() + " messages to process. (notifyAll called)");
	        else
	            getLogger().info(getQueueName() + ": Odd state - " + getList().size() + " messages in queue. Not Waiting (notifyAll called)");
	        waiting=false;
	        notifyAll();
	        return;
	    }
	    
	}

	public void run() {
	    while (!shutdown) {
	        MessageEvent message = null;
	        try {
	            message = getMessageToSend();
	            if (message != null) {
	                MessageListener listener = getMessageListener();
	                
	                if (listener != null) {
	                    listener.processMessage(message);
	                }
					long id = message.getMessageId() == null?-1L:message.getMessageId().getTimeInMillis();
	                getLogger().info(String.format("Message %s processed for queue %s", id, getQueueName()));
	            } else {
					getLogger().error(String.format("NULL Message sent to queue %s", getQueueName()));
				}
	        }
	        catch (Exception e) {
				String msg = String.format("%s caught, unable to send message in Queue %s: %s", e.getClass().getName(), getQueueName(),e.getMessage());
	            getLogger().error(msg,e);
	            if (message != null) {
	                getLogger().debug("UNSENT MESSAGE WAS: \n" + message.toString());
					AbstractRetryBean.RetryTimerHandler handler = getRetryBean().getRetryTimers().get(message.getMessageId());
					if (handler != null) {
						getList().remove(message);
					}
	            } else {
					getLogger().error(String.format("NULL Message in error handler for queue %s", getQueueName()));
				}
	        }
	    }
	    // if we are out of the loop, we've shutdown.  Clear the consumerThread.
	    consumerThread = null;
	    shutdown = false;        // this thread is shutdown
	}
    

	protected synchronized MessageEvent getMessageToSend() {

	    // we'll loop forever, until we get something.
	    while (true) {
	        if ((getList().size()!=0) && (getState() == PROCESS) ) {
	            return (MessageEvent) getList().remove(0);
	        } else {
	            // either not processing or nothing on the list - wait forever.
	            try {
	                waiting = true;
	                getLogger().debug("getMessageToSend: Waiting, Queue = "+ getQueueName()  + " state = " + getState());
	                wait();
	            } catch (InterruptedException ie) { waiting = false;};
	        }
	    }
	    
	}
    /* (non-Javadoc)
     * @see com.amtrak.messagebean.MessageListener#processMessage(com.amtrak.messageevent.MessageEvent)
     */
     
 }
