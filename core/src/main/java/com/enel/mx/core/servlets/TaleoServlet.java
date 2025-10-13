package com.enel.mx.core.servlets;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Dictionary;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import javax.servlet.Servlet;
import javax.servlet.ServletException;

import org.apache.commons.collections4.map.HashedMap;
import org.apache.commons.lang3.StringUtils;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.servlets.HttpConstants;
import org.apache.sling.api.servlets.SlingSafeMethodsServlet;
import org.apache.sling.servlets.annotations.SlingServletResourceTypes;
import org.osgi.service.cm.Configuration;
import org.osgi.service.cm.ConfigurationAdmin;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.component.propertytypes.ServiceDescription;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.day.cq.dam.api.Asset;
import com.enel.mx.core.beans.JobOfferBean;
import com.enel.mx.core.schedulers.TaleoJob;
import com.enel.mx.core.services.TaleoIntegrationService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

@Component(service = { Servlet.class })
@SlingServletResourceTypes(resourceTypes = "enel-mx/components/page", methods = HttpConstants.METHOD_GET, selectors = TaleoServlet.SELECTOR, extensions = "json")
@ServiceDescription("Taleo Jobs Servlet")
public class TaleoServlet extends SlingSafeMethodsServlet {

	private static final long serialVersionUID = 1L;
	private static final Logger LOG = LoggerFactory.getLogger(TaleoServlet.class);

	protected static final String SELECTOR = "jobOffer";
	private static final String COUNTRIES_PARAM = "country";
	private static final String FIELD_PARAM = "field";
	private static final String LIMIT_PARAM = "limit";
	private static final String OFFSET_PARAM = "offset";

	private String commonDamPath = "";

	@Reference
	private ConfigurationAdmin configAdmin;

	@Reference
	private TaleoIntegrationService service;

	private ResourceResolver resourceResolver;

	protected void setup() throws IOException {
		Configuration config = configAdmin.getConfiguration(TaleoJob.class.getCanonicalName());
		Dictionary<String, Object> props = config.getProperties();
		commonDamPath = props.get("getDamAssetPath").toString();
	}

	@Override
	protected void doGet(final SlingHttpServletRequest request, final SlingHttpServletResponse response)
			throws ServletException, IOException {
		setup();

		resourceResolver = request.getResourceResolver();

		// Parametros do
		String country = request.getParameter(COUNTRIES_PARAM);
		String field = request.getParameter(FIELD_PARAM);
		String limit = request.getParameter(LIMIT_PARAM);
		String offset = request.getParameter(OFFSET_PARAM);

		Asset jsonFile = null;
		try {
			jsonFile = resourceResolver.getResource(commonDamPath).adaptTo(Asset.class);
		} catch (Exception e) {
		}

		ObjectMapper mapper = new ObjectMapper();
		if (jsonFile != null) {
			List<JobOfferBean> jobsOffers = mapper.readValue(jsonFile.getOriginal().getStream(),
					new TypeReference<List<JobOfferBean>>() {
					});

			response.setContentType("application/json");
			response.setCharacterEncoding(StandardCharsets.UTF_8.name());
			Map<String, Object> resultJson = new HashedMap<String, Object>();
			resultJson.put("countries", getCountries(jobsOffers));
			resultJson.put("fields", getFields(jobsOffers));

			if (StringUtils.isNotBlank(country)) {
				jobsOffers = getByCountry(jobsOffers, country);
			}

			if (StringUtils.isNotBlank(field)) {
				jobsOffers = getByField(jobsOffers, field);
			}

			resultJson.put("count", jobsOffers.size());

			if (StringUtils.isNotBlank(offset)) {
				try {
					int offsetInt = Integer.parseInt(offset);
					jobsOffers = jobsOffers.subList(offsetInt, jobsOffers.size());
				} catch (Exception e) {
					LOG.error("Invalid offset param", e);
				}
			}

			if (StringUtils.isNotBlank(limit)) {
				try {
					int limitInt = Integer.parseInt(limit);
					resultJson.put("pages", Math.round(((double)jobsOffers.size() / limitInt)));
					jobsOffers = jobsOffers.stream().limit(limitInt).collect(Collectors.toList());
				} catch (Exception e) {
					LOG.error("Invalid limit param", e);
				}
			}
			resultJson.put("items", jobsOffers);
			mapper.writeValue(response.getWriter(), resultJson);
		}
	}

	private Set<String> getCountries(List<JobOfferBean> jobOfferBeans) {
		return jobOfferBeans.stream().map(job -> job.getCountry()).sorted((a, b) -> a.compareToIgnoreCase(b))
				.collect(Collectors.toSet());
	}

	private List<JobOfferBean> getByCountry(List<JobOfferBean> jobOfferBeans, String country) {
		return jobOfferBeans.stream().filter(job -> country.equals(job.getCountry())).collect(Collectors.toList());
	}

	private Set<String> getFields(List<JobOfferBean> jobOfferBeans) {
		return jobOfferBeans.stream().map(job -> job.getField()).sorted((a, b) -> a.compareToIgnoreCase(b))
				.collect(Collectors.toSet());
	}

	private List<JobOfferBean> getByField(List<JobOfferBean> jobOfferBeans, String field) {
		return jobOfferBeans.stream().filter(job -> field.equals(job.getField())).collect(Collectors.toList());
	}
}
