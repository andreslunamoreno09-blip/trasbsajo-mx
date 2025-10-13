package com.enel.mx.core.servlets;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Optional;

import javax.servlet.Servlet;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.lang3.StringUtils;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.scripting.SlingBindings;
import org.apache.sling.api.servlets.SlingSafeMethodsServlet;
import org.apache.sling.models.factory.ModelFactory;
import org.apache.sling.scripting.core.ScriptHelper;
import org.osgi.framework.BundleContext;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

import com.day.cq.search.QueryBuilder;
import com.day.cq.wcm.api.LanguageManager;
import com.day.cq.wcm.api.Page;
import com.day.cq.wcm.api.PageManager;
import com.enel.mx.core.models.SearchResultModel;
import com.fasterxml.jackson.databind.ObjectMapper;

@Component(service = Servlet.class, property = { "sling.servlet.selectors=" + SearchServlet.DEFAULT_SELECTOR,
		"sling.servlet.resourceTypes=" + SearchServlet.DEFAULT_RESOURCETYPE, "sling.servlet.extensions=json",
		"sling.servlet.methods=GET" })
public class SearchServlet extends SlingSafeMethodsServlet {

	private static final long serialVersionUID = 1L;

	protected static final String DEFAULT_RESOURCETYPE = "enel-mx/components/searchresult";
	protected static final String DEFAULT_SELECTOR = "search";

	protected static final String PARAM_FULLTEXT = "fulltext";
	protected static final String PARAM_LIMIT = "limit";

	protected static final String PARAM_RESULTS_OFFSET = "offset";

	/**
	 * Query builder service.
	 */
	@Reference
	private transient QueryBuilder queryBuilder;

	/**
	 * Language manager service.
	 */
	@Reference
	private transient LanguageManager languageManager;

	/**
	 * Model factory service.
	 */
	@Reference
	private transient ModelFactory modelFactory;

	/**
	 * Model factory service.
	 */
	@Reference
	private transient com.enel.mx.core.search.Search search;

	/**
	 * Bundle context.
	 */
	private BundleContext bundleContext;

	/**
	 * Activate the service.
	 *
	 * @param bundleContext The bundle context.
	 */
	@Activate
	protected void activate(final BundleContext bundleContext) {
		this.bundleContext = bundleContext;
	}

	@Override
	protected void doGet(final SlingHttpServletRequest request, final SlingHttpServletResponse response)
			throws ServletException, IOException {
		Page currentPage = Optional.ofNullable(request.getResourceResolver().adaptTo(PageManager.class))
				.map(pm -> pm.getContainingPage(request.getResource())).orElse(null);
		if (currentPage != null) {
			SlingBindings bindings = new SlingBindings();
			bindings.setSling(new ScriptHelper(bundleContext, null, request, response));
			request.setAttribute(SlingBindings.class.getName(), bindings);
			SearchResultModel searchComponent = request.getResource().adaptTo(SearchResultModel.class);
			try {
				String fulltext = request.getParameter(PARAM_FULLTEXT);
				String limit = request.getParameter(PARAM_LIMIT);

				if (StringUtils.isEmpty(limit)) {
					limit = searchComponent.getNumberOfResults();

				}
				String offset = request.getParameter(PARAM_RESULTS_OFFSET);

				Map<String, Object> results = search.findPagesWithDescription(request.getResourceResolver(),
						searchComponent.getRootPath(), fulltext, limit, offset);
				response.setContentType("application/json");
				response.setCharacterEncoding(StandardCharsets.UTF_8.name());
				new ObjectMapper().writeValue(response.getWriter(), results);
			} catch (NumberFormatException e) {
				response.sendError(HttpServletResponse.SC_BAD_REQUEST);
			}
		} else {
			response.sendError(HttpServletResponse.SC_NOT_FOUND);
		}
	}
}
