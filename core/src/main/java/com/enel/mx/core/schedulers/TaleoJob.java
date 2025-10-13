package com.enel.mx.core.schedulers;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

import javax.xml.soap.SOAPBody;
import javax.xml.soap.SOAPException;
import javax.xml.soap.SOAPMessage;

import org.apache.commons.lang.StringUtils;
import org.apache.sling.api.resource.ResourceResolverFactory;
import org.apache.sling.jcr.api.SlingRepository;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.metatype.annotations.AttributeDefinition;
import org.osgi.service.metatype.annotations.AttributeType;
import org.osgi.service.metatype.annotations.Designate;
import org.osgi.service.metatype.annotations.ObjectClassDefinition;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.w3c.dom.Node;

import com.day.cq.replication.Replicator;
import com.day.cq.search.QueryBuilder;
import com.enel.mx.core.beans.JobOfferBean;
import com.enel.mx.core.services.TaleoIntegrationService;
import com.fasterxml.jackson.databind.ObjectMapper;

@Designate(ocd = TaleoJob.TaleoJobConfig.class)
@Component(service = Runnable.class)
public class TaleoJob implements Runnable {

	@ObjectClassDefinition(name = "Taleo Job", description = "Taleo Job")
	public static @interface TaleoJobConfig {

		@AttributeDefinition(name = "Cron-job expression")
		String scheduler_expression() default "*/30 * * * * ?";

		@AttributeDefinition(name = "Concurrent task", description = "Whether or not to schedule this task concurrently")
		boolean scheduler_concurrent() default false;

		@AttributeDefinition(name = "Web service Url", description = "Web service Url")
		String getWsUrl() default "";

		@AttributeDefinition(name = "Taleo Job Path url", description = "To generate the URL, expected format: https://<URL>?job={0}&lang={1}")
		String getTaleoJobPath() default "https://enel.taleo.net/careersection/ex01/jobdetail.ftl?job={0}&lang={1}";

		@AttributeDefinition(name = "Content path to sabe the result json", description = "Content path to sabe the result json")
		String getDamAssetPath() default "/content/dam/TaleoJobs.json";

		@AttributeDefinition(name = "Enable Replication", description = "Enable replication")
		boolean isEnableReplication() default false;

		@AttributeDefinition(name = "Web service Basic Auth", description = "Web service Basic Auth")
		String getWsBasicAuth() default "";

		@AttributeDefinition(name = "Job Offers Quantity", description = "Max number of calls executed toward Taleo Service, max pages processed")
		int getMaxNumberCalls() default 10;

		@AttributeDefinition(name = "Date format for parsing from WS", description = "Java Date Format for parsing results date from WS")
		String getDateFormatWs() default "yyyy-MM-dd'T'HH:mm:ss";

		@AttributeDefinition(name = "TaleoJob enabled", description = "Whether or not to enable this scheduler")
		boolean isTaleoJobEnabled() default false;

		@AttributeDefinition(name = "logger.enabled", description = "If true, logs will be served as normal. If Not the current job won't log anything", type = AttributeType.BOOLEAN)
		boolean isLoggerEnabled() default true;
	}

	private static final Logger LOG = LoggerFactory.getLogger(TaleoJob.class);

	private String commonDamPath = "";
	private String wsUrl = "";
	private String taleoJobPath = "";
	private String basicAuth = "";
	private int maxNumberCalls;
	private boolean taleoJobEnabled = true;
	private boolean isReplicationEnable = false;
	private boolean loggerEnabled;

	private int pageIndex = 0;
	private int pageCount = 0;

	private SimpleDateFormat dateFormatWs;

	@Reference
	private SlingRepository repo;
	@Reference
	protected ResourceResolverFactory resourceResolverFactory;
	@Reference
	private Replicator replicator;
	@Reference
	private QueryBuilder queryBuilder;

	@Reference
	private TaleoIntegrationService service;

