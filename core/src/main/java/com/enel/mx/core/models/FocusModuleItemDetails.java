package com.enel.mx.core.models;

import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.injectorspecific.Self;

import javax.inject.Inject;

@Model(adaptables = Resource.class, defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL)
public class FocusModuleItemDetails {

    @Self
    private Resource resource;

    @Inject
    private String text;

    @Inject
    private String url;

    @Inject
    private String button;

    @Inject
    private String title;

    @Inject
    private String image;

    public String getText() {
        return text;
    }

    public String getUrl() {
        return url;
    }

    public String getButton() {
        return button;
    }

    public String getTitle() {
        return title;
    }

    public String getImage() {
        return image;
    }
}