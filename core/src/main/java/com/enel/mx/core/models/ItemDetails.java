package com.enel.mx.core.models;

import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.injectorspecific.Self;

import javax.inject.Inject;

@Model(adaptables = Resource.class, defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL)
public class ItemDetails {

    @Self
    private Resource resource;

    @Inject
    private String text;

    @Inject
    private String url;

    @Inject
    private String ctaType;

    @Inject
    private String isLimiter;

    @Inject
    private String title;

    @Inject
    private String subtitle;

    @Inject
    private String isActive;

    @Inject
    private String contactLightTitle;

    @Inject
    private String contactLightCTA;

    @Inject
    private String contactGasTitle;

    @Inject
    private String contactGasCTA;

    @Inject
    private String image;

    @Inject
    private String button;

    @Inject
    private Double background;

    @Inject
    private boolean checkbox;

    @Inject
    private String textAlt;

    public String getText() {
        return text;
    }

    public String getUrl() {
        return url;
    }

    public String getCtaType() {
        return ctaType;
    }

    public String getIsLimiter() {
        return isLimiter;
    }

    public String getTitle() {
        return title;
    }

    public String getIsActive() {
        return isActive;
    }

    public String getContactLightTitle() {
        return contactLightTitle;
    }

    public String getContactLightCTA() {
        return contactLightCTA;
    }

    public String getContactGasTitle() {
        return contactGasTitle;
    }

    public String getContactGasCTA() {
        return contactGasCTA;
    }

    public String getImage() {
        return image;
    }

    public String getButton() {
        return button;
    }

    public Double getBackground() {
        return background;
    }

    public boolean getCheckbox() {
        return checkbox;
    }

    public String getTextAlt() {
        return textAlt;
    }
}
