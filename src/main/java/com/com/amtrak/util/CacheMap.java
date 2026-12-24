/*
 * Created on Oct 1, 2003
 *
 * Copyright (c) Amtrak.
 */
package com.amtrak.util;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;

/**
 * Implementation of the java.util.Map interface that provides a fixed length
 * size to the cache by deleting the oldest element (LRU) in the cache when
 * the number of elements reaches the MaxElements property.
 * 
 * This is just an override of the LinkedHashMap class, implementing the
 * removeOldestElement() method.
 * 
 * @see java.util.LinkedHashMap
 * 
 * @author jhoffmann
 */
public class CacheMap<K, V> extends LinkedHashMap<K, V> {

	int maxElements;

	/**
	 * Creates a cache map, specifying a load factor. The maximum number of elements
	 * in
	 * the cache is set to the initialCapacity.
	 * 
	 * @param initialCapacity - the maximum number of elements
	 * @param loadFactor      - the load factor (@see java.util.HashMap)
	 */
	public CacheMap(int initialCapacity, float loadFactor) {
		super(initialCapacity, loadFactor);
		setMaxElements(initialCapacity);

	}

	/**
	 * Creates a cache map. The maximum number of elements in the cache is set to
	 * the initialCapacity.
	 * 
	 * @param initialCapacity - the initial capacity.
	 */
	public CacheMap(int initialCapacity) {
		super(initialCapacity);
		setMaxElements(initialCapacity);
	}

	/**
	 * Default constructor. The maximum number of elements in the cache is set to
	 * 100.
	 */
	public CacheMap() {
		super(100);
		setMaxElements(100);
	}

	/**
	 * Creates a cache map from a map. The maximum number of
	 * elements in the cache is set tothe passed map's size.
	 * 
	 * @param m - the map to copy.
	 */
	public CacheMap(Map<K, V> m) {
		super(m);
		setMaxElements(m.size());

	}

	/**
	 * @param initialCapacity
	 * @param loadFactor
	 * @param accessOrder
	 */
	public CacheMap(int initialCapacity, float loadFactor, boolean accessOrder) {
		super(initialCapacity, loadFactor, accessOrder);
		setMaxElements(initialCapacity);
	}

	/**
	 * Gets the maximum number of elements
	 * 
	 * @return - the maximum number of elements
	 */
	public int getMaxElements() {
		return maxElements;
	}

	/**
	 * Sets the maximum number of elements in the cache
	 * 
	 * @param i - the maximum number of elements
	 */
	public void setMaxElements(int i) {
		maxElements = i;
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see java.util.LinkedHashMap#removeEldestEntry(java.util.Map.Entry)
	 */
	protected boolean removeEldestEntry(Entry<K, V> eldest) {
		return (size() > getMaxElements());
	}

}
