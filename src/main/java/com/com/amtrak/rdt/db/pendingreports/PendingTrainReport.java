package com.amtrak.rdt.db.pendingreports;

import com.amtrak.util.TypeSafeEnum;

/**
 * Represents a row in the PendingTrainReports table in the RDT SQL database.
 * Creation date: (12/10/2002 12:56:50 PM)
 * @author: 
 */
public class PendingTrainReport extends com.amtrak.business.BusinessObject {

	public static final transient ReportStatus COMPLETED = new ReportStatus("Completed");
	public static final transient ReportStatus PENDING = new ReportStatus("Pending");
	public static final transient ReportStatus FAILED = new ReportStatus("Failed");
	
	public static final transient RequestType REPORT = new RequestType("Report");
	public static final transient RequestType DELETE = new RequestType("Delete");

	public String sessionId;
	public String trainName;
	public String rrAbbr;
	public Integer locationId;
	public Integer trackId;
	public java.sql.Timestamp time;
	public String reportStatus = PENDING.toString();
	public String requestStatus;
	public String requestType = REPORT.toString();
	public String errorText = "";
	public java.sql.Timestamp timeAdded;                       

	public static final class ReportStatus extends TypeSafeEnum {

		private ReportStatus(String theName) {
			super(theName);
		}

	};
	
	public static final class RequestType extends TypeSafeEnum {
		private RequestType(String theType) {
			super(theType);
		}
	}
	
	

	/**
	 * ReportedTrain constructor comment.
	 */
	public PendingTrainReport() {
		super();
	}
	/**
	 * Gets the location id
	 * @return Integer
	 */
	public Integer getLocationId() {
		return locationId;
	}
	/**
	 * Gets the reported time.
	 * @return java.sql.Timestamp
	 */
	public java.sql.Timestamp getTime() {
		return time;
	}
	/**
	 * Gets the track id.
	 * @return Integer
	 */
	public Integer getTrackId() {
		return trackId;
	}
	/**
	 * Gets the trainName
	 * @return Integer
	 */
	public String getTrainName() {
		return trainName;
	}
	/**
	 * Sets the location id
	 * @param newLocationId Integer
	 */
	public void setLocationId(Integer newLocationId) {
		locationId = newLocationId;
	}
	/**
	 * Sets the reported time
	 * @param newTime java.sql.Timestamp
	 */
	public void setTime(java.sql.Timestamp newTime) {
		time = newTime;
	}
	/**
	 * Sets the track id 
	 * @param newTrackId Integer
	 */
	public void setTrackId(Integer newTrackId) {
		trackId = newTrackId;
	}
	/**
	 * Sets the train name
	 * @param newTrainId String
	 */
	public void setTrainName(String newTrainName) {
		trainName = newTrainName;
	}

	/**
	 * Sets the ReportStatus field
	 * @param r - the new value.
	 */
	public void setReportStatus(ReportStatus r) {
		// save it as a string - its persistence value.
		reportStatus = (r==null ? null : r.toString());

	}

	/**
	 * Sets the ReportStatus field (via string)
	 * @param r = the new value.
	 * If r is invalid, an IllegalArgument exception is thrown
	 */
	public void setReportStatus(String status) throws IllegalArgumentException {

		if (status != null) {
			ReportStatus rs = (ReportStatus)ReportStatus.toEnum(status);
			if (rs==null) {
				throw new IllegalArgumentException(status + " is not a valid ReportStatus");
			}
		}
		reportStatus = status;
	}

	/**
	 * Gets the ReportStatus field.
	 * @return - the ReportStatus;
	 */
	public ReportStatus getReportStatus() {
		// convert it from its persistent value.
		if (reportStatus != null) {
			return (ReportStatus) ReportStatus.toEnum(reportStatus);
		} else {
			return null;
		}
	}
	
	
	/**
	 * Sets the RequestType field
	 * @param r - the new value.
	 */
	public void setRequestType(RequestType r) {
		// save it as a string - its persistence value.
		if (r != null) {
			requestType = r.toString();
		} else {
			requestType = null;
		}
	}

	/**
	 * Sets the RequestType field (via string)
	 * @param r = the new value.
	 * If r is invalid, an IllegalArgument exception is thrown
	 */
	public void setRequestType(String status) throws IllegalArgumentException {
		if (status != null) {
			RequestType rs = (RequestType)RequestType.toEnum(status);
			if (rs==null) {
				throw new IllegalArgumentException(status + " is not a valid RequestType");
			}
		}
		requestType = status;
	}

	/**
	 * Gets the RequestType field.
	 * @return - the request type.
	 */
	public RequestType getRequestType() {
		return ( (requestType==null) ? null : (RequestType) RequestType.toEnum(requestType) );
	}


	/**
	 * Gets the error text
	 * @return - string, containing the error text.
	 */
	public String getErrorText() {
		return errorText;
	}

	/**
	 * Sets the error text
	 * @param string - the new error text.
	 */
	public void setErrorText(String string) {
		errorText = string;
	}

	/**
	 * @return
	 */
	public String getRrAbbr() {
		return rrAbbr;
	}

	/**
	 * @param string
	 */
	public void setRrAbbr(String string) {
		rrAbbr = string;
	}

	/**
	 * @return
	 */
	public String getSessionId() {
		return sessionId;
	}

	/**
	 * @param string
	 */
	public void setSessionId(String string) {
		sessionId = string;
	}

	/**
	 * @return
	 */
	public java.sql.Timestamp getTimeAdded() {
		return timeAdded;
	}

	/**
	 * @param timestamp
	 */
	public void setTimeAdded(java.sql.Timestamp timestamp) {
		timeAdded = timestamp;
	}

	/**
	 * @return
	 */
	public String getRequestStatus() {
		return requestStatus;
	}

	/**
	 * @param string
	 */
	public void setRequestStatus(String string) {
		requestStatus = string;
	}

}
