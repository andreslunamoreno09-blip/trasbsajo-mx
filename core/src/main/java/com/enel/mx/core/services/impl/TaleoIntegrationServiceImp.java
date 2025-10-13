package com.enel.mx.core.services.impl;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.MessageFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.jcr.Binary;
import javax.jcr.Session;
import javax.jcr.ValueFactory;
import javax.xml.soap.MessageFactory;
import javax.xml.soap.MimeHeaders;
import javax.xml.soap.SOAPBody;
import javax.xml.soap.SOAPConnection;
import javax.xml.soap.SOAPConnectionFactory;
import javax.xml.soap.SOAPElement;
import javax.xml.soap.SOAPEnvelope;
import javax.xml.soap.SOAPException;
import javax.xml.soap.SOAPMessage;
import javax.xml.soap.SOAPPart;

import org.apache.commons.lang.StringEscapeUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.sling.api.resource.LoginException;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.resource.ResourceResolverFactory;
import org.apache.sling.jcr.api.SlingRepository;
import org.apache.sling.jcr.resource.api.JcrResourceConstants;
import org.osgi.service.component.annotations.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import com.day.cq.dam.api.Asset;
import com.day.cq.dam.api.AssetManager;
import com.day.cq.replication.ReplicationActionType;
import com.day.cq.replication.ReplicationOptions;
import com.day.cq.replication.Replicator;
import com.enel.mx.core.beans.JobOfferBean;
import com.enel.mx.core.constants.EnelConstants;
import com.enel.mx.core.services.TaleoIntegrationService;
import com.enel.mx.core.utils.EnelUtils;

@Component(service = { TaleoIntegrationService.class })
public class TaleoIntegrationServiceImp implements TaleoIntegrationService {

	private static final Logger LOG = LoggerFactory.getLogger(TaleoIntegrationServiceImp.class);

	public SOAPMessage soapRequest(String wsUrl, SOAPMessage envelop) throws SOAPException {
		// Create SOAP Connection
		SOAPConnectionFactory soapConnectionFactory = SOAPConnectionFactory.newInstance();
		SOAPConnection soapConnection = soapConnectionFactory.createConnection();
		// Send SOAP Message to SOAP Server
		SOAPMessage soapResponse = soapConnection.call(envelop, wsUrl);
		try {
			soapConnection.close();
		} catch (SOAPException e) {
			LOG.error("SOAPConnection Exception {}", e.getMessage());
		}
		return soapResponse;
	}

