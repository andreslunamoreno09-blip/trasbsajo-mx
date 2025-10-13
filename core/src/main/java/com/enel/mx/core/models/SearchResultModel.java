
package com.enel.mx.core.models;

import javax.inject.Inject;

import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Model;

@Model(adaptables = Resource.class, defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL)
public class SearchResultModel {

	@Inject
	private String rootPath;

	@Inject
	private String numberOfResults;

	public String getNumberOfResults() {
		return numberOfResults;
	}

	public String getRootPath() {
		return rootPath;
	}
}
