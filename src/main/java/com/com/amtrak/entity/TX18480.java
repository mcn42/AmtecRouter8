/**
 *
 *  04/24/2017 BB  SPR-U565 Minor changes for Java 1.8
 *  01/11/2022 BB  UN-2495 update to log4j2
 */
package com.amtrak.entity;

import com.amtrak.messages.*;
import java.util.List;
import java.io.*;
import org.apache.logging.log4j.*;
import com.amtrak.util.*;
import com.amtrak.messages.ATSConsistResponse;
/**
 * This object represents transaction 18480 sent to Tandem to transfer train consist 
 * information from SREC to SCTL.
 * Creation date: (9/19/2002 10:36:47 AM)
 * @author: 
 */
public class TX18480 extends com.amtrak.business.BusinessObject {
	// constants
	public static final boolean REVERSE_BYTES = true;
	public static final int MAX_ENGINES = 3;
	public static final int MAX_CARS = 22;
	public static final short TX_CODE_18480 = 18480;
	public static final String PASSENGER_TRAIN = " P";
	public static final String UNKNOWN = "";
	// field lengths
	public static final int TX_CODE_LEN = 2;
	public static final int TRAIN_TYP_LEN = 2;
	public static final int TID_LEN = 6;
	public static final int DIRECTION_LEN = 6;
	public static final int TRN_DESC_LEN = 12;
	public static final int TRN_NME_LEN = 16;
	public static final int ENG_LEN = 14;
	public static final int LAST_OS_LEN = 24;
	public static final int NO_PASS_CARS_LEN = 2;
	public static final int CAR_LEN = 10;
	public static final int CONDUCTOR_LEN = 14;
	public static final int CONDUCTOR_ON_DUTY_LEN = 12;
	public static final int ENGINEER_LEN = 14;
	public static final int ENGINEER_ON_DUTY_LEN = 12;
	public static final int MAX_SPEED_LEN = 4;
	public static final int SPEC_NOTICE_LEN = 26;
	public static final int TRANS_NOTICE_LEN = 26;
	public static final int HANDICAPPED_LEN = 14;
	public static final int ENTRY_PT_LEN = 8;
	public static final int ETA_LEN = 6;
	public static final int ENTRY_TRK_LEN = 2;
	public static final int EXIT_PT_LEN = 8;

	public static final int TX18480_LEN =  TX_CODE_LEN
							       + TRAIN_TYP_LEN
								   + TID_LEN
								   + DIRECTION_LEN 
								   + TRN_DESC_LEN
								   + TRN_NME_LEN
								   + LAST_OS_LEN
								   + NO_PASS_CARS_LEN
								   + CONDUCTOR_LEN
								   + CONDUCTOR_ON_DUTY_LEN
								   + ENGINEER_LEN
								   + ENGINEER_ON_DUTY_LEN
								   + MAX_SPEED_LEN
								   + SPEC_NOTICE_LEN
								   + TRANS_NOTICE_LEN
								   + HANDICAPPED_LEN
								   + ENTRY_PT_LEN
								   + ETA_LEN
								   + ENTRY_TRK_LEN
								   + EXIT_PT_LEN
								   + 22 * CAR_LEN
								   + 3 * ENG_LEN;