	public SOAPMessage requestMexicoJobs(String basicAuth, int pageIndex, Boolean loggerEnabled) throws Exception {

		MessageFactory messageFactory = MessageFactory.newInstance();
		SOAPMessage soapMessage = messageFactory.createMessage();
		SOAPPart soapPart = soapMessage.getSOAPPart();

		// SOAP Envelope
		SOAPEnvelope envelope = soapPart.getEnvelope();
		envelope.addNamespaceDeclaration("", "http://www.taleo.com/ws/tee800/2009/01");

		// SOAP Body
		SOAPBody soapBody = envelope.getBody();
		SOAPElement findPartialEntities = soapBody.addChildElement("findPartialEntities", "");
		findPartialEntities.addNamespaceDeclaration("", "http://www.taleo.com/ws/tee800/2009/01");
		SOAPElement mappingVersion = findPartialEntities.addChildElement("mappingVersion", "");
		mappingVersion.addTextNode("http://www.taleo.com/ws/tee800/2009/01");

		SOAPElement query = findPartialEntities.addChildElement("query", "");

		SOAPElement quer_query = query.addChildElement("query", "");
		quer_query.setAttribute("alias", "External Recruitment");
		quer_query.setAttribute("projectedClass", "SourcingRequest");

		// Projections
		SOAPElement quer_projections = quer_query.addChildElement("projections", "");
		addElementProjection(quer_projections, "Requisition,ContestNumber");
		addElementProjection(quer_projections, "CloseDate");
		addElementProjection(quer_projections, "OpenDate");
		addElementProjection(quer_projections, "Requisition,JobInformation,Title", "customLocales", "preferredLocale");
		addElementProjection(quer_projections, "Requisition,Department,Name");
		addElementProjection(quer_projections, "Requisition,JobInformation,HireType,Code");
		addElementProjection(quer_projections,
				"Requisition,JobInformation,PrimaryLocation,NetworkLocation,StateLocation,NetworkLocation.Name");
		addElementProjection(quer_projections,
				"Requisition,JobInformation,PrimaryLocation,NetworkLocation,CountryLocation,NetworkLocation.Name");
		addElementProjection(quer_projections,
				"Requisition,JobInformation,PrimaryLocation,NetworkLocation,RegionLocation,NetworkLocation.Name");
		addElementProjection(quer_projections, "Requisition,JobInformation,DescriptionExternalHTML", "customLocales",
				"preferredLocale");
		addElementProjection(quer_projections, "Requisition,Department,Organization,Parent,Parent,BaseComposite.Name");
		addElementProjection(quer_projections, "Requisition,Department,Organization,Parent,Name");
		addElementProjection(quer_projections, "Requisition,Department,Organization,Name");
		addElementProjection(quer_projections,
				"Requisition,Department,DepartmentInformation,ENEL_5fDEP_5fPREV_5fACT,Code");
		addElementProjection(quer_projections,
				"Requisition,Department,DepartmentInformation,ENEL_5fDEP_5fOTH_5fACT_5f1,Code");
		addElementProjection(quer_projections,
				"Requisition,Department,DepartmentInformation,ENEL_5fDEP_5fOTH_5fACT_5f2,Code");
		addElementProjection(quer_projections,
				"Requisition,Department,DepartmentInformation,ENEL_5fDEP_5fOTH_5fACT_5f3,Code");
		addElementProjection(quer_projections,
				"Requisition,Department,DepartmentInformation,ENEL_5fDEP_5fOTH_5fACT_5f4,Code");
		addElementProjection(quer_projections,
				"Requisition,Department,DepartmentInformation,ENEL_5fDEP_5fOTH_5fACT_5f5,Code");
		addElementProjection(quer_projections,
				"Requisition,Department,DepartmentInformation,ENEL_5fDEP_5fCOMPANY,Description");
		addElementProjection(quer_projections,
				"Requisition,Department,DepartmentInformation,ENEL_5fDEP_5fCOMPANY,Code");
		addElementProjection(quer_projections, "Requisition,JobInformation,ENEL_5fREQ_5fTYPE,Code");
		addElementProjection(quer_projections, "Requisition,JobInformation,ENEL_5fREQ_5fTYPE,Description");
		addElementProjection(quer_projections, "Requisition,JobInformation,JobField,Name");
		addElementProjection(quer_projections, "Requisition,JobInformation,JobField,Code");

		// Filterings
		SOAPElement filterings = quer_query.addChildElement("filterings", "");
		addElementFilterIncludedIn(filterings, "Requisition,JobInformation,ENEL_5fREQ_5fTYPE,Code", "3");
		addElementFilterEqual(filterings, "Requisition,MixedPostedJobState", "long", "2");
		addElementFilterEqual(filterings, "JobBoard,Number", "string", "10060");
		addElementFilterEqual(filterings,
				"Requisition,JobInformation,PrimaryLocation,NetworkLocation,CountryLocation,NetworkLocation.Name",
				"string", "Mexico");

		// Sortings
		SOAPElement sortings = quer_query.addChildElement("sortings", "");
		addElementSorting(sortings, "OpenDate", "false");

		// find:ATTRIBUTES
		SOAPElement attributes = findPartialEntities.addChildElement("attributes", "");
		addElementAttribute(attributes, "pagingsize", "100");
		addElementAttribute(attributes, "pageindex", String.valueOf(pageIndex));

		MimeHeaders headers = soapMessage.getMimeHeaders();
		headers.addHeader("SOAPAction", "http://www.taleo.com/ws/tee800/2009/01/find/FindService#findPartialEntities");
		headers.addHeader("Authorization", basicAuth);

		soapMessage.saveChanges();

		/* Print the request message */
		if (loggerEnabled && LOG.isDebugEnabled()) {
			LOG.debug("WS REQUEST:" + soapMessageToString(soapMessage));
		}

		return soapMessage;
	}

