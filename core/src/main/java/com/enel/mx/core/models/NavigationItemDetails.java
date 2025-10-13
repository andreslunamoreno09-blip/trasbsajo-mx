package com.enel.mx.core.models;

import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Model;

import javax.inject.Inject;

@Model(adaptables = Resource.class, defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL)
public class NavigationItemDetails {
    
    @Inject
    private String title;

    @Inject
    private String url;

    @Inject
    private boolean select;

    public String getTitle() {
        return title;
    }

    public String getUrl() {
        return url;
    }

    public boolean getSelect() {
        return select;
    }

}
