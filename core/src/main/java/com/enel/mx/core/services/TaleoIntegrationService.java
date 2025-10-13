package com.enel.mx.core.services;

import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.List;

import javax.xml.soap.SOAPException;
import javax.xml.soap.SOAPMessage;

import org.apache.sling.api.resource.ResourceResolverFactory;
import org.apache.sling.jcr.api.SlingRepository;

import com.day.cq.replication.Replicator;
import com.enel.mx.core.beans.JobOfferBean;

public interface TaleoIntegrationService {

	public SOAPMessage soapRequest(String wsUrl, SOAPMessage envelop) throws SOAPException;

	public SOAPMessage requestMexicoJobs(String basicAuth, int pageIndex, Boolean loggerEnabled) throws Exception;

	public SOAPMessage requestAllJobs(String basicAuth, int pageIndex, Boolean loggerEnabled) throws Exception;

	public List<JobOfferBean> getJobOfferBeanFromResponse(List<SOAPMessage> soapResponses, Boolean loggerEnabled,
			SimpleDateFormat dateFormatWs, String taleoJobPath) throws Exception;

	public void saveResultInAssets(InputStream in, String path, String mimeType, SlingRepository repo,
			ResourceResolverFactory resourceResolverFactory, Replicator replicator, boolean replicate);

}