	public SOAPMessage requestAllJobs(String basicAuth, int pageIndex, Boolean loggerEnabled) throws Exception {

		MessageFactory messageFactory = MessageFactory.newInstance();
		SOAPMessage soapMessage = messageFactory.createMessage();
		SOAPPart soapPart = soapMessage.getSOAPPart();

		// SOAP Envelope
		SOAPEnvelope envelope = soapPart.getEnvelope();
		envelope.addNamespaceDeclaration("", "http://www.taleo.com/ws/tee800/2009/01");

		// SOAP Body
		SOAPBody soapBody = envelope.getBody();
		SOAPElement findPartialEntities = soapBody.addChildElement("findPartialEntities", "");
		findPartialEntities.addNamespaceDeclaration("", "http://www.taleo.com/ws/tee800/2009/01");
		SOAPElement mappingVersion = findPartialEntities.addChildElement("mappingVersion", "");
		mappingVersion.addTextNode("http://www.taleo.com/ws/tee800/2009/01");

		SOAPElement query = findPartialEntities.addChildElement("query", "");

		SOAPElement quer_query = query.addChildElement("query", "");
		quer_query.setAttribute("alias", "External Recruitment");
		quer_query.setAttribute("projectedClass", "SourcingRequest");

		// Projections
		SOAPElement quer_projections = quer_query.addChildElement("projections", "");
		addElementProjection(quer_projections, "Requisition,ContestNumber");
		addElementProjection(quer_projections, "CloseDate");
		addElementProjection(quer_projections, "OpenDate");
		addElementProjection(quer_projections, "Requisition,JobInformation,Title", "customLocales", "preferredLocale");
		addElementProjection(quer_projections, "Requisition,Department,Name");
		addElementProjection(quer_projections, "Requisition,JobInformation,HireType,Code");
		addElementProjection(quer_projections,
				"Requisition,JobInformation,PrimaryLocation,NetworkLocation,StateLocation,NetworkLocation.Name");
		addElementProjection(quer_projections,
				"Requisition,JobInformation,PrimaryLocation,NetworkLocation,CountryLocation,NetworkLocation.Name");
		addElementProjection(quer_projections,
				"Requisition,JobInformation,PrimaryLocation,NetworkLocation,RegionLocation,NetworkLocation.Name");
		addElementProjection(quer_projections, "Requisition,JobInformation,DescriptionExternalHTML", "customLocales",
				"preferredLocale");
		addElementProjection(quer_projections, "Requisition,Department,Organization,Parent,Parent,BaseComposite.Name");
		addElementProjection(quer_projections, "Requisition,Department,Organization,Parent,Name");
		addElementProjection(quer_projections, "Requisition,Department,Organization,Name");
		addElementProjection(quer_projections,
				"Requisition,Department,DepartmentInformation,ENEL_5fDEP_5fPREV_5fACT,Code");
		addElementProjection(quer_projections,
				"Requisition,Department,DepartmentInformation,ENEL_5fDEP_5fOTH_5fACT_5f1,Code");
		addElementProjection(quer_projections,
				"Requisition,Department,DepartmentInformation,ENEL_5fDEP_5fOTH_5fACT_5f2,Code");
		addElementProjection(quer_projections,
				"Requisition,Department,DepartmentInformation,ENEL_5fDEP_5fOTH_5fACT_5f3,Code");
		addElementProjection(quer_projections,
				"Requisition,Department,DepartmentInformation,ENEL_5fDEP_5fOTH_5fACT_5f4,Code");
		addElementProjection(quer_projections,
				"Requisition,Department,DepartmentInformation,ENEL_5fDEP_5fOTH_5fACT_5f5,Code");
		addElementProjection(quer_projections,
				"Requisition,Department,DepartmentInformation,ENEL_5fDEP_5fCOMPANY,Description");
		addElementProjection(quer_projections,
				"Requisition,Department,DepartmentInformation,ENEL_5fDEP_5fCOMPANY,Code");
		addElementProjection(quer_projections, "Requisition,JobInformation,ENEL_5fREQ_5fTYPE,Code");
		addElementProjection(quer_projections, "Requisition,JobInformation,ENEL_5fREQ_5fTYPE,Description");
		addElementProjection(quer_projections, "Requisition,JobInformation,JobField,Name");
		addElementProjection(quer_projections, "Requisition,JobInformation,JobField,Code");

		// Filterings
		SOAPElement filterings = quer_query.addChildElement("filterings", "");
		addElementFilterIncludedIn(filterings, "Requisition,JobInformation,ENEL_5fREQ_5fTYPE,Code", "3");
		addElementFilterEqual(filterings, "Requisition,MixedPostedJobState", "long", "2");
		addElementFilterEqual(filterings, "JobBoard,Number", "string", "10060");

		// Sortings
		SOAPElement sortings = quer_query.addChildElement("sortings", "");
		addElementSorting(sortings, "OpenDate", "false");

		// find:ATTRIBUTES
		SOAPElement attributes = findPartialEntities.addChildElement("attributes", "");
		addElementAttribute(attributes, "pagingsize", "100");
		addElementAttribute(attributes, "pageindex", String.valueOf(pageIndex));

		MimeHeaders headers = soapMessage.getMimeHeaders();
		headers.addHeader("SOAPAction", "http://www.taleo.com/ws/tee800/2009/01/find/FindService#findPartialEntities");
		headers.addHeader("Authorization", basicAuth);

		soapMessage.saveChanges();

		/* Print the request message */
		if (loggerEnabled && LOG.isDebugEnabled()) {
			LOG.debug("WS REQUEST:" + soapMessageToString(soapMessage));
		}

		return soapMessage;
	}

	public void saveResultInAssets(InputStream in, String path, String mimeType, SlingRepository repo,
			ResourceResolverFactory resourceResolverFactory, Replicator replicator, boolean replicate) {
		try {
			// Use AssetManager to place the file into the AEM DAM
			ResourceResolver resourceResolver = repositoryLogin(resourceResolverFactory, repo);
			Session session = null;
			if (resourceResolver != null) {
				session = resourceResolver.adaptTo(Session.class);
				AssetManager assetMgr = resourceResolver.adaptTo(AssetManager.class);
				ValueFactory factory = session.getValueFactory();
				Binary binary = factory.createBinary(in);
				Asset asset = assetMgr.createOrUpdateAsset(path, binary, mimeType, true);
				if (asset == null) {
					LOG.error("File Importer Job - Error creating file " + path);
				} else {
					if (replicate) {
						ReplicationOptions options = new ReplicationOptions();
						options.setSuppressVersions(true);
						replicator.replicate(session, ReplicationActionType.ACTIVATE, path, options);
					}
				}

			}

			if (null != session && session.isLive() && !session.hasPendingChanges()) {
				session.logout();
			}
		} catch (Exception e) {
			LOG.error("File Importer Job - Error creating file " + path, e);
		}
	}

