package com.amtrak.util;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.TimeZone;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.amtrak.UpdateTrainStatus.ErrorType;
import com.amtrak.UpdateTrainStatus.UpdateTrainStatusRQ;
import com.amtrak.UpdateTrainStatus.UpdateTrainStatusRQ.TrainStatusInfo.Status.Arrival;
import com.amtrak.UpdateTrainStatus.UpdateTrainStatusRQ.TrainStatusInfo.Status.Departure;
import com.amtrak.UpdateTrainStatus.UpdateTrainStatusRS;

/**
 * This class audits OS Update request/response pairs for success/failure and writes the results to a 
 *  CSV file in the PSCCQA router folder.
 *  It's owned by the OSResponseConverter and called from the processResponse() method and may eventually 
 *  replace the Log4j auditing.
 */
public class OSUpdateAuditor {
    private BufferedWriter writer = null;
    private String outputFileSpec;
    private Logger logger = LogManager.getLogger();
    private boolean ready = false;

    private final String header = "\"Log Time\",\"OS Time\",\"Train ID\",\"Location\",\"Response\",\"Code\"\n";
    private final SimpleDateFormat osTimeFormat = new SimpleDateFormat("HH:mm");
    private final SimpleDateFormat timestampFormat = new SimpleDateFormat("MM/dd/yyyy HH:mm:ss");

    public OSUpdateAuditor(String outputFileSpec) {
        this.outputFileSpec = outputFileSpec;
        this.initialize();
    }

    private final void initialize() {
        try {
            File f = new File(this.outputFileSpec);
            boolean exists = f.exists();
            logger.info(String.format("Output file exists: %s", exists));
            this.writer = new BufferedWriter(new FileWriter(f, true));
            if (!exists) {
                this.writer.write(header);
                this.writer.flush();
            }
            Runtime.getRuntime().addShutdownHook(new Shutdown(this));
            ready = true;
        } catch (IOException e) {
            logger.error(String.format("Couldn't open OSUpdateAuditor output file at '%s'", outputFileSpec), e);
            ready = false;
        }
    }

    public synchronized void logOSUpdateResponse(UpdateTrainStatusRQ request, UpdateTrainStatusRS response) {
        if (!ready)
            return;
        if (request == null) {
            logger.error("Request was null");
            return;
        }
        if (response == null) {
            logger.error("Response was null");
            return;
        }
        StringBuilder sb = new StringBuilder();
        String osTime = "<?>";
        Arrival arrival = request.getTrainStatusInfo().getStatus().getArrival();
        if (arrival != null && arrival.getValue() != null) {
            GregorianCalendar cal = arrival.getValue().toGregorianCalendar();
            cal.setTimeZone(TimeZone.getDefault());
            osTime = this.osTimeFormat.format(cal.getTimeInMillis());
        } else {
            Departure dep = request.getTrainStatusInfo().getStatus().getDeparture();
            if (dep == null || dep.getValue() == null) {
                logger.error("Could not audit OS Update, No Arrival/Departure time specified");
                return;
            }
            GregorianCalendar cal = dep.getValue().toGregorianCalendar();
            cal.setTimeZone(TimeZone.getDefault());
            osTime = this.osTimeFormat.format(cal.getTimeInMillis());
        }
        sb.append(String.format("\"%s\",", this.timestampFormat.format(System.currentTimeMillis())));
        sb.append(String.format("\"%s\",", osTime));
        sb.append(String.format("\"%s\",", request.getTrainStatusInfo().getTrainNumber()));
        sb.append(String.format("\"%s\",", request.getTrainStatusInfo().getStation().getLocationCode()));
        if (response.getErrors() != null) {
            List<ErrorType> errors = response.getErrors().getError();
            if (errors.isEmpty()) {
                sb.append("\"Error data is empty\"");
            } else {
                // Assume one error at a time from Arrow
                ErrorType et = errors.get(0);
                sb.append(String.format("\"Type %s - %s\",\"%s\"\n", et.getType(), et.getValue(),et.getCode()));

            }
        } else if (response.getSuccess() != null) {
            sb.append("\"SUCCESS\",\"0\"\n");
        }
        try {
            this.writer.write(sb.toString());
            this.writer.flush();
        } catch (IOException e) {
            logger.error("Failed to write line to output file", e);
        }

    }

    public void close() {
        try {
            if (this.writer != null)
                this.writer.close();
        } catch (IOException e) {
            logger.error(String.format("Couldn't close OSUpdateAuditor output file at '%s'", outputFileSpec), e);
        }
    }

    public class Shutdown extends Thread {
        OSUpdateAuditor instance = null;

        public Shutdown(OSUpdateAuditor instance) {
            this.instance = instance;
        }

        @Override
        public void run() {
            super.run();
            if (this.instance != null)
                this.instance.close();
        }

    }
}