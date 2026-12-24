package com.amtrak.timetable;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.*;
import java.io.*;
/**
 * Class to translate the data in the schedule file sent from the "3rd floor" into a PIF file format usable 
 * by RSE to load scheduled trains.
 * 
 * @author: John Hoffmann. 
 */
public class FileTranslater {
    public static final transient java.text.DateFormat TIME_FORMAT =
        new SimpleDateFormat("HH:mm:ss");

	public final TimeTable timeTable = new TimeTable();
	private RawTimeTable rawTimeTable = null;
	public final static String INTERLOCKING_XREF[] =
			{
			/* 
			"XAV","AVENUE",
			"XLA","LANDOVER",
			"NCR","CARROLL",
			"XBO","BOWIE",
			"XGR","GROVE",
			"XBR","BRIDGE",
			"XFU","FULTON",
			"XCH","CHARLES",
			"XPL","PAUL",
			"XBID","BIDDLE",
			"XBAY","BAY",
			"XRIVER","RIVER",
			"XGUN","GUNPOW",
			"XWOOD","WOOD",
			"XBUSH","BUSH",
			"XGRAC","GRACE",
			"XPV","PERRY",
			"XPRINC","PRINCE",
			"XBACON","BACON",
			"XDAVIS","DAVIS",
			"XRUTH","RUTHBY",
			"XRAG","RAGAN",
			"XYRD","YARD",
			"XBRND","BRANDY",
			"XWINE","WINE",
			"XLITH","LANDLITH",
			"XHOLL","HOLLY",
			"XHOOK","HOOK",
			"XBLD","BALDWIN",
			"XPH","PHIL",
			"NPENN","NO PENN",
			"SPENN","SO PENN",
			"XZO","MANTUA",
			"XNPHL","NO PHILA",
			"XSH","SHORE",
			*/
			"XHM","HOLMES",
			"XGY","GRUNDY",
			"MVMY___X", "MY",
			"XMO","MORRIS",
			"TRE", "TRENTON",
			"XFR","E. FAIR",
			"XHAM","HAM",
			"XMW","MIDWAY",
			"XCNT","COUNTY",
			"EDISON","EDISON",
			"XLINC","LINCOLN",
			"XMENLO","MENLO",
			"XISEL","ISELIN",
			"XELM", "ELMORA",
			"XCPHIGH", "HIGH",
			"XHU", "HUNTER",
			"XLANE", "LANE",
			"MET", "METRO PARK",
			"XCLIFF","CLIFF",
			"XUN", "UNION",
			// "XDOCKW", "DOCKW"
			"NWK", "NEWARK",
			"XDOCK", "DOCK",
			"XREA", "REA",
			"XHUD", "HUDSON",
			/* 
			 "XPOR", "PORTAL",
			"XBERG", "BERGEN",
			"XATWR", "PSW",
			"NYP", "PENN",
			"PSE", "PSE",
			"FTWR", "F",
			"HRLD", "HAROLD",
			"GATE", "GATE",
			"PBAY", "PELHAM BAY"
			*/
			"XCP75",  "CP-75",
			"RHI",		"RHINECLIFF",
			"XCP89",	"CP-89",
			"XCP94",	"CP-94",
			"XCP103",	"CP-103",
			"HUD",		"HUDSON ALB",
			"XCP114",	"CP-114",
			"XCP124",	"CP-124",
			"XCP141",	"CP-141",
			"XCP142",	"CP-142",
			"ALB",		"ALBANY RENSE",
			"CCP143",	"CP-143",
			"CCPLAB",	"CP-LAB",
			"CCP146",	"CP-146",
			"CCP156",	"CP-156",
			"CCP159",	"CP-159",
			"SDY",	  "SCHENECTADY",
			"CCP160",	"CP-160",
			"CCP169",	"CP-169"
			};
	
	public final static String TRACKS[] = {
	        "1", "1",
	        "2", "2",
	        "3", "3",
	        "4", "4",
	        "5", "5",
	        "0", "0",
	        "A", "A",
	        "B", "B",
	        "SGL", "SGL"
	       
	        
	};
			
