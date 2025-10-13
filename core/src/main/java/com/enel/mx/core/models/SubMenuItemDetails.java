package com.enel.mx.core.models;

import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Model;

import javax.inject.Inject;

@Model(adaptables = Resource.class, defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL)
public class SubMenuItemDetails {
    
    @Inject
    private String linkName;

    @Inject
    private String url;

    @Inject
    private String anchorId;

    public String getLinkName() {
        return linkName;
    }

    public String getUrl() {
        return url;
    }

    public String getAnchorId() {
        return anchorId;
    }

}
