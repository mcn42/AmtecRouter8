package com.amtrak.interfaces;

import com.amtrak.accessmodel.*;
import com.amtrak.entity.TrainData;
import java.sql.*;
import com.amtrak.database.*;
/**
 * Insert the type's description here.
 * Creation date: (12/5/2001 11:37:29 AM)
 * @author: 
 */
public class LMSInterface {
	private final static transient String LOGICAL_EXTERNAL_NAME = "LMS";
	private static transient CallableStatement cs = null;
	private static transient DBManager dbManager = null;
	private static transient Connection con = null;
/**
 * LMSInterface constructor comment.
 */
public LMSInterface() {
	super();
}
/**
 * Insert the method's description here.
 * Creation date: (12/6/2001 10:53:09 AM)
 * @return java.sql.CallableStatement
 */
private static CallableStatement getPreparedStatement() throws Exception {
	if (cs==null) {
		DBManager dbManager = DBManager.getInstance();
		Connection con = dbManager.getConnection(LOGICAL_EXTERNAL_NAME);
		cs = con.prepareCall("{ call ADMINISTRATOR.TLS01P01(?, ?, ?, ?, ?, ? , ?) }");
		cs.registerOutParameter(3, Types.INTEGER);
		cs.registerOutParameter(4, Types.VARCHAR);
		cs.registerOutParameter(5, Types.INTEGER);
		cs.registerOutParameter(6, Types.INTEGER);
		cs.registerOutParameter(7, Types.CHAR);
	}
	return cs;
}
/**
 * Insert the method's description here.
 * Creation date: (12/5/2001 11:39:36 AM)
 * @return com.amtrak.entity.TrainData
 * @param trainNum java.lang.String
 * @param trainDate java.lang.String
 */
public static TrainData getTrainData (String trainNum, String trainDate) throws DataAccessException {
	TrainData trainData = null;
	try {
		getPreparedStatement().setObject(1, trainNum);
		getPreparedStatement().setObject(2, trainDate);
		getPreparedStatement().execute();
		int tableDepth = getPreparedStatement().getInt(3);
		String trainDetailData = getPreparedStatement().getString(4);
		int sqlCode = getPreparedStatement().getInt(5);
		int errorCode = getPreparedStatement().getInt(6);
		String errorMsg = getPreparedStatement().getString(7);
		trainData = new TrainData();
		trainData.setTrainNumber(trainNum);
		trainData.setTrainDate(trainDate);
		trainData.setTrainEmplData(trainDetailData, tableDepth);
		trainData.setSqlCode(sqlCode);
		trainData.setEditErrorCode(errorCode);
		trainData.setEditErrorMsg(errorMsg);
	}
	catch (Exception e) {
		System.out.println("SQL error: " + e.getMessage());
		throw new DataAccessException ("Error executing stored procedure: " + e.getMessage());
	}
	return trainData;
}
}
