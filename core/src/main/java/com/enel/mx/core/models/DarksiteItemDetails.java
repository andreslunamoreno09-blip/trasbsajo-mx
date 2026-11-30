package com.enel.mx.core.models;

import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.injectorspecific.Self;

import javax.inject.Inject;

@Model(adaptables = Resource.class, defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL)
public class DarksiteItemDetails {

    @Self
    private Resource resource;

    @Inject
    private String icon;

    @Inject
    private String iconAlt;

    @Inject
    private String title;

    @Inject
    private String subtitle;

    @Inject
    private String linkLabel;

    @Inject
    private String linkUrl;

    @Inject
    private String linkAriaLabel;

    public String getIcon() {
        return icon;
    }

    public String getIconAlt() {
        return iconAlt;
    }

    public String getTitle() {
        return title;
    }

    public String getSubtitle() {
        return subtitle;
    }

    public String getLinkLabel() {
        return linkLabel;
    }

    public String getLinkUrl() {
        return linkUrl;
    }

    public String getLinkAriaLabel() {
        return linkAriaLabel;
    }
}