	public final static String IGNORED_INTERLOCKINGS[] = {
			"WAS", "XWAS-H", "XWAS-C", "BAL", "PHL", 
			"CP216", "CP217", "CP223", "CP229", "CP230", "CP233", "CP234", "CP240",
			"CP241", "CP244", "CP255", "CP257", "CP261", "CP266", "NHV", "XFS",
			"XMR", "XCD", "XHLT", "XQUA", "XNEW", "XWD", "XHT", "XFRY",
			"XHAY", "XFLD", "XSPR", "SPG", "BWI", "WIL", "QSYD", "MET",
			"PJC", "TRE", "SSYD", "NWKAPT", "XHAYNES", "PHN", "ABE", "BOS",
			"XCV", "BBY", "XFO", "XRE", "XRF", "RTE", "XJC", "XMF",
			"XHL", "XHE", "XLW", "XOM", "PVD", "XAW", "XKR", "XDA",
			"KIN", "XHS", "WLY", "MYS", "XMS", "CPL", "GRT", "NLC",
			"XSC", "NAN", "XCN", "XVU", "OSB", "XBK", "XGD", "BNF",
			"BRP", "STM", "NRO", "WNL", "WND", "HFD", "BER", "MDN",
			"WFD", "CP92IN", "CP83IN", "CP79IN", "CP64IN", "CP57IN", "WOR", "CP43IN",
			"CP33IN", "FRA", "PVL", "NRK", "XPS", "NBK", "XVG", "XRO",
			"SRO", "XNX", "ALX", "XAF", "XSY", "XEDSALL", "BACKLIK", "ROLLING",
			"XBURKE", "BURKECT", "XCLIFTO", "MANASPK", "MANASS", "XMANASS", "NPN", "XORIANA",
			"XTOPPIN", "WBG", "WBP", "XDIANO", "XBEULAH", "RIVAN", "ARCAB", "HERM",
			"RVR", "XRV", "ASD", "XHN", "XND", "XML", "XMD", "XXR",
			"XHA", "XFB", "FBG", "XDJ", "LLR", "BKV", "QAN", "XQN",
			"XPM", "XPP", "RIP", "XFEATHR", "LOR", "XRW", "WDB", "PGH",
			"GNB", "LAB", "JST", "ALT", "HGD", "LEW", "XBKS", "XHAR",
			"HAR", "XSTATE", "XROY", "XFLOR", "XCORK", "LNC", "XLEA", "XPARK",
			"XTHORN", "XDOWN", "XFRAZ", "PAO", "XBM", "OBK", "ZOOJO", "ZOOD1",
			"STILES", "XFRAW", "XGLEN", "ARD", "DOW", "ELT", "TYR", "ALB",
			"XCP142", "XCP187", "PIT", "CP48IN", "SAB", "ESX", "WAB", "MPR",
			"RAN", "WRJ", "WNM", "CLA", "BLF", "BRA", "AMM", "XPALNEC",
			"PALMER", "EXT", "COT", "PAR", "MYJ", "MID", "CORN", "XSJ",
			"SATT", "POR", "CMILLS", "CPF196", "CPF197", "CPF198", "CPF199", "CPF200",
			"CPF209", "CPF211", "CPF226", "WEM", "CPF228", "CPF233", "CPF241", "CPF243",
			"DOV", "DHM", "CPF256", "CPF258", "EXR", "CPF273", "XRSMNT", "TNHAVER",
			"TNXCPAS", "TNXCPFY", "TNXCPLJ", "TNXCPWJ", "TNXWL", "TNXMS", "TNWIN", "TNXSM",
			"TNMYS", "TNXTW", "TNBOS", "XAY", "PTB", "RMT", "XRM", "WLN",
			"SSM", "RGH", "XFET", "CYN", "DNC", "BNC", "XGRO", "GRO",
			"HPT", "SAL", "KAN", "CLT",
			"EDGE","XCP176","XCP171","XCP150","XCP123","XCP109","CP99","CP98IN","WBAL",
			"HALE","ODE","BOWSTA","SEABK","CARROLL","XWI","XOAK","XMAG","MARTIN","JRSY",
			"HAMTWP","EDISON","XEDIS","METU","RAHW","LIND","ELIZ","NELZ","ACY",
			"BEACH","GRIFF","ABCON","SOPOMO","NOPOMO","EGHAR","SOLICA","NOLICA","HAMON",
			"SOWINS","NOWINS","SOFISH","NOFISH","ATCO","SOLUCAS","NOLUCAS","LDW","WCREST",
			"SORACE","XRACE","CHERRY","NORACE","JERSEY","PHUL","PUNIVRS","XARS","XPH2",
			"PHLAIR","DARBY","CURTIS","SHILL","FOLC","GLEN","NORWD","MOORE","RIDLY","CRUM",
			"EDDY","CHT","LAMOK","HLND","MHOOK","CLAY","CHURCH","XRUTH","XBELL","LEVIT",
			"BRIS","CROYD","TORR","HLMJ","TACO","BRIDE","EDDI","NPH","WISS","XIRON","POWLYD",
			"PHS","MERI","NARB","WYNN","HAVE","ROSE","VILL","RAD","STDAV","WAYN","STRAF",
			"DEV","BERW","DALE","MLV","FRAZYD","WHI",
			"XAV","XLA","NCR","XBO","XGR","XBR","XFU","XCH","XPL","PAUL","XBID","XBAY","XRIVER",
			"XGUN","XWOOD","XBUSH","BUSH","XGRAC","XPV","XPRINC","XBACON","XDAVIS","XRUTH","XRAG",
			"XYRD","XBRND","XWINE","XLITH","XHOLL","XHOOK","XBLD","XPH","NPENN","SPENN","XZO","XNPHL",
			"XSH","XHM","XGY","XPOR","XBERG","XATWR","NYP","PSE","FTWR","HRLD","GATE","PBAY",
			"XEMP","XINW","XCP12","XCP19","XCP25","XCP26","XCP33","XCP34","XCP35","XCP40",
			"XCP48","XCP58","XCP61","XCP64","XCP72","POU","XCP75","XDP75N","RHI","XCP89",
			"XCP94","XCP103","XCP114","HUD","XCP124","XCP141","XCP125","XCP115","XCP36",
			"CRT","YNY","CCP143","CCPLAB","CCP146","CCP156","CCP159","SDY","CCP160","DCPF485",
			"DCPF483","DCPF480","DHCPC24","DHCPC31","DHCPC33","DHCPC35","SAR","DHCPC37","FED",
			"DHCPC56","DHCPC58","DHCPC74","DHCPC77","VMTFRHV","VMTCAST","VMTWRUT","VMTRUTL","CHI",
			"XTR","DYE","REN","LAF","CRF","XAME","IND","COI","HMN","CIN","MAY","SPM","CAT","HUN",
			"CHW","MNG","THN","PRC","HIN","ALD","WSS","CLF","STA","CVS","CUL","MAIRPOR","SFD",
			"XSF","DLD","PAK","XBV","JAX","XSA","XFL","XLORT","LORTYD","MTR","CAPE","SLQ","CANNON",
			"ST JEAN","CANTIC","RSP","DCPC191","DCPC189","PLB","DCPC165","DCPC163","PRK","DCPC132","DCPC131","WSP",
			"DCPC124","DCPC123","POH","FTC","DCPC100","DCPC99","WHL","CCP169","CCP175","AMS","CCP184",
			"CCP235","UCA","CCP237","ROM","CCP283","SYR","CCP285","CCP290","SYRW","CCP291","CCP296","CCP369",
			"ROC","CCP373","CCP429","BUF","CCP433","CCP437","BFX","NCP8","NCP17","NCP22","NCP25","NFL",
			"RKV","HFY","MRB","CUM","COV","ALC","CLE","ELY","SKY","TOL","BYN","WTI","EKH","SOB","HMI",
			"ERI","DUK","XBER","LEF","XRSL","XMAY","XTHJ","X81S","X74S","X518","NFS","SCA","GMS","AST",
			"OKL","TOR","NCP28","DHCONTN","RVM","XALLIED","XPRTL","SECAUC","THRNDL","ORB","SAO","TNANDW",
			"XBMW" , "MVMRSVL", "MVMY__X","GRAW", "NK", "KEARNYJX", "MVMRSVLY", "MEKRNYJX",
			"XERIE","XLACK","XREA","XDOCKW","XSIX","XFRW","FRNCO","NCBAYHDY","NCBAYHDZ","NCPTPLB",
			"NCBRIEWX","NCBRIELX","NCMANSQ","NCSPRLK","NCBELMR","NCSHARKX","NCBRADB","NCASBPK",
			"NCALNST","NCELBRN","NCBATH_X","NCLONGBY","NCLONGBZ","NCBRNCHX","NCMONPK","NCOCNPTX",
			"NCLSLVR","NCBANKWX","NCRDBNK","NCBANK_X","NCMDLTN","NCHAZLT","NCLLOYDX","NCMATWN",
			"NCMATWEX","NCMORGNX","NCRARE_X","NCSAMBY","NCCHUREX","NCESSAYX","NCRIVERX","NCPAMBY",
			"NCWOOD_X","NCWDBRG","NCAVENL","NCGRAW_X","HLCAPE_X","MEMEADWX","MESANFDX","MELWHAKX",
			"MEWSTNWX","MEWSTNDX","MEESTNWX","MEESTNDX","METERM_X","MEHOB","NCBAYHDX","COUNTY_Y",
			"ATLANTIC","ACGSP","RACE","LVNK___X","LVUNTWP","LVTWNLYX","LVRSLPK","LVALDNEX",
			"LVALDNWX","RVCRNFD","RVGARWD","RVCLARKX","RVWFELD","RVCPSCTX","RVFANWD","RVNTHWD",
			"RVQUEENX","RVPLNFD","RVCPPLNX","RVDUNEL","RVMIDLSX","RVBROOKX","RVBNDBR","RVBRWTR",
			"RVWTRNJX","RVFNDRN","RVSOMVL","RVRARTN","RVBOYD_X","RVRARTNY","HLMMC__Y","HUDSON_Y",
			"RVHIBRG","RVARCH_X","RVANNAN","RVCLINTX","RVLEBAN","RVSARAWX","RVSARAEX","RVWHTHS",
			"RVNBRAN","RVBRAD_X","MCGTNTHY","MCCPCLVX","BLUNVRST","BLCEDARX","BLMCRHT","BLMTNAV",
			"BLUPMCR","BLWCGAV","BLWALST","MCBAYST","MCGLEN_X","MCGLRDG","MCBLMFD","MCWTSIN",
			"MCAMPERX","MERSEVLX","MEBROAD","MEBROADX","MEHARSNX","MCNOTCHX","BLGTNTHZ","MESUMMT",
			"MESUMTEX","MESHRTH","MEMLBRN","MEMLBRNX","MEMAPLEX","MEMAPLE","MESRANG","MEMNTN",
			"MEHGLND","MEORNGE","MEBRKCH","MEERANG","MEGREENX","GSGLADS","GSGLADEX","GSPEAPK",
			"GSFARHLX","GSFARHEX","GSFARHL","GSBRDVWX","GSBRDVLZ","GSBRDVEX","GSBSRDG","GSLYONS",
			"GSLYONSX","GSMLGTN","GSSTRLWX","GSSTRLGZ","GSSTRLEX","GSGILET","GSBKHGT","GSMRYHWX",
			"GSMRYHLZ","GSMRYHEX","GSNWPRV","GSCPWSTX","MESUMTWX","MEDOVER","MEDVEREX","MEEDVERX",
			"MEDENVLX","MEDENVL","MEMTTAB","MERTE10","MEMRPLN","MEBAKERX","MEMRSTN","MECNVNT",
			"MEMADSN","MEDREW_X","MECHTHM","MEDOVERX","XL0","XBRAY"

	};
	