	private ResourceResolver repositoryLogin(ResourceResolverFactory resolverFactory, SlingRepository repo) {
		ResourceResolver resourceResolver = null;
		try {
			Map<String, Object> param = new HashMap<>();
			param.put(ResourceResolverFactory.SUBSERVICE, EnelConstants.ENEL_MX_SERVICE_USER);
			resourceResolver = resolverFactory.getServiceResourceResolver(param);
		} catch (Exception e) {
			LOG.error("RepositoryLogin Error: ", e);
		}
		return resourceResolver;
	}

	private void addElementProjection(SOAPElement parent, String path) throws SOAPException {
		SOAPElement child = parent.addChildElement("projection", "");
		SOAPElement field = child.addChildElement("field", "");
		field.setAttribute("path", path);
	}

	private void addElementProjection(SOAPElement parent, String path, String localeFiltering, String locales)
			throws SOAPException {
		SOAPElement child = parent.addChildElement("projection", "");
		SOAPElement field = child.addChildElement("field", "");
		field.setAttribute("path", path);
		field.setAttribute("localeFiltering", localeFiltering);
		field.setAttribute("locales", locales);
	}

	private void addElementFilterIncludedIn(SOAPElement parent, String path, String value) throws SOAPException {
		SOAPElement child = parent.addChildElement("filtering", "");
		SOAPElement includedIn = child.addChildElement("includedIn", "");
		SOAPElement field = includedIn.addChildElement("field", "");
		field.setAttribute("path", path);

		SOAPElement list = includedIn.addChildElement("list", "");
		SOAPElement string = list.addChildElement("string", "");
		string.addTextNode(value);

	}

	private void addElementFilterEqual(SOAPElement parent, String path, String type, String value)
			throws SOAPException {
		SOAPElement child = parent.addChildElement("filtering", "");
		SOAPElement equal = child.addChildElement("equal", "");
		SOAPElement field = equal.addChildElement("field", "");
		field.setAttribute("path", path);

		SOAPElement typeElement = equal.addChildElement(type, "");
		typeElement.addTextNode(value);

	}

	private void addElementSorting(SOAPElement parent, String path, String ascending) throws SOAPException {
		SOAPElement sorting = parent.addChildElement("sorting", "");
		sorting.setAttribute("ascending", ascending);
		SOAPElement field = sorting.addChildElement("field", "");
		field.setAttribute("path", path);

	}

