package com.amtrak.util;

public interface MemoryMonitorResponder {
	
	public abstract void doLowMemory(long availMem, long lowThresholdMem);

}
