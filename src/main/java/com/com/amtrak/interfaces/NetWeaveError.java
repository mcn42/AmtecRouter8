package com.amtrak.interfaces;

/**
 * Insert the type's description here.
 * Creation date: (12/27/2001 2:11:43 PM)
 * @author: 
 */
public class NetWeaveError {
	public static transient final int NWDS_SUCCESSFUL = -1;
	public static transient final int NWDS_PENDING = -2;
	public static transient final int NWDS_EOF = -3;
	public static transient final int NWDS_ISCALL = -4;
	public static transient final int NWDS_ISHANGUP = -5;
	public static transient final int NWDS_REJECTED = -6;
	public static transient final int NWDS_ISNEWCLIENT = -7;
	public static transient final int NWDS_TRANSACTION_ACTIVE = -8;
	public static transient final int NWDS_TRANSACTION_COMMITTED = -9;
	public static transient final int NWDS_TRANSACTION_ABORTED = -10;
	public static transient final int NWDS_PASSWORD_REQUIRED = -11;
	public static transient final int NWDS_ALREADY_EXISTS = 102;
	public static transient final int NWDS_FILE_NOT_FOUND = 103;
	public static transient final int NWDS_FILE_IN_USE = 104;
	public static transient final int NWDS_ILLEGAL_FILENAME = 105;
	public static transient final int NWDS_PROCESS_NOT_FOUND = 106;
	public static transient final int NWDS_FILE_NOT_OPEN = 107;
	public static transient final int NWDS_SYSTEM_NOT_FOUND = 109;
	public static transient final int NWDS_BAD_PARAMETER = 110;
	public static transient final int NWDS_FILE_IS_FULL = 111;
	public static transient final int NWDS_DISK_ERROR = 112;
	public static transient final int NWDS_OPERATION_FAILED = 113;
	public static transient final int NWDS_ACCESS_VIOLATION = 114;
	public static transient final int NWDS_SECURITY_VIOLATION = 115;
	public static transient final int NWDS_RECORD_IS_LOCKED = 116;
	public static transient final int NWDS_LINK_DOWN = 117;
	public static transient final int NWDS_NOT_IMPLEMENTED = 118;
	public static transient final int NWDS_PROCESS_NOT_CONNECTED = 119;
	public static transient final int NWDS_LIBRARY_ERROR = 120;
	public static transient final int NWDS_DATA_OVERFLOW = 121;
	public static transient final int NWDS_INVALID_OPERATION = 122;
	public static transient final int NWDS_MAX_SERVERS_RUNNING = 123;
	public static transient final int NWDS_NOT_OPEN_FOR_UPDATE = 130;
	public static transient final int NWDS_NOT_OPEN_FOR_DELETE = 131;
	public static transient final int NWDS_NOT_OPEN_WITH_INDEX = 132;
	public static transient final int NWDS_NOT_OPEN_FOR_WRITE = 133;
	public static transient final int NWDS_RMS_UPDATE_FAILED = 134;
	public static transient final int NWDS_RMS_DELETE_FAILED = 135;
	public static transient final int NWDS_RMS_ERASE_FAILED = 136;
	public static transient final int NWDS_RMS_NODE_NAME = 137;
	public static transient final int NWDS_RMS_SEARCHLIST = 138;
	public static transient final int NWDS_RMS_WILDCARDS = 139;
	public static transient final int NWDS_RMS_CREATE_FAILED = 140;
	public static transient final int NWDS_RMS_CONNECT_FAILED = 141;
	public static transient final int NWDS_RMS_CLOSE_FAILED = 142;
	public static transient final int NWDS_OPEN_FAILED = 143;
	public static transient final int NWDS_READ_FAILED = 144;
	public static transient final int NWDS_WRITE_FAILED = 145;
	public static transient final int NWDS_SEEK_FAILED = 146;
	public static transient final int NWDS_EXECUTE_FAILED = 147;
	public static transient final int NWDS_DUPLICATE_PROCESS = 148;
	public static transient final int NWDS_BAD_PROCESS_NAME = 149;
	public static transient final int NWDS_STOP_FAILED = 150;
	public static transient final int NWDS_INIT_ERROR = 151;
	public static transient final int NWDS_NO_MEMORY = 152;
	public static transient final int NWDS_INVALID_RECORD_NUMBER = 160;
	public static transient final int NWDS_DELETED_RECORD = 161;
	public static transient final int NWDS_INDEX_NOT_FOUND = 162;
	public static transient final int NWDS_ITEM_INDEX = 163;
	public static transient final int NWDS_KEY_MUST_BE_EXPLICIT = 164;
	public static transient final int NWDS_INVALID_KEYED_RELATION = 165;
	public static transient final int NWDS_RECORD_NOT_FOUND = 166;
	public static transient final int NWDS_POSITION_FAILED = 167;
	public static transient final int NWDS_DELETE_FAILED = 168;
	public static transient final int NWDS_RECORD_TOO_SHORT = 169;
	public static transient final int NWDS_INVALID_RECORD_SIZE = 170;
	public static transient final int NWDS_RECORD_TOO_LONG = 171;
	public static transient final int NWDS_INVALID_DUPLICATE_KEY = 172;
	public static transient final int NWDS_RECORD_IN_USE = 173;
	public static transient final int NWDS_TAPE_PAST_EOT = 174;
	public static transient final int NWDS_LONG_RECORD = 175;
	public static transient final int NWDS_UPDATE_FAILED = 176;
	public static transient final int NWDS_PORT_NOT_ATTACHED = 177;
	public static transient final int NWDS_INVALID_IO_OPERATION = 178;
	public static transient final int NWDS_DIRECTORY_EXISTS = 179;
	public static transient final int NWDS_FILE_EXISTS = 180;
	public static transient final int NWDS_INVALID_FILE_TYPE = 181;
	public static transient final int NWDS_NOT_A_FILE = 182;
	public static transient final int NWDS_WRONG_VERSION = 183;
	public static transient final int NWDS_MUST_LOCK_IMPLICITLY = 184;
	public static transient final int NWDS_CANNOT_REGION_LOCK = 185;
	public static transient final int NWDS_NOT_ON_DIR = 186;
	public static transient final int NWDS_FILE_MODIFIED_DURING_READS = 187;
	public static transient final int NWDS_PORT_ALREADY_ATTACHED = 188;
	public static transient final int NWDS_BAD_HANDLE = 189;
	public static transient final int NWDS_BAD_ADDRESS = 190;
	public static transient final int NWDS_BAD_PROTOCOL = 191;
	public static transient final int NWDS_ZERO_DATA_SIZE = 192;
	public static transient final int NWDS_BAD_SERVER_NAME = 193;
	public static transient final int NWDS_TIMEOUT = 194;
	public static transient final int NWDS_NO_DATA = 195;
	public static transient final int NWDS_IO_PROCESSED = 196;
	public static transient final int NWDS_IO_NOT_PROCESSED = 197;
	public static transient final int NWDS_NO_OUTSTANDING_IO = 198;
	public static transient final int NWDS_INI_FILE_NOT_OPEN = 199;
	public static transient final int NWDS_INI_FILE_NOT_FOUND = 200;
	public static transient final int NWDS_INVALID_SUBSTITUTION = 201;
	public static transient final int NWDS_POSITION_UNDEFINED = 202;
	public static transient final int NWDS_CI2_SELF_LOCKED = 203;
	public static transient final int NWDS_CI2_NOT_LOCKED = 204;
	public static transient final int NWDS_CI2_NOT_OUR_LOCK = 205;
	public static transient final int NWDS_INVALID_ITEM = 206;
	public static transient final int NWDS_KERNEL_NOT_INITIALIZED = 207;
	public static transient final int NWDS_NO_TRANSACTION = 208;
	public static transient final int NWDS_INVALID_TRANSACTION_ID = 209;
	public static transient final int NWDS_NO_TRANSACTION_MONITORING = 210;
	public static transient final int NWDS_TRANSACTION_INCOMPLETE = 211;
	public static transient final int NWDS_STALE_ROW = 212;
	public static transient final int NWDS_LOGON_DISABLED = 213;
	public static transient final int NWDS_LOGON_DENIED = 214;
	public static transient final int NWDS_REQUEST_DENIED = 215;
	public static transient final int NWDS_DDL_MISSING_FIELD = 216;
	public static transient final int NWDS_DDL_INVALID_FIELD = 217;
	public static transient final int NWDS_DDL_SIZE_MISMATCH = 218;
	public static transient final int NWDS_DDL_NOT_DEFINED = 219;
	public static transient final int NWDS_NAME_NOT_FOUND = 220;
	public static transient final int NWDS_VMS_GETJPI_FAILED = 221;
	public static transient final int NWDS_VMS_CREPRC_FAILED = 222;
	public static transient final int NWDS_SQL_ERROR = 223;
	public static transient final int NWDS_SQL_BAD_USERNAME = 224;
	public static transient final int NWDS_SQL_BAD_PASSWORD = 225;
	public static transient final int NWDS_SQL_LOGON_FAILED = 226;
	public static transient final int NWDS_SQL_INVALID_COLUMN = 227;
	public static transient final int NWDS_SQL_INVALID_VERB = 228;
	public static transient final int NWDS_DLL_NOT_LOADED = 229;
	public static transient final int NWDS_DLL_IN_USE = 230;
	public static transient final int NWDS_RESUBMIT_TRANSACTION = 231;
	public static transient final int NWDS_BAD_INI_PARAMETER = 232;
	public static transient final int NWDS_NO_NWDS_TRANS_ID = 233;
	public static transient final int NWDS_ABORTED_BY_USER = 234;
	public static transient final int NWDS_TP_NOT_INITIALIZED = 235;
	public static transient final int NWDS_UX_USER_DATA_TO_PROCESS = 236;
	public static transient final int NWDS_WOULD_BLOCK = 237;
/**
 * Insert the method's description here.
 * Creation date: (12/27/2001 2:17:18 PM)
 */
public static String getNWDSErrnoText( int nwdsErrno ) {
	
	String nwdsErrnoText;
	
	switch (nwdsErrno) {
	    case NWDS_SUCCESSFUL: 
	    	nwdsErrnoText = "NetWeave call completed successfully"; 
	    	break;
	    case NWDS_PENDING: 
	    	nwdsErrnoText = "remote request pending"; 
	    	break;
	    case NWDS_EOF: 
	    	nwdsErrnoText = "end of file"; 
	    	break;
	    case NWDS_ISCALL: 
	    	nwdsErrnoText = "call from new client, needs accept"; 
	    	break;
	    case NWDS_ISHANGUP: 
	    	nwdsErrnoText = "hangup from client"; 
	    	break;
	    case NWDS_REJECTED: 
	    	nwdsErrnoText = "call has been rejected"; 
	    	break;
	    case NWDS_ISNEWCLIENT: 
	    	nwdsErrnoText = "data from new client"; 
	    	break;
	    case NWDS_TRANSACTION_ACTIVE: 
	    	nwdsErrnoText = "transaction is active"; 
	    	break;
	    case NWDS_TRANSACTION_COMMITTED: 
	    	nwdsErrnoText = "transaction has been committed"; 
	    	break;
	    case NWDS_TRANSACTION_ABORTED: 
	    	nwdsErrnoText = "transaction has been aborted"; 
	    	break;
	    case NWDS_PASSWORD_REQUIRED: 
	    	nwdsErrnoText = "password is required after logon"; 
	    	break;
	    case NWDS_ALREADY_EXISTS: 
	    	nwdsErrnoText = "file already exists"; 
	    	break;
	    case NWDS_FILE_NOT_FOUND: 
	    	nwdsErrnoText = "file not found"; 
	    	break;
	    case NWDS_FILE_IN_USE: 
	    	nwdsErrnoText = "file is currently in use"; 
	    	break;
	    case NWDS_ILLEGAL_FILENAME: 
	    	nwdsErrnoText = "illegal file specification"; 
	    	break;
	    case NWDS_PROCESS_NOT_FOUND: 
	    	nwdsErrnoText = "process not found"; 
	    	break;
	    case NWDS_FILE_NOT_OPEN: 
	    	nwdsErrnoText = "file has not been opened"; 
	    	break;
	    case NWDS_SYSTEM_NOT_FOUND: 
	    	nwdsErrnoText = "system node not recognized"; 
	    	break;
	    case NWDS_BAD_PARAMETER: 
	    	nwdsErrnoText = "bad parameter passed"; 
	    	break;
	    case NWDS_FILE_IS_FULL: 
	    	nwdsErrnoText = "file is full"; 
	    	break;
	    case NWDS_DISK_ERROR: 
	    	nwdsErrnoText = "disk error received"; 
	    	break;
	    case NWDS_OPERATION_FAILED: 
	    	nwdsErrnoText = "operation failed"; 
	    	break;
	    case NWDS_ACCESS_VIOLATION: 
	    	nwdsErrnoText = "access violation"; 
	    	break;
	    case NWDS_SECURITY_VIOLATION: 
	    	nwdsErrnoText = "security violation"; 
	    	break;
	    case NWDS_RECORD_IS_LOCKED: 
	    	nwdsErrnoText = "record is already locked"; 
	    	break;
	    case NWDS_LINK_DOWN: 
	    	nwdsErrnoText = "communication link is down"; 
	    	break;
	    case NWDS_NOT_IMPLEMENTED: 
	    	nwdsErrnoText = "feature not implemented"; 
	    	break;
	    case NWDS_PROCESS_NOT_CONNECTED: 
	    	nwdsErrnoText = "process not connected"; 
	    	break;
	    case NWDS_LIBRARY_ERROR: 
	    	nwdsErrnoText = "library error"; 
	    	break;
	    case NWDS_DATA_OVERFLOW: 
	    	nwdsErrnoText = "data overflow"; 
	    	break;
	    case NWDS_INVALID_OPERATION: 
	    	nwdsErrnoText = "invalid operation"; 
	    	break;
	    case NWDS_MAX_SERVERS_RUNNING: 
	    	nwdsErrnoText = "maximum servers running"; 
	    	break;
	    case NWDS_NOT_OPEN_FOR_UPDATE: 
	    	nwdsErrnoText = "file not open for update"; 
	    	break;
	    case NWDS_NOT_OPEN_FOR_DELETE: 
	    	nwdsErrnoText = "file not open for delete"; 
	    	break;
	    case NWDS_NOT_OPEN_WITH_INDEX: 
	    	nwdsErrnoText = "file not open with indexing"; 
	    	break;
	    case NWDS_NOT_OPEN_FOR_WRITE: 
	    	nwdsErrnoText = "file not open for write"; 
	    	break;
	    case NWDS_RMS_UPDATE_FAILED: 
	    	nwdsErrnoText = "RMS update failed"; 
	    	break;
	    case NWDS_RMS_DELETE_FAILED: 
	    	nwdsErrnoText = "RMS delete failed"; 
	    	break;
	    case NWDS_RMS_ERASE_FAILED: 
	    	nwdsErrnoText = "RMS erase failed"; 
	    	break;
	    case NWDS_RMS_NODE_NAME: 
	    	nwdsErrnoText = "VAX node name error"; 
	    	break;
	    case NWDS_RMS_SEARCHLIST: 
	    	nwdsErrnoText = "RMS searchlist error"; 
	    	break;
	    case NWDS_RMS_WILDCARDS: 
	    	nwdsErrnoText = "RMS wildcard error"; 
	    	break;
	    case NWDS_RMS_CREATE_FAILED: 
	    	nwdsErrnoText = "RMS create failed"; 
	    	break;
	    case NWDS_RMS_CONNECT_FAILED: 
	    	nwdsErrnoText = "RMS connect failed"; 
	    	break;
	    case NWDS_RMS_CLOSE_FAILED: 
	    	nwdsErrnoText = "RMS close failed"; 
	    	break;
	    case NWDS_OPEN_FAILED: 
	    	nwdsErrnoText = "open file failed"; 
	    	break;
	    case NWDS_READ_FAILED: 
	    	nwdsErrnoText = "read from file failed"; 
	    	break;
	    case NWDS_WRITE_FAILED: 
	    	nwdsErrnoText = "write to file failed"; 
	    	break;
	    case NWDS_SEEK_FAILED: 
	    	nwdsErrnoText = "seek to position in file failed"; 
	    	break;
	    case NWDS_EXECUTE_FAILED: 
	    	nwdsErrnoText = "execute image failed"; 
	    	break;
	    case NWDS_DUPLICATE_PROCESS: 
	    	nwdsErrnoText = "duplicate process name"; 
	    	break;
	    case NWDS_BAD_PROCESS_NAME: 
	    	nwdsErrnoText = "bad process name"; 
	    	break;
	    case NWDS_STOP_FAILED: 
	    	nwdsErrnoText = "stop process failed"; 
	    	break;
	    case NWDS_INIT_ERROR: 
	    	nwdsErrnoText = "initialization error"; 
	    	break;
	    case NWDS_NO_MEMORY: 
	    	nwdsErrnoText = "process out of memory"; 
	    	break;
	    case NWDS_INVALID_RECORD_NUMBER: 
	    	nwdsErrnoText = "invalid record number"; 
	    	break;
	    case NWDS_DELETED_RECORD: 
	    	nwdsErrnoText = "deleted record"; 
	    	break;
	    case NWDS_INDEX_NOT_FOUND: 
	    	nwdsErrnoText = "index not found"; 
	    	break;
	    case NWDS_ITEM_INDEX: 
	    	nwdsErrnoText = "item index"; 
	    	break;
	    case NWDS_KEY_MUST_BE_EXPLICIT: 
	    	nwdsErrnoText = "key must be explicit"; 
	    	break;
	    case NWDS_INVALID_KEYED_RELATION: 
	    	nwdsErrnoText = "invalid keyed relation"; 
	    	break;
	    case NWDS_RECORD_NOT_FOUND: 
	    	nwdsErrnoText = "record not found"; 
	    	break;
	    case NWDS_POSITION_FAILED: 
	    	nwdsErrnoText = "position failed"; 
	    	break;
	    case NWDS_DELETE_FAILED: 
	    	nwdsErrnoText = "delete failed"; 
	    	break;
	    case NWDS_RECORD_TOO_SHORT: 
	    	nwdsErrnoText = "record too short"; 
	    	break;
	    case NWDS_INVALID_RECORD_SIZE: 
	    	nwdsErrnoText = "invalid record size"; 
	    	break;
	    case NWDS_RECORD_TOO_LONG: 
	    	nwdsErrnoText = "record too long"; 
	    	break;
	    case NWDS_INVALID_DUPLICATE_KEY: 
	    	nwdsErrnoText = "invalid duplicate key"; 
	    	break;
	    case NWDS_RECORD_IN_USE: 
	    	nwdsErrnoText = "record in use"; 
	    	break;
	    case NWDS_TAPE_PAST_EOT: 
	    	nwdsErrnoText = "tape past eot"; 
	    	break;
	    case NWDS_LONG_RECORD: 
	    	nwdsErrnoText = "long record"; 
	    	break;
	    case NWDS_UPDATE_FAILED: 
	    	nwdsErrnoText = "update failed"; 
	    	break;
	    case NWDS_PORT_NOT_ATTACHED: 
	    	nwdsErrnoText = "port not attached"; 
	    	break;
	    case NWDS_INVALID_IO_OPERATION: 
	    	nwdsErrnoText = "invalid io operation"; 
	    	break;
	    case NWDS_DIRECTORY_EXISTS: 
	    	nwdsErrnoText = "directory exists"; 
	    	break;
	    case NWDS_FILE_EXISTS: 
	    	nwdsErrnoText = "file exists"; 
	    	break;
	    case NWDS_INVALID_FILE_TYPE: 
	    	nwdsErrnoText = "invalid file type"; 
	    	break;
	    case NWDS_NOT_A_FILE: 
	    	nwdsErrnoText = "not a file"; 
	    	break;
	    case NWDS_WRONG_VERSION: 
	    	nwdsErrnoText = "wrong version"; 
	    	break;
	    case NWDS_MUST_LOCK_IMPLICITLY: 
	    	nwdsErrnoText = "must lock implicitly"; 
	    	break;
	    case NWDS_CANNOT_REGION_LOCK: 
	    	nwdsErrnoText = "cannot region lock"; 
	    	break;
	    case NWDS_NOT_ON_DIR: 
	    	nwdsErrnoText = "not on dir"; 
	    	break;
	    case NWDS_FILE_MODIFIED_DURING_READS: 
	    	nwdsErrnoText = "file modified during reads"; 
	    	break;
	    case NWDS_PORT_ALREADY_ATTACHED: 
	    	nwdsErrnoText = "port already attached"; 
	    	break;
	    case NWDS_BAD_HANDLE: 
	    	nwdsErrnoText = "invalid netweave handle"; 
	    	break;
	    case NWDS_BAD_ADDRESS: 
	    	nwdsErrnoText = "invalid network address"; 
	    	break;
	    case NWDS_BAD_PROTOCOL: 
	    	nwdsErrnoText = "invalid network protocol"; 
	    	break;
	    case NWDS_ZERO_DATA_SIZE: 
	    	nwdsErrnoText = "attempt to write zero data"; 
	    	break;
	    case NWDS_BAD_SERVER_NAME: 
	    	nwdsErrnoText = "invalid netweave server name"; 
	    	break;
	    case NWDS_TIMEOUT: 
	    	nwdsErrnoText = "operation timed out"; 
	    	break;
	    case NWDS_NO_DATA: 
	    	nwdsErrnoText = "no data available on handle"; 
	    	break;
	    case NWDS_IO_PROCESSED: 
	    	nwdsErrnoText = "asynchronous I/O processed"; 
	    	break;
	    case NWDS_IO_NOT_PROCESSED: 
	    	nwdsErrnoText = "asynchronous I/O not processed"; 
	    	break;
	    case NWDS_NO_OUTSTANDING_IO: 
	    	nwdsErrnoText = "no outstanding io"; 
	    	break;
	    case NWDS_INI_FILE_NOT_OPEN: 
	    	nwdsErrnoText = "INI file not open"; 
	    	break;
	    case NWDS_INI_FILE_NOT_FOUND: 
	    	nwdsErrnoText = "INI file not found"; 
	    	break;
	    case NWDS_INVALID_SUBSTITUTION: 
	    	nwdsErrnoText = "Invalid substitution"; 
	    	break;
	    case NWDS_POSITION_UNDEFINED: 
	    	nwdsErrnoText = "position undefined"; 
	    	break;
	    case NWDS_CI2_SELF_LOCKED: 
	    	nwdsErrnoText = "CI2 self locked"; 
	    	break;
	    case NWDS_CI2_NOT_LOCKED: 
	    	nwdsErrnoText = "CI2 Not locked"; 
	    	break;
	    case NWDS_CI2_NOT_OUR_LOCK: 
	    	nwdsErrnoText = "CI2 Not our lock"; 
	    	break;
	    case NWDS_INVALID_ITEM: 
	    	nwdsErrnoText = "Invalid item"; 
	    	break;
	    case NWDS_KERNEL_NOT_INITIALIZED: 
	    	nwdsErrnoText = "Kernel not initialized"; 
	    	break;
	    case NWDS_NO_TRANSACTION: 
	    	nwdsErrnoText = "No Transaction"; 
	    	break;
	    case NWDS_INVALID_TRANSACTION_ID: 
	    	nwdsErrnoText = "Invalid transaction id"; 
	    	break;
	    case NWDS_NO_TRANSACTION_MONITORING: 
	    	nwdsErrnoText = "No transaction monitoring"; 
	    	break;
	    case NWDS_TRANSACTION_INCOMPLETE: 
	    	nwdsErrnoText = "Transaction incomplete"; 
	    	break;
	    case NWDS_STALE_ROW: 
	    	nwdsErrnoText = "Stale row"; 
	    	break;
	    case NWDS_LOGON_DISABLED: 
	    	nwdsErrnoText = "Logon disabled"; 
	    	break;
	    case NWDS_LOGON_DENIED: 
	    	nwdsErrnoText = "Logon denied"; 
	    	break;
	    case NWDS_REQUEST_DENIED: 
	    	nwdsErrnoText = "Request denied by server"; 
	    	break;
	    case NWDS_DDL_MISSING_FIELD: 
	    	nwdsErrnoText = "Missing DDL field"; 
	    	break;
	    case NWDS_DDL_INVALID_FIELD: 
	    	nwdsErrnoText = "Invalid DDL field"; 
	    	break;
	    case NWDS_DDL_SIZE_MISMATCH: 
	    	nwdsErrnoText = "DDL size does not match file"; 
	    	break;
	    case NWDS_DDL_NOT_DEFINED: 
	    	nwdsErrnoText = "DDL_ENTRY not set for name"; 
	    	break;
	    case NWDS_NAME_NOT_FOUND: 
	    	nwdsErrnoText = "Name not found in INI file"; 
	    	break;
	    case NWDS_VMS_GETJPI_FAILED: 
	    	nwdsErrnoText = "VMS SYS$GETJPI failed"; 
	    	break;
	    case NWDS_VMS_CREPRC_FAILED: 
	    	nwdsErrnoText = "VMS SYS$CREPRC failed"; 
	    	break;
	    case NWDS_SQL_ERROR: 
	    	nwdsErrnoText = "Error from SQL Server"; 
	    	break;
	    case NWDS_SQL_BAD_USERNAME: 
	    	nwdsErrnoText = "Invalid SQL user name"; 
	    	break;
	    case NWDS_SQL_BAD_PASSWORD: 
	    	nwdsErrnoText = "Invalid SQL password"; 
	    	break;
	    case NWDS_SQL_LOGON_FAILED: 
	    	nwdsErrnoText = "SQL logon failed"; 
	    	break;
	    case NWDS_SQL_INVALID_COLUMN: 
	    	nwdsErrnoText = "Invalid SQL column index"; 
	    	break;
	    case NWDS_SQL_INVALID_VERB: 
	    	nwdsErrnoText = "Invalid SQL verb for call"; 
	    	break;
	    case NWDS_DLL_NOT_LOADED: 
	    	nwdsErrnoText = "NWDS.DLL is not loaded"; 
	    	break;
	    case NWDS_DLL_IN_USE: 
	    	nwdsErrnoText = "NWDS.DLL is already in use"; 
	    	break;
	    case NWDS_WOULD_BLOCK: 
	    	nwdsErrnoText = "The call would block (retry later)"; 
	    	break;
	    case NWDS_BAD_INI_PARAMETER: 
	    	nwdsErrnoText = "invalid/missing INI file parameter"; 
	    	break;
		default: 
			nwdsErrnoText = "Unknown NetWeave error (" + nwdsErrno + ")";
	}

	return nwdsErrnoText;

}
/**
 * Insert the method's description here.
 * Creation date: (12/27/2001 2:53:39 PM)
 * @return boolean
 * @param nwdsErrno int
 */
public static boolean isNWDS_EOF(int nwdsErrno) {

    if (nwdsErrno == NWDS_EOF) {
	    return true;
    }
    else {
	    return false;
    }
		
}
/**
 * Insert the method's description here.
 * Creation date: (12/27/2001 2:45:48 PM)
 * @return boolean
 * @param nwdsErrno int
 */
public static boolean isNWDSError(int nwdsErrno) {

	switch (nwdsErrno) {
	    case NWDS_SUCCESSFUL: 
			return false;
	    case NWDS_PENDING: 
			return false;
	    case NWDS_EOF: 
			return false;
	    case NWDS_ISCALL: 
			return false;
	    case NWDS_ISNEWCLIENT: 
			return false;
	    case NWDS_TRANSACTION_ACTIVE: 
			return false;
	    case NWDS_TRANSACTION_COMMITTED: 
			return false;
	    case NWDS_TRANSACTION_ABORTED: 
			return false;
		default: 
			return true;
	}
	
}
/**
 * Insert the method's description here.
 * Creation date: (12/27/2001 2:53:39 PM)
 * @return boolean
 * @param nwdsErrno int
 */
public static boolean isNWDSWarning(int nwdsErrno) {

	switch (nwdsErrno) {
	    case NWDS_SUCCESSFUL: 
			return false;
	    case NWDS_PENDING: 
			return true;
	    case NWDS_EOF: 
			return true;
	    case NWDS_ISCALL: 
			return true;
	    case NWDS_ISNEWCLIENT: 
			return true;
	    case NWDS_TRANSACTION_ACTIVE: 
			return true;
	    case NWDS_TRANSACTION_COMMITTED: 
			return true;
	    case NWDS_TRANSACTION_ABORTED: 
			return true;
		default: 
			return false;
	}
	
}
}