	// record position pointer
	public static final int TX_CODE_PTR = 0;
	public static final int TRAIN_TYP_PTR = TX_CODE_PTR + TX_CODE_LEN;
	public static final int TID_PTR = TRAIN_TYP_PTR + TRAIN_TYP_LEN;
	public static final int DIRECTION_PTR = TID_PTR + TID_LEN;
	public static final int TRN_DESC_PTR = DIRECTION_PTR + DIRECTION_LEN;
	public static final int TRN_NME_PTR = TRN_DESC_PTR + TRN_DESC_LEN;
	public static final int ENG0_PTR = TRN_NME_PTR + TRN_NME_LEN;
	public static final int LAST_OS_PTR = ENG0_PTR + ENG_LEN;
	public static final int ENG1_PTR = LAST_OS_PTR + LAST_OS_LEN;
	public static final int ENG2_PTR = ENG1_PTR + ENG_LEN;
	public static final int NO_PASS_CARS_PTR = ENG2_PTR + ENG_LEN;
	public static final int CAR0_PTR = NO_PASS_CARS_PTR + NO_PASS_CARS_LEN;
	public static final int CAR1_PTR = CAR0_PTR + CAR_LEN;
	public static final int CONDUCTOR_PTR = CAR1_PTR + CAR_LEN;
	public static final int CONDUCTOR_ON_DUTY_PTR = CONDUCTOR_PTR + CONDUCTOR_LEN;
	public static final int CAR2_PTR = CONDUCTOR_ON_DUTY_PTR + CONDUCTOR_ON_DUTY_LEN;
	public static final int CAR3_PTR = CAR2_PTR + CAR_LEN;
	public static final int CAR4_PTR = CAR3_PTR + CAR_LEN;
	public static final int CAR5_PTR = CAR4_PTR + CAR_LEN;
	public static final int ENGINEER_PTR = CAR5_PTR + CAR_LEN;
	public static final int ENGINEER_ON_DUTY_PTR = ENGINEER_PTR + ENGINEER_LEN;
	public static final int CAR6_PTR = ENGINEER_ON_DUTY_PTR + ENGINEER_ON_DUTY_LEN;
	public static final int CAR7_PTR = CAR6_PTR + CAR_LEN;
	public static final int CAR8_PTR = CAR7_PTR + CAR_LEN;
	public static final int CAR9_PTR = CAR8_PTR + CAR_LEN;
	public static final int CAR10_PTR = CAR9_PTR + CAR_LEN;
	public static final int CAR11_PTR = CAR10_PTR + CAR_LEN;
	public static final int CAR12_PTR = CAR11_PTR + CAR_LEN;
	public static final int CAR13_PTR = CAR12_PTR + CAR_LEN;
	public static final int CAR14_PTR = CAR13_PTR + CAR_LEN;
	public static final int CAR15_PTR = CAR14_PTR + CAR_LEN;
	public static final int CAR16_PTR = CAR15_PTR + CAR_LEN;
	public static final int CAR17_PTR = CAR16_PTR + CAR_LEN;
	public static final int CAR18_PTR = CAR17_PTR + CAR_LEN;
	public static final int CAR19_PTR = CAR18_PTR + CAR_LEN;
	public static final int CAR20_PTR = CAR19_PTR + CAR_LEN;
	public static final int CAR21_PTR = CAR20_PTR + CAR_LEN;
	public static final int MAX_SPEED_PTR = CAR21_PTR + CAR_LEN;
	public static final int SPEC_NOTICE_PTR = MAX_SPEED_PTR + MAX_SPEED_LEN;
	public static final int TRANS_NOTICE_PTR = SPEC_NOTICE_PTR + SPEC_NOTICE_LEN;
	public static final int HANDICAPPED_PTR = TRANS_NOTICE_PTR + TRANS_NOTICE_LEN;
	public static final int ENTRY_PT_PTR = HANDICAPPED_PTR + HANDICAPPED_LEN;
	public static final int ETA_PTR = ENTRY_PT_PTR + ENTRY_PT_LEN;
	public static final int ENTRY_TRK_PTR = ETA_PTR + ETA_LEN;
	public static final int EXIT_PT_PTR = ENTRY_TRK_PTR + ENTRY_TRK_LEN;

