package com.enel.mx.core.search;

import java.util.Map;

import org.apache.sling.api.resource.ResourceResolver;

public interface Search {

	public Map<String, Object> findPages(ResourceResolver resourceResolver, String path, String fulltext, String limit,
			String offset);

	public Map<String, Object> findPagesWithDescription(ResourceResolver resourceResolver, String path, String fulltext,
			String limit, String offset);

	public Map<String, Object> findPagesWithDescriptionTaggedSorted(ResourceResolver resourceResolver, String path, String fulltext,
														String limit, String offset, String orderby, String tag, String lang);


}