	@Activate
	protected void activate(final TaleoJobConfig config) throws Exception {
		this.wsUrl = config.getWsUrl();
		this.basicAuth = config.getWsBasicAuth();
		this.dateFormatWs = new SimpleDateFormat(config.getDateFormatWs());
		this.maxNumberCalls = config.getMaxNumberCalls();
		this.taleoJobEnabled = config.isTaleoJobEnabled();
		this.loggerEnabled = config.isLoggerEnabled();
		this.commonDamPath = config.getDamAssetPath();
		this.isReplicationEnable = config.isEnableReplication();
		this.taleoJobPath = config.getTaleoJobPath();
		if (loggerEnabled && LOG.isInfoEnabled()) {
			LOG.info("Taleo Job - Web service Url = " + this.wsUrl);
			LOG.info("Taleo Job - Web service Basic Auth = " + this.basicAuth);
			LOG.info("Taleo Job - Date format for parsing ws dates = " + config.getDateFormatWs());
			LOG.info("Taleo Job - Quantity of job offers requested to Taleo web service = "
					+ config.getMaxNumberCalls());
			LOG.info("Taleo Job - Enabled = " + config.isTaleoJobEnabled());
		}

	}

	@Override
	public void run() {
		if (this.taleoJobEnabled) {
			List<SOAPMessage> soapResponsesList = new ArrayList<>();

			if (loggerEnabled && LOG.isInfoEnabled()) {
				LOG.info("Taleo Job - Path into dam where the file will be stored = {}", this.commonDamPath);
			}

			try {
				SOAPMessage soapResponse = service.soapRequest(this.wsUrl,
						service.requestAllJobs(this.basicAuth, 1, this.loggerEnabled));
				soapResponsesList.add(soapResponse);
				checkAndSaveCurrentPageCountAndPageIndex(soapResponse);
				pageIndex += 1;

				// print SOAP Response
				if (loggerEnabled && LOG.isDebugEnabled()) {
					LOG.debug("WS RESPONSE_LOG:" + soapMessageToString(soapResponse));
				}
				while (pageCount != 0 && pageIndex != 0 && pageIndex <= pageCount && pageIndex <= maxNumberCalls) {
					soapResponse = service.soapRequest(this.wsUrl,
							service.requestAllJobs(this.basicAuth, pageIndex, this.loggerEnabled));
					soapResponsesList.add(soapResponse);
					checkAndSaveCurrentPageCountAndPageIndex(soapResponse);
					pageIndex += 1;
				}
				List<JobOfferBean> jobs = service.getJobOfferBeanFromResponse(soapResponsesList, loggerEnabled,
						dateFormatWs, taleoJobPath);

				ObjectMapper mapper = new ObjectMapper();
				InputStream in = new ByteArrayInputStream(mapper.writeValueAsBytes(jobs));

				service.saveResultInAssets(in, this.commonDamPath, "application/json", repo, resourceResolverFactory,
						replicator, this.isReplicationEnable);

			} catch (Exception e) {
				LOG.error("TALEO_JOB_ERROR " + e.getMessage(), e);
			}
		} else {
			if (loggerEnabled && LOG.isInfoEnabled()) {
				LOG.info("Taleo Job - disabled");
			}
		}

	}

	private void checkAndSaveCurrentPageCountAndPageIndex(SOAPMessage soapResponse) {
		try {
			SOAPBody soapBody = soapResponse.getSOAPBody();
			if (soapBody != null) {
				if (soapBody.getElementsByTagName("ns1:findPartialEntitiesResponse") != null) {
					Node findPartialEntitiesResponse = soapBody.getElementsByTagName("ns1:findPartialEntitiesResponse")
							.item(0);
					Node entities = findPartialEntitiesResponse.getFirstChild();

					Node pageCountNode = entities.getAttributes().getNamedItem("pageCount");
					if (pageCountNode != null && StringUtils.isNotBlank(pageCountNode.getNodeValue())) {
						pageCount = Integer.parseInt(pageCountNode.getNodeValue());
					}

					Node pageIndexNode = entities.getAttributes().getNamedItem("pageIndex");
					if (pageIndexNode != null && StringUtils.isNotBlank(pageIndexNode.getNodeValue())) {
						pageIndex = Integer.parseInt(pageIndexNode.getNodeValue());
					}
				}
			}
		} catch (SOAPException e) {
			LOG.error("SOAPException ", e.getMessage());
		}
	}

	private String soapMessageToString(SOAPMessage message) throws Exception {
		String result = "";
		if (message != null) {
			ByteArrayOutputStream baos = null;
			try {
				baos = new ByteArrayOutputStream();
				message.writeTo(baos);
				result = baos.toString();
			} catch (Exception e) {
			} finally {
				if (baos != null) {
					try {
						baos.close();
					} catch (IOException ioe) {
					}
				}
			}
		}
		return result;
	}

}
