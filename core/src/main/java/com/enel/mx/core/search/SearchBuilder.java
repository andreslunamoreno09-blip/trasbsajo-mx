package com.enel.mx.core.search;

import java.util.HashMap;
import java.util.Map;

import javax.jcr.Session;

import org.apache.commons.lang3.StringUtils;
import org.apache.sling.api.resource.ResourceResolver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.day.cq.search.PredicateConverter;
import com.day.cq.search.PredicateGroup;
import com.day.cq.search.Query;
import com.day.cq.search.QueryBuilder;
import com.day.cq.search.eval.FulltextPredicateEvaluator;
import com.day.cq.search.eval.PathPredicateEvaluator;
import com.day.cq.search.eval.TypePredicateEvaluator;
import com.day.cq.search.result.SearchResult;

public class SearchBuilder {

	/** Logger Instantiation. */
	private static final Logger LOGGER = LoggerFactory.getLogger(SearchBuilder.class);

	/** Map of QueryBuilder Predicates */
	private Map<String, Object> predicatesMap;

	/** Resource Resolver object */
	private ResourceResolver resourceResolver;

	/**
	 * Constructor method
	 * 
	 * @param resolver the resourceResolver
	 */
	public SearchBuilder(ResourceResolver resolver) {
		this.resourceResolver = resolver;
		this.predicatesMap = new HashMap<>();
	}

	public SearchBuilder path(String path) {
		if (StringUtils.isNotEmpty(path)) {
			predicatesMap.put(PathPredicateEvaluator.PATH, path);
		}
		return this;
	}

	public SearchBuilder type(String type) {
		if (StringUtils.isNotEmpty(type)) {
			predicatesMap.put(TypePredicateEvaluator.TYPE, type);
		}
		return this;
	}

	public SearchBuilder fulltext(String fulltext) {
		if (StringUtils.isNotEmpty(fulltext)) {
			predicatesMap.put(FulltextPredicateEvaluator.FULLTEXT, fulltext);
		}
		return this;
	}

	public SearchBuilder offset(String offset) {
		if (StringUtils.isNotEmpty(offset)) {
			predicatesMap.put("p.offset", offset);
		}
		return this;
	}

	public SearchBuilder limit(String limit) {
		try {
			if (StringUtils.isNotEmpty(limit) && Integer.parseInt(limit) > 0) {
				predicatesMap.put("p.limit", limit);
			} else {
				predicatesMap.put("p.limit", "-1");
			}
		} catch (Exception e) {
			LOGGER.error(limit);
		}

		return this;
	}

	public SearchBuilder tag(String tag, String lang) {
		if (StringUtils.isNotEmpty(tag)) {
			predicatesMap.put("tagid.property","jcr:content/cq:tags");
			predicatesMap.put("tagid","blog:"+lang+"/"+tag);
		}
		return this;
	}

	public SearchBuilder orderby(String orderby) {
		if (StringUtils.isNotEmpty(orderby)) {
			predicatesMap.put("orderby","@jcr:content/cq:lastModified");
			predicatesMap.put("orderby.sort",orderby);
		}
		else{
			predicatesMap.put("orderby","@jcr:content/cq:lastModified");
			predicatesMap.put("orderby.sort","desc");
		}
		return this;
	}

	public SearchBuilder excludeRedirectPages() {
			predicatesMap.put("2_property","@jcr:content/cq:redirectTarget");
			predicatesMap.put("2_property.operation","not");
		return this;
	}

	public SearchBuilder controlBlogPageCategory(String operation) {
		predicatesMap.put("1_property","@jcr:content/category");
		predicatesMap.put("1_property.operation",operation);
		return this;
	}

	public SearchResult build() {
		SearchResult result = null;
		try {
			PredicateGroup predicates = PredicateConverter.createPredicates(predicatesMap);
			QueryBuilder queryBuilder = resourceResolver.adaptTo(QueryBuilder.class);
			if (queryBuilder != null) {
				Query query = queryBuilder.createQuery(predicates, resourceResolver.adaptTo(Session.class));
				result = query.getResult();
			}
		} catch (Exception e) {
			LOGGER.error("Erro on Query build method: ", e);
		}

		return result;
	}

}