	private void addElementAttribute(SOAPElement parent, String key, String value) throws SOAPException {
		SOAPElement attibute = parent.addChildElement("entry", "");
		SOAPElement elementKey = attibute.addChildElement("key", "");
		elementKey.addTextNode(key);
		SOAPElement elementValue = attibute.addChildElement("value", "");
		elementValue.addTextNode(value);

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

	public List<JobOfferBean> getJobOfferBeanFromResponse(List<SOAPMessage> soapResponses, Boolean loggerEnabled,
			SimpleDateFormat dateFormatWs, String taleoJobPath) throws Exception {

		List<JobOfferBean> jobOffersList = new ArrayList<>();
		Set<String> countriesList = new HashSet<String>();
		Set<String> fieldsList = new HashSet<String>();
		if (!soapResponses.isEmpty()) {
			for (SOAPMessage soapResponse : soapResponses) {
				SOAPBody soapBody = soapResponse.getSOAPBody();
				if (soapBody != null) {
					if (soapBody.getElementsByTagName("ns1:findPartialEntitiesResponse") != null) {

						Node findPartialEntitiesResponse = soapBody
								.getElementsByTagName("ns1:findPartialEntitiesResponse").item(0);
						Node entities = findPartialEntitiesResponse.getFirstChild();

						if (entities.getNodeName().equals("root:Entities")) {
							// entitiesList is a list of SourcingRequest
							// NodeList entitiesList = entities.getChildNodes();
							int i = 0;
							// Node entity = entitiesList.item(i) ;
							Node entity = entities.getFirstChild();
							while (entity != null) {
								// entity is a SourcingRequest
								// for each entity we create the corresponding JobOffer object
								JobOfferBean jobOffer = new JobOfferBean();

								NodeList entityChildren = entity.getChildNodes();
								int waa = 0;
								Node entityChild = entityChildren.item(waa);
								while (entityChild != null) {
									if (entityChild.getNodeName().equals("e:OpenDate")) {
										jobOffer.setOpenDate(entityChild.getTextContent());
									}
									if (entityChild.getNodeName().equals("e:Requisition")) {
										NodeList requisitionChildren = entityChild.getChildNodes();
										int wx = 0;
										Node requisitionChild = requisitionChildren.item(wx);
										while (requisitionChild != null) {
											if (requisitionChild.getNodeName().equals("e:Requisition")) {
												NodeList requisitionChildChildren = requisitionChild.getChildNodes();
												int z = 0;
												Node requisitionChildChild = requisitionChildChildren.item(z);
												while (requisitionChildChild != null) {
													if (requisitionChildChild.getNodeName().equals("e:ContestNumber")) {
														jobOffer.setContestNumber(
																requisitionChildChild.getTextContent());
													} else if (requisitionChildChild.getNodeName()
															.equals("e:Department")) {

														NodeList deparetmentChilds = requisitionChildChild
																.getChildNodes();
														int y = 0;
														Node deparetmentChild = deparetmentChilds.item(y);
														while (deparetmentChild != null) {
															if (deparetmentChild.getNodeName().equals("e:Department")) {

																NodeList deparetmentChildChilds = deparetmentChild
																		.getChildNodes();
																int x = 0;
																Node deparetmentChildChild = deparetmentChildChilds
																		.item(x);
																while (deparetmentChildChild != null) {
																	if (deparetmentChildChild.getNodeName()
																			.equals("e:Name")) {

																		NodeList eNameChilds = deparetmentChildChild
																				.getChildNodes();
																		int w = 0;
																		Node eNameChild = eNameChilds.item(w);
																		while (eNameChild != null) {
																			if (eNameChild.getNodeName()
																					.equals("e:value")) {
																				jobOffer.setDeparmentName(
																						eNameChild.getTextContent());
																			}
																			w++;
																			eNameChild = eNameChilds.item(w);
																		}
																	} else if (deparetmentChildChild.getNodeName()
																			.equals("e:DepartmentInformation")) {

																		NodeList depInfoChilds = deparetmentChildChild
																				.getChildNodes();
																		int a = 0;
																		Node depInfoChild = depInfoChilds.item(a);
																		while (depInfoChild != null) {
																			if (depInfoChild.getNodeName().equals(
																					"e:DepartmentInformation")) {
																				NodeList udfss = depInfoChild
																						.getChildNodes();
																				int b = 0;
																				Node udf = udfss.item(b);
																				while (udf != null) {
																					if (udf.getNodeName()
																							.equals("e:UDFs")) {

																						NodeList udfchilds = udf
																								.getChildNodes();
																						int c = 0;
																						Node udfchild = udfchilds
																								.item(c);
																						while (udfchild != null) {
																							String eUDFName = "";
																							if (udfchild.getAttributes()
																									.getLength() > 0) {
																								eUDFName = udfchild
																										.getAttributes()
																										.item(udfchild
																												.getAttributes()
																												.getLength()
																												- 1)
																										.getNodeValue();
																							}

																							if (udfchild.getNodeName()
																									.equals("e:UDF")) {

																								NodeList udfchildchilds = udfchild
																										.getChildNodes();
																								int d = 0;
																								Node udfchildchild = udfchildchilds
																										.item(d);
																								while (udfchildchild != null) {
																									if (udfchildchild
																											.getNodeName()
																											.equals("e:UDSElement")) {

																										NodeList usdchilds = udfchildchild
																												.getChildNodes();
																										int e = 0;
																										Node usdchild = usdchilds
																												.item(e);
																										while (usdchild != null) {

																											if (usdchild
																													.getNodeName()
																													.equals("e:Description")) {

																												NodeList descriptionchilds = usdchild
																														.getChildNodes();
																												int f = 0;
																												Node descriptionchild = descriptionchilds
																														.item(f);
																												while (descriptionchild != null) {
																													if (descriptionchild
																															.getNodeName()
																															.equals("e:value")) {
																														String department = descriptionchild
																																.getTextContent();
																														jobOffer.setDepartmentDescription(
																																department);
																														if (department
																																.contains(
																																		"Endesa")
																																|| department
																																		.contains(
																																				"ENDESA")) {
																															jobOffer.setColor(
																																	"blu");
																														} else if (department
																																.contains(
																																		"EGP")
																																|| department
																																		.contains(
																																				"ENEL GREEN POWER")
																																|| department
																																		.contains(
																																				"Enel Green Power")) {
																															jobOffer.setColor(
																																	"green");
																														} else {
																															jobOffer.setColor(
																																	"red");
																														}
																													}
																													f++;
																													descriptionchild = descriptionchilds
																															.item(f);
																												}
																											}
																											// get new
																											// fields
																											String udfValue = "";
																											if (usdchild
																													.getNodeName()
																													.equals("e:Code")
																													&& usdchild
																															.getFirstChild() != null) {
																												Node usdChildChild = usdchild
																														.getFirstChild();
																												if (usdChildChild
																														.getNodeValue() != null) {
																													udfValue = usdChildChild
																															.getNodeValue()
																															.toString();
																												}
																											}
																											if (eUDFName
																													.equals("ENEL_5fDEP_5fPREV_5fACT")) {
																												jobOffer.setENEL_5fDEP_5fPREV_5fACT(
																														udfValue);
																											} else if (eUDFName
																													.equals("ENEL_5fDEP_5fOTH_5fACT_5f1")) {
																												jobOffer.setENEL_5fDEP_5fOTH_5fACT_5f1(
																														udfValue);
																											} else if (eUDFName
																													.equals("ENEL_5fDEP_5fOTH_5fACT_5f2")) {
																												jobOffer.setENEL_5fDEP_5fOTH_5fACT_5f2(
																														udfValue);
																											} else if (eUDFName
																													.equals("ENEL_5fDEP_5fOTH_5fACT_5f3")) {
																												jobOffer.setENEL_5fDEP_5fOTH_5fACT_5f3(
																														udfValue);
																											} else if (eUDFName
																													.equals("ENEL_5fDEP_5fOTH_5fACT_5f4")) {
																												jobOffer.setENEL_5fDEP_5fOTH_5fACT_5f4(
																														udfValue);
																											} else if (eUDFName
																													.equals("ENEL_5fDEP_5fOTH_5fACT_5f5")) {
																												jobOffer.setENEL_5fDEP_5fOTH_5fACT_5f5(
																														udfValue);
																											}
																											e++;
																											usdchild = usdchilds
																													.item(e);
																										}
																									}
																									d++;
																									udfchildchild = udfchildchilds
																											.item(d);
																								}
																							}
																							c++;
																							udfchild = udfchilds
																									.item(c);
																						}
																					}
																					b++;
																					udf = udfss.item(b);
																				}
																			}
																			a++;
																			depInfoChild = depInfoChilds.item(a);
																		}
																	} else if (deparetmentChildChild.getNodeName()
																			.equals("e:Location")) {
																		NodeList locations = deparetmentChildChild
																				.getChildNodes();
																		int f = 0;
																		Node location = locations.item(f);
																		while (location != null) {
																			if (location.getNodeName()
																					.equals("e:Location")) {

																				NodeList locationchilds = location
																						.getChildNodes();
																				int g = 0;
																				Node locationchild = locationchilds
																						.item(g);
																				while (locationchild != null) {
																					if (locationchild.getNodeName()
																							.equals("e:Name")) {

																						NodeList enamechilds = locationchild
																								.getChildNodes();
																						int h = 0;
																						Node enamechild = enamechilds
																								.item(h);
																						while (enamechild != null) {
																							if (enamechild.getNodeName()
																									.equals("e:value")) {
																								String country = enamechild
																										.getTextContent();
																								jobOffer.setCountry(
																										country);
																								countriesList
																										.add(country);
																							}
																							h++;
																							enamechild = enamechilds
																									.item(h);
																						}
																					}
																					g++;
																					locationchild = locationchilds
																							.item(g);
																				}
																			}
																			f++;
																			location = locations.item(f);
																		}
																	}

																	x++;
																	deparetmentChildChild = deparetmentChildChilds
																			.item(x);
																}
															}

															y++;
															deparetmentChild = deparetmentChilds.item(y);
														}
													} else if (requisitionChildChild.getNodeName()
															.equals("e:JobInformation")) {

														NodeList jobinfochilds = requisitionChildChild.getChildNodes();
														int h = 0;
														Node jobinfochild = jobinfochilds.item(h);
														while (jobinfochild != null) {
															if (jobinfochild.getNodeName().equals("e:JobInformation")) {

																NodeList jobinfochildchilds = jobinfochild
																		.getChildNodes();
																int l = 0;
																Node jobinfochildchild = jobinfochildchilds.item(l);
																while (jobinfochildchild != null) {
																	if (jobinfochildchild.getNodeName()
																			.equals("e:DescriptionExternalHTML")) {

																		NodeList descExtchilds = jobinfochildchild
																				.getChildNodes();
																		int m = 0;
																		Node descExtchild = descExtchilds.item(m);
																		boolean descriptionSaved = false;
																		while (descExtchild != null) {
																			if (descExtchild.getNodeName()
																					.equals("e:value")
																					&& !StringUtils.isBlank(descExtchild
																							.getTextContent())) {
																				Node localeAttribute = descExtchild
																						.getAttributes()
																						.getNamedItem("locale");
																				if (localeAttribute != null
																						&& "en".equalsIgnoreCase(
																								localeAttribute
																										.getTextContent())) {

																					String description = EnelUtils
																							.stripHTML(descExtchild
																									.getTextContent());
																					description = StringEscapeUtils
																							.unescapeHtml(description);
																					jobOffer.setJobDescription(
																							description);

																					descriptionSaved = true;
																					break;
																				}
																			}
																			m++;
																			descExtchild = descExtchilds.item(m);
																		}

																		if (!descriptionSaved) {
																			descExtchild = descExtchilds.item(0);
																			if (descExtchild.getNodeName()
																					.equals("e:value")
																					&& !StringUtils.isBlank(descExtchild
																							.getTextContent())) {
																				String description = EnelUtils
																						.stripHTML(descExtchild
																								.getTextContent());
																				description = StringEscapeUtils
																						.unescapeHtml(description);
																				jobOffer.setJobDescription(description);
																			}
																		}

																	} else if (jobinfochildchild.getNodeName()
																			.equals("e:Title")) {
																		NodeList eTitlechilds = jobinfochildchild
																				.getChildNodes();
																		int n = 0;
																		Node eTitlechild = eTitlechilds.item(n);
																		boolean titleSaved = false;
																		while (eTitlechild != null) {
																			if (eTitlechild.getNodeName()
																					.equals("e:value")) {
																				Node localeAttribute = eTitlechild
																						.getAttributes()
																						.getNamedItem("locale");
																				if (localeAttribute != null
																						&& "en".equalsIgnoreCase(
																								localeAttribute
																										.getTextContent())) {
																					jobOffer.setJobTitle(eTitlechild
																							.getTextContent());
																					jobOffer.setJobTitleLocale(
																							localeAttribute != null
																									? localeAttribute
																											.getTextContent()
																									: "");
																					titleSaved = true;
																					break;
																				}
																			}
																			n++;
																			eTitlechild = eTitlechilds.item(n);
																		}

																		if (!titleSaved) {
																			eTitlechild = eTitlechilds.item(0);
																			if (eTitlechild.getNodeName()
																					.equals("e:value")) {
																				jobOffer.setJobTitle(
																						eTitlechild.getTextContent());
																				Node localeAttribute = eTitlechild
																						.getAttributes()
																						.getNamedItem("locale");
																				jobOffer.setJobTitleLocale(
																						localeAttribute != null
																								? localeAttribute
																										.getTextContent()
																								: "");
																			}
																		}

																	} else if (jobinfochildchild.getNodeName()
																			.equals("e:PrimaryLocation")) {
																		Node firstChild = jobinfochildchild
																				.getFirstChild();
																		while (firstChild.getFirstChild() != null
																				&& !firstChild.getFirstChild()
																						.getNodeName()
																						.equals("e:CountryLocation")
																				&& !firstChild.getFirstChild()
																						.getNodeName()
																						.equals("e:RegionLocation")
																				&& !firstChild.getFirstChild()
																						.getNodeName()
																						.equals("e:StateLocation")) {
																			firstChild = firstChild.getFirstChild();
																		}
																		if (firstChild.getNodeName()
																				.equals("e:NetworkLocation")) {
																			NodeList descLocationchilds = firstChild
																					.getChildNodes();
																			int j = 0;
																			if (descLocationchilds.getLength() > 0) {
																				Node descLocationchild = descLocationchilds
																						.item(j);
																				while (descLocationchild != null) {
																					if (descLocationchild.getNodeName()
																							.equals("e:CountryLocation")
																							|| descLocationchild
																									.getNodeName()
																									.equals("e:RegionLocation")
																							|| descLocationchild
																									.getNodeName()
																									.equals("e:StateLocation")) {
																						Node finalLocationchild = descLocationchild
																								.getFirstChild();
																						while (finalLocationchild != null
																								&& !finalLocationchild
																										.getNodeName()
																										.equals("e:value")) {
																							finalLocationchild = finalLocationchild
																									.getFirstChild();
																						}
																						if (finalLocationchild != null
																								&& !StringUtils.isBlank(
																										finalLocationchild
																												.getTextContent())) {
																							String value = finalLocationchild
																									.getTextContent();

																							if (descLocationchild
																									.getNodeName()
																									.equals("e:StateLocation")) {
																								jobOffer.setRegion(
																										value);
																							}
																							if (descLocationchild
																									.getNodeName()
																									.equals("e:RegionLocation")) {
																								jobOffer.setCity(value);
																							}
																							if (descLocationchild
																									.getNodeName()
																									.equals("e:CountryLocation")) {
																								jobOffer.setCountry(
																										value);
																								countriesList
																										.add(value);
																							}

																						}
																					}
																					j++;
																					descLocationchild = descLocationchilds
																							.item(j);
																				}
																			}
																		}
																	} else if (jobinfochildchild.getNodeName()
																			.equals("e:JobField")) {

																		NodeList eTitlechilds = jobinfochildchild
																				.getChildNodes();
																		if (eTitlechilds != null
																				&& eTitlechilds.getLength() > 0) {

																			for (int _i = 0; _i < eTitlechilds
																					.getLength(); _i++) {
																				Node nodeItem = eTitlechilds.item(_i);
																				if (nodeItem.hasChildNodes()) {
																					NodeList eJobsChildsNodes = nodeItem
																							.getChildNodes();
																					boolean fieldSet = false;
																					for (int _z = 0; _z < eJobsChildsNodes
																							.getLength(); _z++) {
																						Node eJobsChildsNodesChild = eJobsChildsNodes
																								.item(_z);
																						String codeValue = eJobsChildsNodesChild
																								.getTextContent();
																						if (fieldSet == false) {
																							String fieldValue = getJobOfferTextByCode(
																									codeValue);
																							jobOffer.setField(
																									fieldValue);
																							fieldsList.add(fieldValue);
																							fieldSet = true;
																						} else {
																							break;
																						}
																					}
																				}
																			}
																		}
																	} // end e:JobField"

																	l++;
																	jobinfochildchild = jobinfochildchilds.item(l);
																}
															}
															h++;
															jobinfochild = jobinfochilds.item(h);
														}
													} else if (requisitionChildChild.getNodeName()
															.equals("e:RequisitionEvent")) {
														NodeList eventDatechilds = requisitionChildChild
																.getChildNodes();
														int h = 0;
														Node eventDateChild = eventDatechilds.item(h);
														Date eventDate = null;

														while (eventDateChild != null) {
															Node child = eventDateChild.getFirstChild();

															if (StringUtils.isNotBlank(child.getTextContent())) {
																try {
																	Date currentDate = dateFormatWs
																			.parse(child.getTextContent());
																	if (eventDate == null
																			|| currentDate.after(eventDate)) {
																		eventDate = currentDate;
																	}
																} catch (Exception e) {
																	LOG.warn("Event date format not valid: "
																			+ child.getTextContent());
																}
															}

															h++;
															eventDateChild = eventDatechilds.item(h);

														}

														if (eventDate != null) {
															jobOffer.setDatetime(eventDate.getTime());
														}
													}
													z++;
													requisitionChildChild = requisitionChildChildren.item(z);
												}
											}
											wx++;
											requisitionChild = requisitionChildren.item(wx);
										}
									}
									waa++;
									entityChild = entityChildren.item(waa);
								}
								try {
									jobOffer.setPagePath(MessageFormat.format(taleoJobPath, jobOffer.getContestNumber(),
											jobOffer.getJobTitleLocale()));
								} catch (Exception e) {
									LOG.error("invalid taleoJobPath", e);
								}
								jobOffersList.add(i, jobOffer);
								i++;
								// entity = entitiesList.item(i) ;
								entity = entity.getNextSibling();
							}

						}

						Collections.sort(jobOffersList);

					} else {
						if (loggerEnabled && LOG.isDebugEnabled()) {
							LOG.debug("getElementsByTagName(\"ns1:findPartialEntitiesResponse\") is null !!!");
						}
					}
				} else {
					if (loggerEnabled && LOG.isDebugEnabled()) {
						LOG.debug("SoapResponse is null !!!");
					}
				}
			}

		} else {
			LOG.warn("transformWebServiceResponseToJson soapResponses is empty");
		}

		return jobOffersList;
	}

	public ResourceResolver getResourceResolver(Session session, ResourceResolverFactory resourceResolverFactory)
			throws LoginException {
		Map<String, Object> authInfo = new HashMap<>();
		authInfo.put(JcrResourceConstants.AUTHENTICATION_INFO_SESSION, session);
		return resourceResolverFactory.getResourceResolver(authInfo);
	}

	private String getJobOfferTextByCode(String code) {
		String text = "";

		switch (code.trim().toUpperCase()) {
		case "PAAFC":
			text = "Administration, Finance and Control";
			break;
		case "PAAUD":
			text = "Audit, Quality and Processes";
			break;
		case "PACOM":
			text = "Marketing and Communications";
			break;
		case "PAHRO":
			text = "Human Resources and Organization";
			break;
		case "PAANA":
			text = "Analytics";
			break;
		case "PALCA":
			text = "Legal and Corporate Affairs";
			break;
		case "PAHSE":
			text = "Health, Safety and Environment";
			break;
		case "PASUS":
			text = "Sustainability and Innovation";
			break;
		case "PAIAF":
			text = "Regulatory and Institutional Affairs";
			break;
		case "PASER":
			text = "Services and Security";
			break;
		case "PADSO":
			text = "Digital Solutions";
			break;
		case "PASBD":
			text = "Sales and Business Development";
			break;
		case "PAI&N":
			text = "Infrastructure and Networks";
			break;
		case "PAGEN":
			text = "Generation and Industrial Engineering";
			break;
		case "PAEMA":
			text = "Energy Management and Trading";
			break;
		case "PAOTH":
			text = "Other roles";
			break;
		case "PABOO":
			text = "Back Office Operations";
			break;
		case "PAPMA":
			text = "Project Management";
			break;
		default:
			text = "Other roles";
			break;
		}

		return text;
	}

	private boolean isEnabledEgpOffer(String egpField) {
		if (StringUtils.isNotBlank(egpField) && ("30_00000077".equals(egpField) || "30_00000076".equals(egpField)
				|| "30_00000028".equals(egpField) || "30_00000078".equals(egpField) || "30_00000203".equals(egpField)
				|| "30_00000226".equals(egpField) || "30_00000227".equals(egpField) || "30_00000228".equals(egpField)
				|| "30_00000079".equals(egpField) || "30_00000229".equals(egpField) || "30_00000230".equals(egpField)
				|| "30_00000231".equals(egpField) || "30_00000232".equals(egpField) || "30_00000233".equals(egpField)
				|| "30_00000101".equals(egpField) || "30_00000276".equals(egpField) || "30_00000277".equals(egpField)
				|| "30_00000502".equals(egpField) || "30_00000503".equals(egpField) || "30_00000504".equals(egpField)
				|| "30_00000505".equals(egpField) || "30_00000506".equals(egpField) || "30_00000507".equals(egpField)
				|| "30_00000508".equals(egpField) || "30_00000509".equals(egpField)
				|| "30_00000526".equals(egpField))) {
			return true;
		}
		return false;
	}

}