	public final static String TRENTON_NAME = "TRENTON";
	public final static String MORRIS_NAME = "MORRIS";
	public final static String WEST_FAIR_NAME = "W. FAIR";
	public final static int TRENTON_OFFSET = 1;

	private final java.util.Map interlockingXRef = new HashMap();
	private final java.util.Set ignoredInterlockings = new HashSet(100);
	private final Map trackXRef = new HashMap();
	
	private final transient java.util.Map interlockingCounts = new HashMap();
	private int totalTrains = 0;
	private int totalTrainsIgnored = 0;
	private int numDups = 0;
	private int numRawTrains = 0;
/**
 * FileTranslater constructor.
 */
public FileTranslater() {
	super();
	
	loadInterlockingTables();
}
/**
 * Figures out the days the train runs on that it shouldn't, and that it doesn't run
 * on where it should.
 *
 * @param t timetable.amtrak.com.Train
 * @param firstDate java.util.Calendar
 * @param runsOn java.lang.String
 */
private void calculateNonStandardDays(Train t, Calendar firstDate, String runsOn) {
	
	/*
	Calendar work = (Calendar) firstDate.clone();
	
	for (int i=0; i<runsOn.length(); i++) {

		// figure out whether the train normal runs on this day of week.
		boolean normallyRuns = t.runsOn(work.get(Calendar.DAY_OF_WEEK));

		boolean isRunning = false;
		if (runsOn.substring(i, i+1).equalsIgnoreCase("Y")) {
			isRunning = true;
		}

		if (isRunning && (!normallyRuns)) {
			// train is running on a date it does not normally run on
			Calendar date = (Calendar) work.clone();
			t.getRunsOn().add(date);
			
		} else if ((!isRunning) && normallyRuns) {
			// train is not running on date it normal does run on
			Calendar date = (Calendar) work.clone();
			t.getDoesNotRun().add(date);
		}

		work.add(Calendar.DAY_OF_MONTH, 1);
			
	}
		
	*/			
	
}
/**
 * Calculates the offset in the array of Ys and Ns of the
 * the first Sunday.  If the timetable starts on Sunday, the offset
 * is 0, if the timetable starts on Saturday, the offset is 1, etc.
 * @return int
 * @param firstDate java.util.Calendar
 */
private int calculateSundayIndex(Calendar firstDate) {
	int dayOfWeek = firstDate.get(Calendar.DAY_OF_WEEK);

//	switch (dayOfWeek) {
//		case Calendar.SUNDAY:
//			return 0;
//		case Calendar.SATURDAY:
//			return 1;
//		case Calendar.FRIDAY:
//			return 2;
//		case Calendar.THURSDAY:
//			return 3;
//		case Calendar.WEDNESDAY:
//			return 4;
//		case Calendar.TUESDAY:
//			return 5;
//		case Calendar.MONDAY:
//			return 6;
//		default:
//			System.out.println("Programming error - invalid day of week value from Calendar");
//			System.exit(1);
//	}
//	
	return 0;
}
/**
 * Figures out whether train usually runs on a given date.
 *
 * @return boolean - true, it does
 * @param days java.lang.String - a string of "y" s and "n"s, indicating
 *                                whether it runs on that day.
 * @param index int - the day to check.
 */
private boolean decodeRunsOn(String days, int index) {

	index %= 7;

	for (int i=index; i<days.length(); i+=7) {
		if (days.substring(i, i+1).equalsIgnoreCase("Y")) {
			return true;
		} 
	}

	return false;
}
/**
 * Getst the set of interlockings that are ingored for translation.
 * @return java.util.Set - the set of ingored interlockings.
 */
private final java.util.Set getIgnoredInterlockings() {
	return ignoredInterlockings;
}
/**
 * Gets the map linking the interlocking to the number of trains
 * that are defined for it.
 * @return java.util.Map - a map keyed by interlocking of counts of trains.
 */
private final java.util.Map getInterlockingCounts() {
	return interlockingCounts;
}
/**
 * Gets the map used to translate between "our" interlocking name
 * and the name in file.
 * @return java.util.Map - a map.  The key is the raw interlocking name, the value
 * is the translated name.
 */
public final java.util.Map getInterlockingXRef() {
	return interlockingXRef;
}
/**
 * Gets the number of duplicates train entries.
 * @return int - the number of train entries that are duplicates.
 */
public int getNumDups() {
	return numDups;
}
/**
 * Gets the number of trains records from the input file.
 * @return int - the number of train records in the input file.
 */
public int getNumRawTrains() {
	return numRawTrains;
}
/**
 * Gets the raw (untranslated) train table.
 * @return timetable.amtrak.com.RawTimeTable - the raw train table.
 */
public RawTimeTable getRawTimeTable() {
	return rawTimeTable;
}
/**
 * Gets the translated time table.
 * @return timetable.amtrak.com.TimeTable - the translated train table.
 */
public final TimeTable getTimeTable() {
	return timeTable;
}
/**
 * Gets the total trains processed.
 * @return int - the total trains processed.
 */
private int getTotalTrains() {
	return totalTrains;
}
/**
 * Gets the total trains ignored (not on territory)
 * @return int - the total trains ignored.
 */
private int getTotalTrainsIgnored() {
	return totalTrainsIgnored;
}
/**
 * Loads the tables to translate the interlocking names.
 */
private void loadInterlockingTables() {

	
	for (int i=0; i<INTERLOCKING_XREF.length; i+=2) {
		getInterlockingXRef().put(INTERLOCKING_XREF[i], INTERLOCKING_XREF[i+1]);
	}	
	
	
	for (int i=0; i<IGNORED_INTERLOCKINGS.length; i++) {
		getIgnoredInterlockings().add(IGNORED_INTERLOCKINGS[i]);
	}		
	
	for (int i=0; i<TRACKS.length;) {
	    getTrackXRef().put(TRACKS[i++], TRACKS[i++]);
	}

}
/**
 * Checks for duplicate trains
 * @return int - the number of duplicate trains.
 */
private int lookForDups() {
	
	Map m = new HashMap(2000);
	int numDups = 0;
	
	Iterator i = getTimeTable().getTrains().iterator();
	
	while (i.hasNext()) {
		Train t = (Train) i.next();
		String key = t.getTrainName() + "." + t.getRailroadCompany();
		Train t1 = (Train) m.get(key);
		if (t1 == null) {
			m.put(key, t);
		} else {
			numDups++;
			
			// determine the type of duplication - complete match on the
			//   the days of the week (daysMatch=true), completely distinct
			//   days of the week (daysOverlap=false), or some days in 
			//   common (daysMatch = false && daysOverlap = true).
			boolean daysMatch = true;
			boolean daysOverlap = false;
			
			if (t.isSunday() && t1.isSunday()) {
				daysOverlap = true;
			} else if (t.isSunday() || t1.isSunday()) {
				daysMatch = false;
			}
				
			if (t.isMonday() && t1.isMonday()) {
				daysOverlap = true;
			} else if (t.isMonday() || t1.isMonday()) {
				daysMatch = false;
			}

			if (t.isTuesday() && t1.isTuesday()) {
				daysOverlap = true;
			} else if (t.isTuesday() || t1.isTuesday()) {
				daysMatch = false;
			}

			if (t.isWednesday() && t1.isWednesday()) {
				daysOverlap = true;
			} else if (t.isWednesday() || t1.isWednesday()) {
				daysMatch = false;
			}

			if (t.isThursday() && t1.isThursday()) {
				daysOverlap = true;
			} else if (t.isThursday() || t1.isThursday()) {
				daysMatch = false;
			}
			if (t.isFriday() && t1.isFriday()) {
				daysOverlap = true;
			} else if (t.isFriday() || t1.isFriday()) {
				daysMatch = false;
			}
			if (t.isSaturday() && t1.isSaturday()) {
				daysOverlap = true;
			} else if (t.isSaturday() || t1.isSaturday()) {
				daysMatch = false;
			}
			
			if ( daysMatch) {
				System.out.println("Warning:  two entries for " +
					               t.getRailroadCompany() + " " +
					               t.getTrainName() +
					               " found with matching days");
			} else if (!daysOverlap) {
				System.out.println("Info:  two entries for " +
					               t.getRailroadCompany() + " " +
					               t.getTrainName() +
					               " found, days do not overlap");
			} else {
				System.out.println("Warning:  two entries for " +
								   t.getRailroadCompany() + " " +
								   t.getTrainName() +
								   " found with overlapping days");			}
		}
	}

	return numDups;
					               
}
/**
 * main() implementation.  
 * @param args java.lang.String[]
 */
public static void main(String[] args) {

	// check the input parameters
	String usage = "Usage:  FileTranslater <input file or directory> <output file> <effective date>";
	if (args.length < 3) {
		System.out.println(usage);
		return;
	}

	String inputFilename = args[0];
	String outputFilename = args[1];
	String effectiveDateString = args[2];

	File f = new File(inputFilename);
	if (!f.exists()) {
		System.out.println("Error: " + inputFilename + " does not exist");
		System.out.println(usage);
		return;
	}

	f = new File(outputFilename);
	if (f.exists()) {
		if (!f.delete()) {
			System.out.println("Error: Unable to delete output file " + outputFilename);
			System.out.println(usage);
			return;
		}
	}

	boolean fileCreated = false;
	String errorMessage = null;
	try {
		if (f.createNewFile()) {
			fileCreated = true;
		}
	} catch (IOException ioe) {
		errorMessage = ioe.getMessage();
	}

	if (!fileCreated) {
		System.out.println("Error:  Unable to create output file " + outputFilename);
		if (errorMessage!=null) {
			System.out.println("        " + errorMessage);
		}
		System.out.println(usage);
		return;
	}


	// parse the effective date
	java.text.SimpleDateFormat df = new java.text.SimpleDateFormat("MM/dd/yyyy");
	Calendar effectiveDate = Calendar.getInstance();
	effectiveDate.clear();
	try {
		effectiveDate.setTime(df.parse(effectiveDateString));
	} catch (Exception e) {
		System.out.println("Error:  Invalid date format (expecting MM/DD/YYYY");
		System.out.println(usage);
	}
		

	BufferedWriter bw;
	try {
		bw = new BufferedWriter(new FileWriter(f));
	} catch (IOException ioe) {
		System.out.println("Error:  Unable to open output file " + outputFilename);
		System.out.println("        " + ioe.getMessage());
		System.out.println(usage);
		return;
	}
	

	// parse the input file(s)
	System.out.println("Parsing input files");
	RawTimeTableParser parser = new RawTimeTableParser();
	if (!parser.parse(inputFilename)) {
		System.out.println("Error:  Unable to parse input file(s)");
		return;
	}

	

	// translate the input file.
	System.out.println("Translating data");
	FileTranslater ft = new FileTranslater();
	ft.setRawTimeTable(parser.getRawTimeTable());
	if (!ft.translate()) {
		System.out.println("Error:  Unable to translate data");
		return;
	}

	// remove the duplicates
	System.out.println("Removing duplicate records ...");
	int numDups = ft.removeDups();
	if (numDups == 0) {
		System.out.println(" -- no duplicates found");
	} 
	
	// set the effective date passed in the run command
	ft.getTimeTable().setTimetableDate(effectiveDate);

	// write it out
	System.out.println("Saving trains to " + outputFilename);
	try {
		bw.write(ft.getTimeTable().toString());
		bw.flush();
		bw.close();
	} catch (IOException ioe) {
		System.out.println("Error writing to " + outputFilename);
		System.out.println(ioe.getMessage());
		return;
	}

	// check for duplicate entries
	System.out.println("Checking for duplicates");
	if (ft.lookForDups()==0) {
		System.out.println(" -- none found");
	}


	// Log any interlockings without time
	int numNone = 0;
	Iterator i = ft.getInterlockingXRef().values().iterator();
	System.out.println("Checking for interlockings with no scheduled times");
	
	while (i.hasNext()) {
		String name = (String) i.next();
		if (ft.getInterlockingCounts().get(name)==null) {
			numNone++;
			System.out.println("Warning:  Interlocking " + name + " has no scheduled times");
		}
	}

	if (numNone==0) {
		System.out.println("  -- none found");
	}

	// Log completion
	System.out.println("Completed: ");
	System.out.println("  " + ft.getNumRawTrains() + " read from schedule files");
	System.out.println("  " + ft.getTotalTrainsIgnored() + " skipped (not on territory)");
	System.out.println("  " + ft.getTotalTrains() + " trains converted");
	System.out.println("  " + ft.getNumDups() + " duplicate train entries removed");
	System.out.println("  " + (ft.getTotalTrains()-ft.getNumDups()) +
		                              " trains written to " + outputFilename);
		
}
/**
 * Checks for duplicate trains
 */
private int removeDups() {
	
	Map m = new HashMap(2000);
	List removeList = new ArrayList();
	
	Iterator iter = getTimeTable().getTrains().iterator();
	
	while (iter.hasNext()) {
		Train t = (Train) iter.next();
		String key = t.getTrainName() + "." + t.getRailroadCompany();
		List trainList = (List) m.get(key);
		if (trainList == null) {
			trainList = new ArrayList(7);
			trainList.add(t);
			m.put(key, trainList);
		} else {
			
			// check all of the unique (non-overlapping trains)
			int size = trainList.size();
			boolean addTrain = true;
			for (int i=0; i<size; i++) {
				Train t1 = (Train) trainList.get(i);
				// determine the type of duplication - complete match on the
				//   the days of the week (daysMatch=true), completely distinct
				//   days of the week (daysOverlap=false), or some days in 
				//   common (daysMatch = false && daysOverlap = true).
				boolean daysMatch = true;
				boolean daysOverlap = false;
				
				if (t.isSunday() && t1.isSunday()) {
					daysOverlap = true;
				} else if (t.isSunday() || t1.isSunday()) {
					daysMatch = false;
				}
					
				if (t.isMonday() && t1.isMonday()) {
					daysOverlap = true;
				} else if (t.isMonday() || t1.isMonday()) {
					daysMatch = false;
				}
	
				if (t.isTuesday() && t1.isTuesday()) {
					daysOverlap = true;
				} else if (t.isTuesday() || t1.isTuesday()) {
					daysMatch = false;
				}
	
				if (t.isWednesday() && t1.isWednesday()) {
					daysOverlap = true;
				} else if (t.isWednesday() || t1.isWednesday()) {
					daysMatch = false;
				}
	
				if (t.isThursday() && t1.isThursday()) {
					daysOverlap = true;
				} else if (t.isThursday() || t1.isThursday()) {
					daysMatch = false;
				}
				if (t.isFriday() && t1.isFriday()) {
					daysOverlap = true;
				} else if (t.isFriday() || t1.isFriday()) {
					daysMatch = false;
				}
				if (t.isSaturday() && t1.isSaturday()) {
					daysOverlap = true;
				} else if (t.isSaturday() || t1.isSaturday()) {
					daysMatch = false;
				}
	
	
				// see if this is a duplicate - runs on the same days?
				if (daysOverlap) {
					Train toBeRemoved = removeDuplicate(t, t1, daysMatch);
					removeList.add(toBeRemoved);
					trainList.set(i, (toBeRemoved==t1 ? t : t1));
					addTrain = false;
				} else {
					System.out.println("Keeping entries for " +
										t.getRailroadCompany() + " " +
										t.getTrainName() +
										" from " +
										t.getFileName() +
										" and " +
										t1.getFileName() +
										": days do not overlap"
										);

				}
			}
			
			if (addTrain) {
				trainList.add(t);
			}
		}
	}

	// now actually remove them
	setNumDups(removeList.size());
	iter = removeList.iterator();
	while (iter.hasNext()) {
		getTimeTable().getTrains().remove(iter.next());
	}

	return getNumDups();
					               
}
/**
 * Determines which of two entries to remove.
 * 
 * @param t - the first train.
 * @param t1 - the second (original) entry
 * @param daysMatch - flag indicating if all days match (used for logging)
 * @return - the train to remove.
 */
private Train removeDuplicate(Train t, Train t1, boolean daysMatch) {
	
	Train toBeRemoved = t.getFileDate().before(t1.getFileDate()) ? t : t1;
	Train toBeKept = (toBeRemoved==t) ? t1 : t;
	String descript = null;
	if (!daysMatch) {
		descript = "days DIFFER";
	} else {
		if (timesMatch(t, t1)) {
			descript = "duplicate";
		} else {
			descript = "days match, times differ";
		}
	}
	System.out.println("Replacing " +
				   t.getRailroadCompany() + " " +
				   t.getTrainName() +
				   " from " +
				   toBeRemoved.getFileName() + 
				   "(" +
				   TimeTable.DATE_FORMAT.format(toBeRemoved.getFileDate().getTime()) +
				   ") with " +
				   toBeKept.getFileName() + 
				   "(" +
				   TimeTable.DATE_FORMAT.format(toBeKept.getFileDate().getTime()) +
				   "): " +
				   descript
				   );
	return toBeRemoved;
}
/**
 * Sets the number of duplicate trains.
 * @param newNumDups int - the number of duplicate trains.
 */
public void setNumDups(int newNumDups) {
	numDups = newNumDups;
}
/**
 * Sets the number of raw train records.
 * @param newNumRawTrains int - the number of raw train records.
 */
public void setNumRawTrains(int newNumRawTrains) {
	numRawTrains = newNumRawTrains;
}
/**
 * Sets the raw train timetable.
 * @param newRawTimeTable timetable.amtrak.com.RawTimeTable
 */
public void setRawTimeTable(RawTimeTable newRawTimeTable) {
	rawTimeTable = newRawTimeTable;
}
/**
 * Sets the total trains.
 * @param newTotalTrains int
 */
private void setTotalTrains(int newTotalTrains) {
	totalTrains = newTotalTrains;
}
/**
 * Sets the total trains ignored.
 * @param newTotalTrainsIgnored int - the total trains ignored.
 */
private void setTotalTrainsIgnored(int newTotalTrainsIgnored) {
	totalTrainsIgnored = newTotalTrainsIgnored;
}
/**
 * Compares the schedule times for two train records.
 * @return boolean - all scheduled times matched.
 * @param t1 com.amtrak.timetable.Train - the first record. 
 * @param t2 com.amtrak.timetable.Train - the second record.
 */
private boolean timesMatch(Train t1, Train t2) {

	Set s = new HashSet();

	// add the elements from one train to the set ...
	//  (actually using toString() to avoid creating a hash() method
	Iterator i = t1.getScheduleTimes().iterator();
	while (i.hasNext()) {
		s.add(i.next().toString());
	}

	// remove them based upon the second the train.
	i = t2.getScheduleTimes().iterator();
	while (i.hasNext()) {
		String item = i.next().toString();
		if (s.contains(item)) {
			s.remove(item);
		} else {
			return false;
		}
	}

	// if we are left with nothing, they matched.
	return s.isEmpty();
}
/**
 * Translate between the raw timetable and the actual.
 *
 * @return boolean true, the translation was successful.
 */
public boolean translate() {

	// timetable information
	getTimeTable().setDescription(getRawTimeTable().getTimetableName());
	getTimeTable().setTimetableDate(getRawTimeTable().getTimetableDate());
	getTimeTable().getFiles().addAll(getRawTimeTable().getFilenames());

	for (int i=0; i<getRawTimeTable().getTrains().size(); i++) {
		if (!translateTrain((RawTrain)getRawTimeTable().getTrains().get(i))) {
			return false;
		}
	}
	return true;
}
/**
 * Formats and returns a ScheduleTime object from the raw source.
 *
 * @return timetable.amtrak.com.ScheduleTime - the translated scheduled time.
 * @param rst timetable.amtrak.com.RawScheduleTime - the raw scheduled time.
 * @param daysRunning int - the number of days back this train was scheduled for.
 */
private ScheduleTime translateScheduleTime(RawScheduleTime rst, int daysRunning) {

	String realName;

	realName = (String) getInterlockingXRef().get(rst.getLocationName());
	if (realName==null) {
		
		// log an error (first time only and only)
		if (!getIgnoredInterlockings().contains(rst.getLocationName())) {
			System.out.println("Info only:  No interlocking assigned for " + rst.getLocationName() +
				               ", ignoring");
			getIgnoredInterlockings().add(rst.getLocationName());
		}
		return null;
	} else if (realName.length()==0) {
		// no cross reference, but seen before ...
		return null;
	}

	ScheduleTime time = new ScheduleTime();
	time.setLocation(realName);
	
	if (rst.getTrack() != null) {
	    String track = (String) getTrackXRef().get(rst.getTrack());
	    if (track==null) {
	        track = (String) getTrackXRef().get(realName + "." + rst.getTrack());
	    }
	    
	    if (track==null) {
	        track=rst.getTrack();
	        System.out.println("Unable to translate track " + rst.getTrack() + " at " + realName );
	        getTrackXRef().put(realName+"."+track, track);
	    }
	   
	    time.setTrack(track);

	}

	// adjust the time to the minute
	Calendar c = (Calendar) rst.getScheduledArrivalTime().clone();
	if (c.get(Calendar.SECOND) >= 30) {
		c.add(Calendar.MINUTE, 1);
	}
	c.set(Calendar.SECOND, 0);
	time.setTime(c);
	
	time.setDaysBack(daysRunning);

	// increment the count at this interlocking
	Integer count = (Integer)getInterlockingCounts().get(realName);
	if (count==null) {
		getInterlockingCounts().put(realName, new Integer(1));
	} else {
		count = new Integer(count.intValue()+1);
		getInterlockingCounts().put(realName, count);
	}
	
	return time;
}
/**
 * Translates a train record.
 * @return boolean - record was translated and added to the translated 
 * timetable
 * @param train timetable.amtrak.com.RawTrain - the raw record to be translated.
 */
private boolean translateTrain(RawTrain rt) {

	// increment the total number of trains
	setNumRawTrains(getNumRawTrains()+1);
	
	Train t = new Train();

	t.setTrainName(rt.getTrainName());
	t.setRailroadCompany(rt.getRRCompany());
	

	t.setFileDate(rt.getFileDate());
	t.setFileName(rt.getFileName());
	
//	Calendar c = (Calendar) rt.getFirstRunDate().clone();
	Calendar c = getRawTimeTable().getTimetableDate();
	c.set(Calendar.HOUR, 0);
	c.set(Calendar.MINUTE, 0);
	c.set(Calendar.SECOND, 0);
	c.set(Calendar.MILLISECOND, 0);
	t.setFirstRun(c);

	
	
	// figure out the Sunday index in the runs array
	int sundayIndex = calculateSundayIndex(getRawTimeTable().getTimetableDate());

	// set the standard days the train runs on
	t.setSunday(decodeRunsOn(rt.getRunsOn(), sundayIndex));
	t.setMonday(decodeRunsOn(rt.getRunsOn(), sundayIndex+1));
	t.setTuesday(decodeRunsOn(rt.getRunsOn(), sundayIndex+2));
	t.setWednesday(decodeRunsOn(rt.getRunsOn(), sundayIndex+3));
	t.setThursday(decodeRunsOn(rt.getRunsOn(), sundayIndex+4));
	t.setFriday(decodeRunsOn(rt.getRunsOn(), sundayIndex+5));
	t.setSaturday(decodeRunsOn(rt.getRunsOn(), sundayIndex+6));

	// now do the nonstandard days
	calculateNonStandardDays(t, getRawTimeTable().getTimetableDate(), rt.getRunsOn());

	// translate the scheduled times.
	Comparator compare = new Comparator() {
		public int compare(Object a, Object b) {
			RawScheduleTime ra = (RawScheduleTime) a;
			RawScheduleTime rb = (RawScheduleTime) b;
			return ra.getSequenceNumber()-rb.getSequenceNumber();
		};
	};

	Collections.sort(rt.getScheduledTimes(), compare);
	
	ScheduleTime trentonScheduledTime = null;
	ScheduleTime morrisScheduledTime = null;
			
	if (rt.getScheduledTimes().size()>0) {
		RawScheduleTime rst = (RawScheduleTime) rt.getScheduledTimes().get(0);
		Calendar lastTime = rst.getScheduledArrivalTime();
		int lastOffset = 0;
		String lastLocation = rst.getLocationName();
		
		for (int i=0; i<rt.getScheduledTimes().size(); i++) {
			rst = (RawScheduleTime) rt.getScheduledTimes().get(i);
			if (rst.getScheduledArrivalTime().before(lastTime)) {
			    
			    // see if we go past midnight - if not, log an error.
			    if ((lastTime.get(Calendar.AM_PM)==Calendar.PM) && 
			            (rst.getScheduledArrivalTime().get(Calendar.AM_PM)==Calendar.AM)) {
			        lastOffset++;
			    } else if (getInterlockingXRef().containsKey(rst.getLocationName())) {
			        StringBuffer b = new StringBuffer();
			        b.append("Error: train ");
			        b.append(t.getTrainName());
			        b.append(" has scheduled times out of order:");
			        b.append("   time at ");
			        b.append(rst.getLocationName());
			        b.append(" (");
			        b.append(TIME_FORMAT.format(rst.getDepartureTime().getTime()));
			        b.append(") ");
			        b.append(" is before time at ");
			        b.append(lastLocation);
			        b.append(" (");
			        b.append(TIME_FORMAT.format(lastTime.getTime()));
			        b.append(") ");
			        System.out.println(b.toString());
			        
			    }
			}
			
			ScheduleTime st = translateScheduleTime(rst, lastOffset);

			if (st!=null) {

				
				// save trenton, morris times so that we can interpolate.
				if (st.getLocation().equals(TRENTON_NAME)) {
				    trentonScheduledTime = st;
				} else if (st.getLocation().equals(MORRIS_NAME)) {
				    morrisScheduledTime = st;
				}
				
				if ((trentonScheduledTime != null) && (morrisScheduledTime != null)) {
				    ScheduleTime wfair = createWestFairTime(t.getTrainName(), trentonScheduledTime, morrisScheduledTime);
				    t.getScheduleTimes().add(wfair);
				    trentonScheduledTime = morrisScheduledTime = null;
				}
				
				t.getScheduleTimes().add(st);
			}
			
			lastTime = rst.getScheduledArrivalTime();
			lastLocation = rst.getLocationName();
		}
	}
			
	if (t.getScheduleTimes().size()>0) {	
		getTimeTable().getTrains().add(t);
		setTotalTrains(getTotalTrains()+1);
	} else {
		setTotalTrainsIgnored(getTotalTrainsIgnored()+1);
	}

	
	return true;
}

