/**
 * Arrow server interface.
 *
 * Contains methods for implementing the SOAP interface with Arrow.
 * Created: 05/03/2017
 * 
 * 07/28/2017 SPR-U587 Add exception handling for TrainStatusRQ 
 * 06/21/2019 UN-1286 Generalize the exception handling for TrainInfoRQ
 * 4/19/2023  UN-3103 PasA comment out the ancient com.sun library
 *  @author Bill Bock 
 */

package com.amtrak.esb;

import javax.xml.ws.BindingProvider;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.amtrak.config.ArrowConnection;
import com.amtrak.TrainInfov2.TrainInfoRQ;
import com.amtrak.TrainInfov2.TrainInfoRS;
import com.amtrak.UpdateTrainStatus.UpdateTrainStatusRQ;
import com.amtrak.UpdateTrainStatus.UpdateTrainStatusRS;
import com.amtrak.TrainManifest.TrainManifestRQ;
import com.amtrak.TrainManifest.TrainManifestRS;
import com.amtrak.TrainInfov2.AmtrakWebservicesTrainInformationTrainInfoServicesPortType;
import com.amtrak.TrainInfov2.AmtrakWebservicesTrainInformationTrainInfoServicesService;
import com.amtrak.TrainManifest.TrainManifestPortType1;
import com.amtrak.TrainManifest.CrewManifestService;
import com.amtrak.UpdateTrainStatus.AmtrakWebservicesTrainInformationUpdateTrainStatusServicesPortType;
import com.amtrak.UpdateTrainStatus.AmtrakWebservicesTrainInformationUpdateTrainStatusServicesService;

public class SOAPServices
		implements TrainManifestPortType1, AmtrakWebservicesTrainInformationTrainInfoServicesPortType,
		AmtrakWebservicesTrainInformationUpdateTrainStatusServicesPortType {
	
	private static final String UPDATE_TRAIN_STATUS_URI = "/updateTrainStatus";
	private static final String TRAIN_INFOV2_URI = "/trainInfov2";
	private static final String TRAIN_MANIFEST_URI = "/trainManifest";

	private static final Logger logger = LogManager.getLogger(SOAPServices.class.getName());

	private final AmtrakWebservicesTrainInformationUpdateTrainStatusServicesService updateTrainStatusService = new AmtrakWebservicesTrainInformationUpdateTrainStatusServicesService();
	private final AmtrakWebservicesTrainInformationUpdateTrainStatusServicesPortType updateTrainStatusPort = updateTrainStatusService.getAmtrakWebservicesTrainInformationUpdateTrainStatusServicesPort0();
	private final AmtrakWebservicesTrainInformationTrainInfoServicesService trainInfoService = new AmtrakWebservicesTrainInformationTrainInfoServicesService();
	private final AmtrakWebservicesTrainInformationTrainInfoServicesPortType trainInfoPort = trainInfoService.getAmtrakWebservicesTrainInformationTrainInfoServicesPort0();
	private final CrewManifestService crewManifestService = new CrewManifestService();
	private final TrainManifestPortType1 crewManifestPort = crewManifestService.getCrewManifestService();

	private ArrowConnection fieldConfiguration = null;
	

	public SOAPServices(ArrowConnection config) {
		super();
		this.fieldConfiguration = config;
		this.initializeServices();
	}

	/**
	 * Initialize clients for the three SOAP services
	 */
	private void initializeServices() {
		// UpdateTrainStatus
		String endpointUrl = String.format("%s%s", getSoapConfig().getArrowURL(), UPDATE_TRAIN_STATUS_URI);
		BindingProvider prov = (BindingProvider) updateTrainStatusPort;
		prov.getRequestContext().put(BindingProvider.USERNAME_PROPERTY, (getSoapConfig().getUserId()));
		prov.getRequestContext().put(BindingProvider.PASSWORD_PROPERTY, (getSoapConfig().getPassword()));
		prov.getRequestContext().put(BindingProvider.ENDPOINT_ADDRESS_PROPERTY, endpointUrl);		

		// TrainInfoV2
		endpointUrl = String.format("%s%s", getSoapConfig().getArrowURL(), TRAIN_INFOV2_URI);
		prov = (BindingProvider) trainInfoPort;
		prov.getRequestContext().put(BindingProvider.USERNAME_PROPERTY, (getSoapConfig().getUserId()));
		prov.getRequestContext().put(BindingProvider.PASSWORD_PROPERTY, (getSoapConfig().getPassword()));
		prov.getRequestContext().put(BindingProvider.ENDPOINT_ADDRESS_PROPERTY, endpointUrl);

		// CrewManifest
		endpointUrl = String.format("%s%s", getSoapConfig().getArrowURL(), TRAIN_MANIFEST_URI);
		prov = (BindingProvider) crewManifestPort;
		prov.getRequestContext().put(BindingProvider.USERNAME_PROPERTY, (getSoapConfig().getUserId()));
		prov.getRequestContext().put(BindingProvider.PASSWORD_PROPERTY, (getSoapConfig().getPassword()));
		prov.getRequestContext().put(BindingProvider.ENDPOINT_ADDRESS_PROPERTY, endpointUrl);
	}

	/**
	 * Sends the updateTrainStatusRQ message and returns an UpdateTrainStatusRS
	 * 
	 * @param UpdateTrainStatusRQ
	 * 
	 */
	public UpdateTrainStatusRS processUpdateTrainStatus(UpdateTrainStatusRQ updateTrainStatusRQ) {

		UpdateTrainStatusRS response = null;
		// Send the message and receive the response
		// Note: For updateTrainStatusRQ allow exceptions to fall back to the
		// OSMessageQueue run() method.
		// It will handle the exception and process the retry attempts.
		response = this.updateTrainStatusPort.processUpdateTrainStatus(updateTrainStatusRQ);

		return response;
	}

	/**
	 * Sends the TrainInfoRQ message and returns an trainInfoRS
	 * 
	 * @param TrainInfoRQ
	 * 
	 */
	public TrainInfoRS processTrainInfo(TrainInfoRQ trainInfoRQ) {

		TrainInfoRS response = null;
		// Send the message and receive the response
		try {
			response = this.trainInfoPort.processTrainInfo(trainInfoRQ);
		} catch (Exception e) {
			getLogger().error("SOAP Exception on processTrainInfo request", e);
		}
		return response;
	}

	/**
	 * Sends the TrainManifestRQ message and returns an TrainManifestRS
	 * 
	 * @param TrainManifestRQ
	 * 
	 */
	public TrainManifestRS getCrewManifest(TrainManifestRQ trainManifestRQ) {

		TrainManifestRS response = null;

		// Send the message and receive the response
		try {
			response = this.crewManifestPort.getCrewManifest(trainManifestRQ);
		} catch (Exception e) {
			getLogger().error("SOAP Exception on getCrewManifest request", e);
		}

		return response;
	}

	protected Logger getLogger() {
		return logger;
	}

	/**
	 * Gets the configuration property (com.amtrak.config.ArrowConnection) value.
	 * 
	 * @return The configuration property value.
	 * @see #setConfiguration
	 */
	public ArrowConnection getSoapConfig() {
		return fieldConfiguration;
	}

	/**
	 * Sets the configuration property (com.amtrak.config.ArrowConfiguration) value.
	 * 
	 * @param configuration The new value for the property.
	 * @see #getConfiguration
	 */
	public void setSoapConfig(ArrowConnection configuration) {
		fieldConfiguration = configuration;
	}

}
