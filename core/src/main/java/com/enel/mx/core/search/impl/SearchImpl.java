package com.enel.mx.core.search.impl;

import java.util.*;

import javax.jcr.RepositoryException;
import javax.jcr.Session;

import com.day.cq.tagging.JcrTagManagerFactory;
import com.day.cq.tagging.Tag;
import com.day.cq.tagging.TagManager;
import com.enel.mx.core.search.SearchTags;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.osgi.service.component.annotations.Component;

import com.day.cq.search.result.Hit;
import com.day.cq.search.result.SearchResult;
import com.day.cq.wcm.api.NameConstants;
import com.day.cq.wcm.api.Page;
import com.enel.mx.core.search.Search;
import com.enel.mx.core.search.SearchBuilder;
import com.enel.mx.core.search.SearchResultBean;
import org.osgi.service.component.annotations.Reference;

@Component(service = { Search.class })
public class SearchImpl implements Search {

	@Reference
	JcrTagManagerFactory jcrTagManagerFactory;

	@Override
	public Map<String, Object> findPages(ResourceResolver resourceResolver, String path, String fulltext, String limit,
										 String offset) {
		SearchBuilder builder = new SearchBuilder(resourceResolver);
		SearchResult searchResult = builder.path(path).type(NameConstants.NT_PAGE).fulltext(fulltext).offset(offset)
				.limit(limit).build();
		Map<String, Object> result = new HashMap<>();
		result.put("data", transform(searchResult.getResources()));
		result.put("total", searchResult.getTotalMatches());
		return result;

	}

	@Override
	public Map<String, Object> findPagesWithDescription(ResourceResolver resourceResolver, String path, String fulltext,
														String limit, String offset) {
		SearchBuilder builder = new SearchBuilder(resourceResolver);
		SearchResult searchResult = builder.path(path).type(NameConstants.NT_PAGE).fulltext(fulltext).offset(offset)
				.limit(limit).build();
		List<SearchResultBean> results = new ArrayList<>();
		for (Hit hit : searchResult.getHits()) {
			try {
				String excerpt = hit.getExcerpt();
				Resource resource = hit.getResource();
				Page page = resource.adaptTo(Page.class);
				SearchResultBean searchResultBean = new SearchResultBean();
				searchResultBean.setPath(page.getPath());
				searchResultBean.setDate(page.getLastModified());
				searchResultBean.setTitle(page.getTitle());
				searchResultBean.setThumb(page.getProperties().get("image/fileReference", String.class));
				searchResultBean.setDescription(excerpt);
				results.add(searchResultBean);
			} catch (RepositoryException e) {
				e.printStackTrace();
			}
		}
		Map<String, Object> result = new HashMap<>();
		result.put("data", results);
		result.put("total", searchResult.getTotalMatches());

		return result;

	}

	@Override
	public Map<String, Object> findPagesWithDescriptionTaggedSorted(ResourceResolver resourceResolver, String path, String fulltext,
																	String limit, String offset, String orderby, String tag, String lang) {
		SearchBuilder builder = new SearchBuilder(resourceResolver);
		SearchBuilder builderPageTags = new SearchBuilder(resourceResolver);
		SearchResult searchResultPAgesCategory = builderPageTags.path(path).type(NameConstants.NT_PAGE).fulltext(fulltext).offset(offset)
				.limit(limit).orderby(orderby).excludeRedirectPages().controlBlogPageCategory("exists").build();

		List<SearchTags> tags = findTags(lang, resourceResolver, searchResultPAgesCategory);

		if (tag != null) {
			for (SearchTags customer : tags) {
				if (customer.getName().equals(tag)) {
					path = customer.getPath();
				}
			}
		}

		SearchResult searchResult = builder.path(path).type(NameConstants.NT_PAGE).fulltext(fulltext).offset(offset)
				.limit(limit).orderby(orderby).excludeRedirectPages().controlBlogPageCategory("not").build();

		List<SearchResultBean> results = new ArrayList<>();
		for (Hit hit : searchResult.getHits()) {
			try {
				String category = "";
				String excerpt = hit.getExcerpt();
				Resource resource = hit.getResource();
				Page page = resource.adaptTo(Page.class);
				Session session = resourceResolver.adaptTo(Session.class);
				TagManager tagManager = jcrTagManagerFactory.getTagManager(session);
				String	pathTag = page.getParent().getProperties().get("category",String.class);

				if (pathTag != null){
					Tag tagPage = tagManager.resolve(pathTag);
					category = tagPage.getTitle();
				}

				SearchResultBean searchResultBean = new SearchResultBean();
				searchResultBean.setPath(page.getPath());
				searchResultBean.setDate(page.getLastModified());
				searchResultBean.setTitle(page.getTitle());
				searchResultBean.setThumb(page.getProperties().get("image/fileReference", String.class));
				searchResultBean.setCategory(category);
				searchResultBean.setDescription(page.getDescription() != null ? page.getDescription() : excerpt);
				results.add(searchResultBean);

			} catch (RepositoryException e) {
				e.printStackTrace();
			}
		}
		Map<String, Object> result = new HashMap<>();
		result.put("data", results);
		result.put("total", results.size());
		result.put("tags",tags);

		return result;

	}

	private List<SearchTags> findTags(String lang, ResourceResolver resourceResolver, SearchResult searchResult){
		List<SearchTags> tags = new ArrayList<>();
		Resource tagResource = resourceResolver.getResource("/content/cq:tags/blog/"+lang);

		if (tagResource != null) {
			//List<SearchTags> tag = new ArrayList<>();
			final Iterable<Resource> children = tagResource.getChildren();
			final Iterator<Resource> itr = children.iterator();
			while (itr.hasNext()) {
				final Resource item = itr.next();
				final Tag tager = item.adaptTo(Tag.class);
				if (tager != null) {
					SearchTags searchTags = new SearchTags();
					searchTags.setTitle(tager.getTitle());
					searchTags.setName(tager.getName());
					List<SearchResultBean> results = new ArrayList<>();
					for (Hit hit : searchResult.getHits()) {
						try {
							Resource resource = hit.getResource();
							Page page = resource.adaptTo(Page.class);
							Session session = resourceResolver.adaptTo(Session.class);
							TagManager tagManager = jcrTagManagerFactory.getTagManager(session);
							String pathTag = page.getProperties().get("category", String.class);
							if (pathTag != null){
								Tag category = tagManager.resolve(pathTag);
								if (category.getName().equals(tager.getName())){
									searchTags.setPath(page.getPath());
								}
							}
						}catch (RepositoryException e) {
							e.printStackTrace();
						}
					}
					tags.add(searchTags);
				}
			}
		}
		return tags;
	}

	private List<SearchResultBean> transform(Iterator<Resource> resourceIterator) {
		List<SearchResultBean> results = new ArrayList<>();
		while (resourceIterator.hasNext()) {
			Resource resource = resourceIterator.next();
			Page page = resource.adaptTo(Page.class);
			SearchResultBean searchResultBean = new SearchResultBean();
			searchResultBean.setPath(page.getPath());
			searchResultBean.setThumb(page.getProperties().get("image/fileReference", String.class));
			searchResultBean.setDate(page.getLastModified());
			searchResultBean.setTitle(page.getTitle());
			results.add(searchResultBean);

		}
		return results;
	}
}