	private ScheduleTime createWestFairTime(String trainName, ScheduleTime trenton, ScheduleTime morris) {
	    
	    boolean eastBound = false;
	    long dayMilles = (morris.getDaysBack() - trenton.getDaysBack()) * 24 * 60 * 60 * 1000;
	    if (morris.getDaysBack() < trenton.getDaysBack()) {
	        eastBound = true;
	    } else if (trenton.getDaysBack() > morris.getDaysBack()) {
	        eastBound = false;
	    } else {
	        if (morris.getTime().before(trenton.getTime())) {
	            eastBound = true;
	        } else if (morris.getTime().after(trenton.getTime())) {
	            eastBound = false;
	        } else {
		        StringBuffer b = new StringBuffer();
		        b.append("Error: train ");
		        b.append(trainName);
		        b.append(" has the same schedule time at Morris and Trenton: ");
		        b.append(TIME_FORMAT.format(trenton.getTime()));
		        System.out.println(b.toString());
		        return null;
	        }
	    }
	    
	    ScheduleTime time = new ScheduleTime();
	    time.setLocation(WEST_FAIR_NAME);
	    time.setTime((Calendar)trenton.getTime().clone());
	    time.setDaysBack(trenton.getDaysBack());
	    
	    
	    
	    if (eastBound) {
	        time.setTrack(morris.getTrack());
	        
	        // adjust for the case where it's midnight.
	        if ( (time.getTime().get(Calendar.HOUR_OF_DAY)==0) && (time.getTime().get(Calendar.MINUTE) < TRENTON_OFFSET)) {
	            time.getTime().add(Calendar.HOUR_OF_DAY, 24);
	            time.setDaysBack(time.getDaysBack()+1);
	        }

	        time.getTime().add(Calendar.MINUTE, -TRENTON_OFFSET);
	        
	    } else {
	        time.setTrack(trenton.getTrack());
	        time.getTime().add(Calendar.MINUTE, TRENTON_OFFSET);
	        if (time.getTime().get(Calendar.HOUR_OF_DAY) >= 24) {
	            time.getTime().add(Calendar.HOUR, -24);
	            time.setDaysBack(time.getDaysBack()-1);
	        }
	    }
	    
	    return time;
	}
    /**
     * @return Returns the trackXRef.
     */
    public Map getTrackXRef() {
        return trackXRef;
    }
}