	// data fields
	private short txCode = TX_CODE_18480;
	private String trainTyp = PASSENGER_TRAIN;
	private String tid;
	private String direction;
	private String trnDesc;
	private String trnNme;
	private String eng0;
	private String lastOS;
	private String eng1;
	private String eng2;
	private String noPassCars;
	private String car0;
	private String car1;
	private String conductor;
	private String conductorOnDuty;
	private String car2;
	private String car3;
	private String car4;
	private String car5;
	private String engineer;
	private String engineerOnDuty;
	private String car6;
	private String car7;
	private String car8;
	private String car9;
	private String car10;
	private String car11;
	private String car12;
	private String car13;
	private String car14;
	private String car15;
	private String car16;
	private String car17;
	private String car18;
	private String car19;
	private String car20;
	private String car21;
	private String maxSpeed;
	private String specNotice;
	private String transNotice;
	private String handicapped;
	private String entryPt;
	private String eta;
	private String entryTrk;
	private String exitPt;
/**
 * TX18480 constructor comment.
 */
public TX18480() {
	super();
}
/**
 * TX18480 constructor comment.
 */
public TX18480(byte[] bytes) throws IllegalArgumentException {
	super();
	fromBytes(bytes);
}
/**
 * TX18480 constructor comment.
 */
public TX18480(ATSConsistResponse response) throws IllegalArgumentException {
	super();
	convertFromATSConsistResponse(response);
}
/**
 * Insert the method's description here.
 * Creation date: (9/20/2002 3:19:58 PM)
 * @param engine java.lang.String
 * @param count int
 */
private void addCar(String car, int count) throws IllegalArgumentException {
	switch (count) {
		case 0:
			setCar0(car);
			break;
		case 1:
			setCar1(car);
			break;
		case 2:
			setCar2(car);
			break;
		case 3:
			setCar3(car);
			break;
		case 4:
			setCar4(car);
			break;
		case 5:
			setCar5(car);
			break;
		case 6:
			setCar6(car);
			break;
		case 7:
			setCar7(car);
			break;
		case 8:
			setCar8(car);
			break;
		case 9:
			setCar9(car);
			break;
		case 10:
			setCar10(car);
			break;
		case 11:
			setCar11(car);
			break;
		case 12:
			setCar12(car);
			break;
		case 13:
			setCar13(car);
			break;
		case 14:
			setCar14(car);
			break;
		case 15:
			setCar15(car);
			break;
		case 16:
			setCar16(car);
			break;
		case 17:
			setCar17(car);
			break;
		case 18:
			setCar18(car);
			break;
		case 19:
			setCar19(car);
			break;
		case 20:
			setCar20(car);
			break;
		case 21:
			setCar21(car);
			break;
	}
}
/**
 * Insert the method's description here.
 * Creation date: (9/20/2002 3:19:58 PM)
 * @param engine java.lang.String
 * @param count int
 */
private void addEngine(String engine, int count) throws IllegalArgumentException {
	switch (count) {
		case 0:
			setEng0(engine);
			break;
		case 1:
			setEng1(engine);
			break;
		case 2:
			setEng2(engine);
			break;
	}
}
/**
 * Insert the method's description here.
 * Creation date: (9/20/2002 2:29:11 PM)
 * @param r com.amtrak.messages.ATSConsistResponse
 */
private void convertFromATSConsistResponse(ATSConsistResponse r) throws IllegalArgumentException {
	int engineCount = 0;
	int carCount = 0;
	Direction dir;
	setTid(r.getTrainId()); 
	dir = r.getDirection();
	setDirection(dir.value());

	// engines
	List list = r.getEngine();
	for (int i=0; i<Math.min(list.size(), MAX_ENGINES) && engineCount < MAX_ENGINES; i++) {
		String engine = (String) list.get(i);
		addEngine(engine, engineCount);
		engineCount++;
	}

	// cars
	list = r.getCar();
	for (int i=0; i<Math.min(list.size(), MAX_CARS) && carCount < MAX_CARS; i++) {
		// we have room for 22 cars
		String car = (String) list.get(i);
		addCar(car, carCount);
		carCount++;
	}

	// cab cars are both engines and cars
	list = r.getCabCar();
	for (int i=0; i<list.size(); i++) {
		String cabCar = (String) list.get(i);
		if (engineCount < MAX_ENGINES) {
			addEngine(cabCar, engineCount);
			engineCount++;
		}
		if (carCount < MAX_CARS) {
			addCar(cabCar, carCount);
			carCount++;
		}
	}

	// engineer
	Engineer engineer = r.getEngineer();
	if (engineer != null) {
		Crew crew = engineer.getCrew();
		FullName name = crew.getFullName();
		StringBuffer sb = new StringBuffer (name.getLastName().trim());
		if (name.getFirstName().trim().length() > 0) {
			sb.append(", " + name.getFirstName().trim());
		}
		if (name.getMI().trim().length() > 0) {
			sb.append(" " + name.getMI().trim());
		}
		setEngineer(sb.toString());
	}
	else {
		setEngineer(UNKNOWN);
	}

	// conductor 
	Conductor conductor = r.getConductor();
	if (conductor != null) {
		Crew crew = conductor.getCrew();
		FullName name = crew.getFullName();
		StringBuffer sb = new StringBuffer (name.getLastName().trim());
		if (name.getFirstName().trim().length() > 0) {
			sb.append(", " + name.getFirstName().trim());
		}
		if (name.getMI().trim().length() > 0) {
			sb.append(" " + name.getMI().trim());
		}
		setConductor(sb.toString());
	}
	else {
		setConductor(UNKNOWN);
	}
	// engineer on duty
	setEngineerOnDuty(getEngineer());  // is this okay?

	// conductor on duty
	setConductorOnDuty(getConductor());  // is this okay?

	// other fields
	setEntryPt(UNKNOWN);
	setEntryTrk(UNKNOWN);
	setEta(UNKNOWN);
	setExitPt(UNKNOWN);
	setHandicapped(UNKNOWN);
	setLastOS(UNKNOWN);
	setMaxSpeed(UNKNOWN);
	setNoPassCars(UNKNOWN);
	setSpecNotice(UNKNOWN);
	setTransNotice(UNKNOWN);
	setTrnDesc(UNKNOWN);
	setTrnNme(UNKNOWN);
	
}
/**
 * Insert the method's description here.
 * Creation date: (4/1/2003 11:14:18 AM)
 * @return boolean
 * @param o java.lang.Object
 */
public boolean equals(Object o) {
	if (o instanceof TX18480) {
		TX18480 tx = (TX18480) o;
		try {
			if (!tx.toBytes().equals(toBytes())) {
				return false;
			}
		}
		catch (IOException e) {
			return false;
		}
	}
	else {
		return false;
	}
	return true;
}
/**
 * Insert the method's description here.
 * Creation date: (10/3/2002 2:10:11 PM)
 * @param bytes byte[]
 */
public void fromBytes(byte[] bytes) {
	StringBuffer sb = new StringBuffer(TX18480_LEN);
	ByteArrayInputStream in = new ByteArrayInputStream(bytes);
	int totalBytes = in.available();
	int txCd0 = 0;
	int txCd1 = 0;
	for (int i=0; i<totalBytes; i++) {
		int x = in.read();
		if (i == 0) txCd0 = x;
		if (i == 1) txCd1 = x;
		sb.append((char)x);
	}
	setTxCode(makeTxCode(txCd0, txCd1, REVERSE_BYTES));
	setTrainTyp(sb.substring(TRAIN_TYP_PTR, TID_PTR));
	setTid(sb.substring(TID_PTR, DIRECTION_PTR));
	setDirection(sb.substring(DIRECTION_PTR, TRN_DESC_PTR));
	setTrnDesc(sb.substring(TRN_DESC_PTR, TRN_NME_PTR));
	setTrnNme(sb.substring(TRN_NME_PTR, ENG0_PTR));
	setEng0(sb.substring(ENG0_PTR, LAST_OS_PTR));
	setLastOS(sb.substring(LAST_OS_PTR, ENG1_PTR));
	setEng1(sb.substring(ENG1_PTR, ENG2_PTR));
	setEng2(sb.substring(ENG2_PTR, NO_PASS_CARS_PTR));
	setNoPassCars(sb.substring(NO_PASS_CARS_PTR, CAR0_PTR));
	setCar0(sb.substring(CAR0_PTR, CAR1_PTR));
	setCar1(sb.substring(CAR1_PTR, CONDUCTOR_PTR));
	setConductor(sb.substring(CONDUCTOR_PTR, CONDUCTOR_ON_DUTY_PTR));
	setConductorOnDuty(sb.substring(CONDUCTOR_ON_DUTY_PTR, CAR2_PTR));
	setCar2(sb.substring(CAR2_PTR, CAR3_PTR));
	setCar3(sb.substring(CAR3_PTR, CAR4_PTR));
	setCar4(sb.substring(CAR4_PTR, CAR5_PTR));
	setCar5(sb.substring(CAR5_PTR, ENGINEER_PTR));
	setEngineer(sb.substring(ENGINEER_PTR, ENGINEER_ON_DUTY_PTR));
	setEngineerOnDuty(sb.substring(ENGINEER_ON_DUTY_PTR, CAR6_PTR));
	setCar6(sb.substring(CAR6_PTR, CAR7_PTR));
	setCar7(sb.substring(CAR7_PTR, CAR8_PTR));
	setCar8(sb.substring(CAR8_PTR, CAR9_PTR));
	setCar9(sb.substring(CAR9_PTR, CAR10_PTR));
	setCar10(sb.substring(CAR10_PTR, CAR11_PTR));
	setCar11(sb.substring(CAR11_PTR, CAR12_PTR));
	setCar12(sb.substring(CAR12_PTR, CAR13_PTR));
	setCar13(sb.substring(CAR13_PTR, CAR14_PTR));
	setCar14(sb.substring(CAR14_PTR, CAR15_PTR));
	setCar15(sb.substring(CAR15_PTR, CAR16_PTR));
	setCar16(sb.substring(CAR16_PTR, CAR17_PTR));
	setCar17(sb.substring(CAR17_PTR, CAR18_PTR));
	setCar18(sb.substring(CAR18_PTR, CAR19_PTR));
	setCar19(sb.substring(CAR19_PTR, CAR20_PTR));
	setCar20(sb.substring(CAR20_PTR, CAR21_PTR));
	setCar21(sb.substring(CAR21_PTR, MAX_SPEED_PTR));
	setMaxSpeed(sb.substring(MAX_SPEED_PTR, SPEC_NOTICE_PTR));
	setSpecNotice(sb.substring(SPEC_NOTICE_PTR, TRANS_NOTICE_PTR));
	setTransNotice(sb.substring(TRANS_NOTICE_PTR, HANDICAPPED_PTR));
	setHandicapped(sb.substring(HANDICAPPED_PTR, ENTRY_PT_PTR));
	setEntryPt(sb.substring(ENTRY_PT_PTR, ETA_PTR));
	setEta(sb.substring(ETA_PTR, ENTRY_TRK_PTR));
	setEntryTrk(sb.substring(ENTRY_TRK_PTR, EXIT_PT_PTR));
	setExitPt(sb.substring(EXIT_PT_PTR, EXIT_PT_PTR + EXIT_PT_LEN));

	getLogger().debug("TX Cd = " + getTxCode() + ", type = " + getTrainTyp() + ", TID = " + getTid() + ", Direction = " + getDirection() + ", Engine0 = " + getEng0() + ", Conductor = " + getConductor() + ", ");
	getLogger().debug(sb.toString());
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 1:47:47 PM)
 * @return String
 */
public String getCar0() {
	return car0;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 1:48:02 PM)
 * @return String
 */
public String getCar1() {
	return car1;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 2:45:18 PM)
 * @return byte[]
 */
public String getCar10() {
	return car10;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 1:51:05 PM)
 * @return String
 */
public String getCar11() {
	return car11;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 1:51:16 PM)
 * @return String
 */
public String getCar12() {
	return car12;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 2:45:58 PM)
 * @return String
 */
public String getCar13() {
	return car13;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 2:46:09 PM)
 * @return String 
 */
public String getCar14() {
	return car14;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 2:46:21 PM)
 * @return String
 */
public String getCar15() {
	return car15;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 2:46:32 PM)
 * @return String
 */
public String getCar16() {
	return car16;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 2:46:56 PM)
 * @return String
 */
public String getCar17() {
	return car17;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 2:47:07 PM)
 * @return String
 */
public String getCar18() {
	return car18;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 2:47:19 PM)
 * @return String
 */
public String getCar19() {
	return car19;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 1:48:53 PM)
 * @return String
 */
public String getCar2() {
	return car2;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 2:47:30 PM)
 * @return String
 */
public String getCar20() {
	return car20;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 2:47:40 PM)
 * @return String
 */
public String getCar21() {
	return car21;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 1:49:04 PM)
 * @return String
 */
public String getCar3() {
	return car3;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 1:49:15 PM)
 * @return String
 */
public String getCar4() {
	return car4;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 1:49:25 PM)
 * @return String
 */
public String getCar5() {
	return car5;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 1:50:11 PM)
 * @return String
 */
public String getCar6() {
	return car6;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 1:50:23 PM)
 * @return String
 */
public String getCar7() {
	return car7;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 1:50:35 PM)
 * @return String
 */
public String getCar8() {
	return car8;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 1:50:48 PM)
 * @return String
 */
public String getCar9() {
	return car9;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 1:48:20 PM)
 * @return String
 */
public String getConductor() {
	return conductor;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 1:48:37 PM)
 * @return String
 */
public String getConductorOnDuty() {
	return conductorOnDuty;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 1:45:34 PM)
 * @return String
 */
public String getDirection() {
	return direction;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 1:46:27 PM)
 * @return String
 */
public String getEng0() {
	return eng0;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 1:46:56 PM)
 * @return String
 */
public String getEng1() {
	return eng1;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 1:47:08 PM)
 * @return String
 */
public String getEng2() {
	return eng2;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 1:49:39 PM)
 * @return String
 */
public String getEngineer() {
	return engineer;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 1:49:57 PM)
 * @return String
 */
public String getEngineerOnDuty() {
	return engineerOnDuty;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 2:48:52 PM)
 * @return String
 */
public String getEntryPt() {
	return entryPt;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 2:49:17 PM)
 * @return String
 */
public String getEntryTrk() {
	return entryTrk;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 2:49:04 PM)
 * @return String
 */
public String getEta() {
	return eta;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 2:49:29 PM)
 * @return String
 */
public String getExitPt() {
	return exitPt;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 2:48:38 PM)
 * @return String
 */
public String getHandicapped() {
	return handicapped;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 1:46:43 PM)
 * @return String
 */
public String getLastOS() {
	return lastOS;
}
/**
 * Insert the method's description here.
 * Creation date: (1/14/2003 1:06:10 PM)
 * @return org.apache.log4j.Logger
 */
protected Logger getLogger() {
	return LogManager.getLogger(this.getClass().getName());
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 2:47:56 PM)
 * @return String
 */
public String getMaxSpeed() {
	return maxSpeed;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 1:47:31 PM)
 * @return String
 */
public String getNoPassCars() {
	return noPassCars;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 2:48:10 PM)
 * @return String
 */
public String getSpecNotice() {
	return specNotice;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 1:45:10 PM)
 * @return String
 */
public String getTid() {
	return tid;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 4:01:29 PM)
 * @return String
 */
public String getTrainTyp() {
	return trainTyp;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 2:48:24 PM)
 * @return String
 */
public String getTransNotice() {
	return transNotice;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 1:45:57 PM)
 * @return String
 */
public String getTrnDesc() {
	return trnDesc;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 1:46:13 PM)
 * @return String
 */
public String getTrnNme() {
	return trnNme;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 11:12:04 AM)
 * @return short
 */
public short getTxCode() {
	return txCode;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 11:12:04 AM)
 * @return int
 */
public byte[] getTxCodeBytes(boolean reverseBytes) {
	int temp = getTxCode();
	byte[] bytes = new byte[2];
	if (reverseBytes) {
		bytes[0] = (byte) temp;
		bytes[1] = (byte) (temp >>> 8);
	}
	else {
		bytes[1] = (byte) temp;
		bytes[0] = (byte) (temp >>> 8);
	}
	return bytes;
}
/**
 * Insert the method's description here.
 * Creation date: (10/9/2002 3:22:06 PM)
 * @return short
 * @param bytes byte[]
 */
public short makeTxCode(int i0, int i1, boolean reverseBytes) {
	if (reverseBytes) {
		i1 = i1 << 8;
	}
	else {
		i0 = i0 << 8;
	}
	int temp = i0 | i1;
	return (short) temp;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 1:47:47 PM)
 * @param newCar0 String
 */
public void setCar0(String newCar0) {
	car0 = newCar0;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 1:48:02 PM)
 * @param newCar1 String
 */
public void setCar1(String newCar1) {
	car1 = newCar1;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 2:45:18 PM)
 * @param newCar10 String
 */
public void setCar10(String newCar10) {
	car10 = newCar10;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 1:51:05 PM)
 * @param newCar11 String
 */
public void setCar11(String newCar11) {
	car11 = newCar11;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 1:51:16 PM)
 * @param newCar12 String
 */
public void setCar12(String newCar12) {
	car12 = newCar12;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 2:45:58 PM)
 * @param newCar13 String
 */
public void setCar13(String newCar13) {
	car13 = newCar13;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 2:46:09 PM)
 * @param newCar14 String
 */
public void setCar14(String newCar14) {
	car14 = newCar14;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 2:46:21 PM)
 * @param newCar15 String
 */
public void setCar15(String newCar15) {
	car15 = newCar15;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 2:46:32 PM)
 * @param newCar16 String
 */
public void setCar16(String newCar16) {
	car16 = newCar16;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 2:46:56 PM)
 * @param newCar17 String
 */
public void setCar17(String newCar17) {
	car17 = newCar17;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 2:47:07 PM)
 * @param newCar18 String
 */
public void setCar18(String newCar18) {
	car18 = newCar18;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 2:47:19 PM)
 * @param newCar19 String
 */
public void setCar19(String newCar19) {
	car19 = newCar19;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 1:48:53 PM)
 * @param newCar2 String
 */
public void setCar2(String newCar2) {
	car2 = newCar2;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 2:47:30 PM)
 * @param newCar20 String
 */
public void setCar20(String newCar20) {
	car20 = newCar20;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 2:47:40 PM)
 * @param newCar21 String
 */
public void setCar21(String newCar21) {
	car21 = newCar21;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 1:49:04 PM)
 * @param newCar3 String
 */
public void setCar3(String newCar3) {
	car3 = newCar3;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 1:49:15 PM)
 * @param newCar4 String
 */
public void setCar4(String newCar4) {
	car4 = newCar4;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 1:49:25 PM)
 * @param newCar5 String
 */
public void setCar5(String newCar5) {
	car5 = newCar5;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 1:50:11 PM)
 * @param newCar6 String
 */
public void setCar6(String newCar6) {
	car6 = newCar6;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 1:50:23 PM)
 * @param newCar7 String
 */
public void setCar7(String newCar7) {
	car7 = newCar7;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 1:50:35 PM)
 * @param newCar8 String
 */
public void setCar8(String newCar8) {
	car8 = newCar8;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 1:50:48 PM)
 * @param newCar9 String
 */
public void setCar9(String newCar9) {
	car9 = newCar9;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 1:48:20 PM)
 * @param newConductor String
 */
public void setConductor(String newConductor) {
	conductor = newConductor;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 1:48:37 PM)
 * @param newConductorOnDuty String
 */
public void setConductorOnDuty(String newConductorOnDuty) {
	conductorOnDuty = newConductorOnDuty;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 1:45:34 PM)
 * @param newDirection String
 */
public void setDirection(String newDirection) {
	direction = newDirection;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 1:46:27 PM)
 * @param newEng0 String
 */
public void setEng0(String newEng0) {
	eng0 = newEng0;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 1:46:56 PM)
 * @param newEng1 String
 */
public void setEng1(String newEng1) {
	eng1 = newEng1;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 1:47:08 PM)
 * @param newEng2 String
 */
public void setEng2(String newEng2) {
	eng2 = newEng2;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 1:49:39 PM)
 * @param newEngineer String
 */
public void setEngineer(String newEngineer) {
	engineer = newEngineer;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 1:49:57 PM)
 * @param newEngineerOnDuty String
 */
public void setEngineerOnDuty(String newEngineerOnDuty) {
	engineerOnDuty = newEngineerOnDuty;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 2:48:52 PM)
 * @param newEntryPt String
 */
public void setEntryPt(String newEntryPt) {
	entryPt = newEntryPt;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 2:49:17 PM)
 * @param newEntryTrk String
 */
public void setEntryTrk(String newEntryTrk) {
	entryTrk = newEntryTrk;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 2:49:04 PM)
 * @param newEta String
 */
public void setEta(String newEta) {
	eta = newEta;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 2:49:29 PM)
 * @param newExitPt String
 */
public void setExitPt(String newExitPt) {
	exitPt = newExitPt;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 2:48:38 PM)
 * @param newHandicapped String
 */
public void setHandicapped(String newHandicapped) {
	handicapped = newHandicapped;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 1:46:43 PM)
 * @param newLastOS String
 */
public void setLastOS(String newLastOS) {
	lastOS = newLastOS;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 2:47:56 PM)
 * @param newMaxSpeed String
 */
public void setMaxSpeed(String newMaxSpeed) {
	maxSpeed = newMaxSpeed;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 1:47:31 PM)
 * @param newNoPassCars String
 */
public void setNoPassCars(String newNoPassCars) {
	noPassCars = newNoPassCars;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 2:48:10 PM)
 * @param newSpecNotice String
 */
public void setSpecNotice(String newSpecNotice) {
	specNotice = newSpecNotice;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 1:45:10 PM)
 * @param newTid String
 */
public void setTid(String newTid) {
	tid = newTid;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 4:01:29 PM)
 * @param newTrainTyp String
 */
public void setTrainTyp(String newTrainTyp) {
	trainTyp = newTrainTyp;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 2:48:24 PM)
 * @param newTransNotice String
 */
public void setTransNotice(String newTransNotice) {
	transNotice = newTransNotice;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 1:45:57 PM)
 * @param newTrnDesc String
 */
public void setTrnDesc(String newTrnDesc) {
	trnDesc = newTrnDesc;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 1:46:13 PM)
 * @param newTrnNme String
 */
public void setTrnNme(String newTrnNme) {
	trnNme = newTrnNme;
}
/**
 * Insert the method's description here.
 * Creation date: (9/19/2002 11:12:04 AM)
 * @param newTxCode short
 */
public void setTxCode(short newTxCode) {
	txCode = newTxCode;
}
/**
 * Combines all the data fields into one byte array to send to the host.
 * Creation date: (9/19/2002 11:33:38 AM)
 * @return byte[]
 */
public byte[] toBytes() throws IOException {
	ByteArrayOutputStream o = new ByteArrayOutputStream(TX18480_LEN);
	o.write(Converter.intTo2Bytes(getTxCode(), REVERSE_BYTES));
	o.write(StringUtil.stringToBytesPadded(getTrainTyp(), TRAIN_TYP_LEN));
	o.write(StringUtil.stringToBytesPadded(getTid(), TID_LEN));
	o.write(StringUtil.stringToBytesPadded(getDirection(), DIRECTION_LEN));
	o.write(StringUtil.stringToBytesPadded(getTrnDesc(), TRN_DESC_LEN));
	o.write(StringUtil.stringToBytesPadded(getTrnNme(), TRN_NME_LEN));
	o.write(StringUtil.stringToBytesPadded(getEng0(), ENG_LEN));
	o.write(StringUtil.stringToBytesPadded(getLastOS(), LAST_OS_LEN));
	o.write(StringUtil.stringToBytesPadded(getEng1(), ENG_LEN));
	o.write(StringUtil.stringToBytesPadded(getEng2(), ENG_LEN));
	o.write(StringUtil.stringToBytesPadded(getNoPassCars(), NO_PASS_CARS_LEN, '0', true));
	o.write(StringUtil.stringToBytesPadded(getCar0(), CAR_LEN));
	o.write(StringUtil.stringToBytesPadded(getCar1(), CAR_LEN));
	o.write(StringUtil.stringToBytesPadded(getConductor(), CONDUCTOR_LEN));
	o.write(StringUtil.stringToBytesPadded(getConductorOnDuty(), CONDUCTOR_ON_DUTY_LEN));
	o.write(StringUtil.stringToBytesPadded(getCar2(), CAR_LEN));
	o.write(StringUtil.stringToBytesPadded(getCar3(), CAR_LEN));
	o.write(StringUtil.stringToBytesPadded(getCar4(), CAR_LEN));
	o.write(StringUtil.stringToBytesPadded(getCar5(), CAR_LEN));
	o.write(StringUtil.stringToBytesPadded(getEngineer(), ENGINEER_LEN));
	o.write(StringUtil.stringToBytesPadded(getEngineerOnDuty(), ENGINEER_ON_DUTY_LEN));
	o.write(StringUtil.stringToBytesPadded(getCar6(), CAR_LEN));
	o.write(StringUtil.stringToBytesPadded(getCar7(), CAR_LEN));
	o.write(StringUtil.stringToBytesPadded(getCar8(), CAR_LEN));
	o.write(StringUtil.stringToBytesPadded(getCar9(), CAR_LEN));
	o.write(StringUtil.stringToBytesPadded(getCar10(), CAR_LEN));
	o.write(StringUtil.stringToBytesPadded(getCar11(), CAR_LEN));
	o.write(StringUtil.stringToBytesPadded(getCar12(), CAR_LEN));
	o.write(StringUtil.stringToBytesPadded(getCar13(), CAR_LEN));
	o.write(StringUtil.stringToBytesPadded(getCar14(), CAR_LEN));
	o.write(StringUtil.stringToBytesPadded(getCar15(), CAR_LEN));
	o.write(StringUtil.stringToBytesPadded(getCar16(), CAR_LEN));
	o.write(StringUtil.stringToBytesPadded(getCar17(), CAR_LEN));
	o.write(StringUtil.stringToBytesPadded(getCar18(), CAR_LEN));
	o.write(StringUtil.stringToBytesPadded(getCar19(), CAR_LEN));
	o.write(StringUtil.stringToBytesPadded(getCar20(), CAR_LEN));
	o.write(StringUtil.stringToBytesPadded(getCar21(), CAR_LEN));
	o.write(StringUtil.stringToBytesPadded(getMaxSpeed(), MAX_SPEED_LEN, '0', true));
	o.write(StringUtil.stringToBytesPadded(getSpecNotice(), SPEC_NOTICE_LEN));
	o.write(StringUtil.stringToBytesPadded(getTransNotice(), TRANS_NOTICE_LEN));
	o.write(StringUtil.stringToBytesPadded(getHandicapped(), HANDICAPPED_LEN));
	o.write(StringUtil.stringToBytesPadded(getEntryPt(), ENTRY_PT_LEN));
	o.write(StringUtil.stringToBytesPadded(getEta(), ETA_LEN));
	o.write(StringUtil.stringToBytesPadded(getEntryTrk(), ENTRY_TRK_LEN));
	o.write(StringUtil.stringToBytesPadded(getExitPt(), EXIT_PT_LEN));
	return o.toByteArray();
}
/**
 * Insert the method's description here.
 * Creation date: (4/1/2003 11:10:17 AM)
 * @return java.lang.String
 */
public String toString() {
	try {
		return new String(toBytes());
	}
	catch (IOException e) {
		getLogger().error("Unable to convert toString()");
		return null;
	}
}
}
