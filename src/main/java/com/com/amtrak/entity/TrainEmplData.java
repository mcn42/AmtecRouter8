package com.amtrak.entity;

/**
 * Insert the type's description here.
 * Creation date: (12/6/2001 11:12:23 AM)
 * @author: 
 */
public class TrainEmplData extends com.amtrak.business.BusinessObject {
		private String craft = null;
		private String firstName = null;
		private String initial = null;
		private String lastName = null;
		private String signUpDate = null;
		private String signUpTime = null;

	
/**
 * TrainDetailData constructor comment.
 */
public TrainEmplData() {
	super();
}
public TrainEmplData( String craft, String firstName, String initial, String lastName, String signUpDate, String signUpTime ) {
	this.craft = craft;
	this.firstName = firstName;
	this.initial = initial;
	this.lastName = lastName;
	this.signUpDate = signUpDate;
	this.signUpTime = signUpTime;
}
// Place setters and getters for all fields here

public String getCraft() {
	return craft;
}
public String getFirstName() {
	return firstName;
}
/**
 * Insert the method's description here.
 * Creation date: (12/6/2001 11:21:19 AM)
 * @return java.lang.String
 */
public String getInitial() {
	return initial;
}
/**
 * Insert the method's description here.
 * Creation date: (12/6/2001 11:22:00 AM)
 * @return java.lang.String
 */
public String getLastName() {
	return lastName;
}
/**
 * Insert the method's description here.
 * Creation date: (12/6/2001 11:22:50 AM)
 * @return java.lang.String
 */
public String getSignUpDate() {
	return signUpDate;
}
/**
 * Insert the method's description here.
 * Creation date: (12/6/2001 11:23:22 AM)
 * @return java.lang.String
 */
public String getSignUpTime() {
	return signUpTime;
}
}
