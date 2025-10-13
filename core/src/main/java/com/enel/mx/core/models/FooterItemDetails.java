package com.enel.mx.core.models;

import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Model;

import javax.inject.Inject;

@Model(adaptables = Resource.class, defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL)
public class FooterItemDetails {
    
    @Inject
    private String text;

    @Inject
    private String url;

    @Inject
    private boolean checkbox;

    @Inject
    private boolean hasMargin;

    @Inject
    private boolean select;

    @Inject
    private String title;

    public String getText() {
        return text;
    }

    public String getUrl() {
        return url;
    }

    public boolean getCheckbox() {
        return checkbox;
    }

    public boolean getHasMargin() {
        return hasMargin;
    }

    public String getTitle() {
        return title;
    }

    public boolean getSelect() {
        return select;
    }

}
