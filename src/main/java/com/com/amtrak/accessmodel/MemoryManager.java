package com.amtrak.accessmodel;

import java.util.*;
/**
 * Semi-singleton memory manager for the Memory Access Model.
 *
 * The memory manager allows named things to be added, retrieved, and removed.
 *
 * This manager allows two options:
 *   1)  Memory is managed (saved and retrieved) for all threads in the JVM or,
 *   2)  Memory is managed on a thread basis by using the MemoryManager.Thread inner class for the thread.
 *
 * 
 * @author: John Hoffmann
 * 
 * Copyright (c) 2000
 * Corsair Systems, Inc.
 */
public class MemoryManager {

	// global memory manager heap - used by all non MemoryManager.Thread
	static private MemoryManager mm = null;
	static private boolean checkThreads = false;
	

	// keyed by class name
	private HashMap map = null;

	// my own versions of thread group and thread - used to manage memory on thread basis (usefull for batch processing)
	public static class MMThread extends java.lang.Thread {
		private MemoryManager memoryManager = null;
		// constructors
		public MMThread() { 
			super(); 
			checkThreads = true; 
		};
		public MMThread(Runnable target) { 
			super(target); 
			checkThreads = true; 
		};
		public MMThread(String name) { 
			super(name); 
			checkThreads = true; 
		};
		public MMThread(Runnable target, String name) { 
			super(target, name); 
			checkThreads = true;
		};
		public MMThread(ThreadGroup group, Runnable target) { 
			super(group, target); 
			checkThreads = true;
		};
		public MMThread(ThreadGroup group, String name) { 
			super(group, name); 
			checkThreads = true;
		};
		public MMThread(ThreadGroup group, Runnable target, String name) { 
			super(group, target, name); 
			checkThreads = true;
		};

		private MemoryManager getMemoryManager() {
			if (memoryManager==null) {
				memoryManager = new MemoryManager();
			}
			return memoryManager;
		};

;

	}

	public static class MMThreadGroup extends java.lang.ThreadGroup {
		private MemoryManager memoryManager = null;
		// constructors
		public MMThreadGroup(String name) { 
			super(name); 
			checkThreads = true;
		};
		public MMThreadGroup(MMThreadGroup parent, String name) {
			super(parent, name);
			checkThreads = true;
		};
		
		private MemoryManager getMemoryManager() {
			if (memoryManager==null) {
				memoryManager = new MemoryManager();
			}
			return memoryManager;
		};

;
	}
/**
 * MemoryManager constructor comment.
 */
private MemoryManager() {
	super();
	this.map = new HashMap();
}
/**
 * Gets the associated memory manager, either from the thread context we are running in or from the
 * global memory manager
 * 
 * @return com.amtrak.accessmodel.MemoryManager
 */
private static MemoryManager getMemoryManager() {

	// see if there is any possibility that there are 
	if (checkThreads) {
		if (Thread.currentThread() instanceof MemoryManager.MMThread) {
			return ((MemoryManager.MMThread)Thread.currentThread()).getMemoryManager();
		} else {
			// check the thread groups
			java.lang.ThreadGroup group = Thread.currentThread().getThreadGroup();
			while (group != null) {
				if (group instanceof MemoryManager.MMThreadGroup) {
					return ((MemoryManager.MMThreadGroup)group).getMemoryManager();
				} else {
					group = group.getParent();
				}
			}
		}
	}
	
	if (mm==null) {
		mm = new MemoryManager();
	}
	return mm;
}
/**
 * Gets an object from the shared memory area.
 * 
 * @return Object - the object, or null if not found.
 * @param name String - the name of the object to retreive.
 */
public static Object getMemoryObject(String name) {

	return getMemoryManager().map.get(name);

}
/**
 * Adds an object into the shared memory space.
 * 
 * @param name java.lang.String - the name to use to get the object.
 * @param object java.lang.Object - the object.
 */
public static void putMemoryObject(String name, Object object) {

	Object o = getMemoryManager().map.get(name);

	if ((o!=null) && (object!=o)) { // yes - we want to make sure it is the exact same object
		throw new IllegalArgumentException(name + " already in memory");
	}

	getMemoryManager().map.put(name, object);

}
/**
 * Removes an object from the shared memory area.
 * 
 * @return Object - the object being removed, or null if not found.
 * @param name String - the name of the object to remove.
 */
public static Object removeMemoryObject(String name) {

	return getMemoryManager().map.remove(name);

}
/**
 * Clears the memory area.
 *
 * Warning!!! This can have strange and evil side-effects if one hand is using the memory area, and the other
 * hand clears it.  Use at your own risk.  All shared memory objects will be removed.
 */
public static void removeSharedMemory() {

	getMemoryManager().map.clear();

}
}
