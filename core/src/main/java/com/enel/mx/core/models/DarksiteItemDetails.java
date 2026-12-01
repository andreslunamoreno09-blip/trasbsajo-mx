package com.enel.mx.core.models;

import org.apache.commons.lang3.StringUtils;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Model;

import javax.inject.Inject;

@Model(adaptables = Resource.class, defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL)
public class DarksiteItemDetails {

    private static final String TYPE_PHONE = "phone";
    private static final String TYPE_EMAIL = "email";

    @Inject
    private String icon;

    @Inject
    private String iconAlt;

    @Inject
    private String title;

    @Inject
    private String titleHeading;

    @Inject
    private String subtitle;

    @Inject
    private String contactType;

    @Inject
    private String linkLabel;

    @Inject
    private String linkUrl;

    @Inject
    private String linkAriaLabel;

    @Inject
    private boolean linkNewWindow;

    public String getIcon() {
        return icon;
    }

    public String getIconAlt() {
        return StringUtils.defaultString(iconAlt);
    }

    public String getTitle() {
        return title;
    }

    public String getTitleHeading() {
        return DarksiteLinks.toHeading(titleHeading, "h3");
    }

    public String getSubtitle() {
        return subtitle;
    }

    public boolean isPhone() {
        return TYPE_PHONE.equals(contactType);
    }

    public boolean isEmail() {
        return TYPE_EMAIL.equals(contactType);
    }

    /**
     * When the URL is empty, phone and email contacts are built from the label.
     */
    public String getLinkUrl() {
        if (isPhone()) {
            return DarksiteLinks.toTel(StringUtils.defaultIfBlank(linkUrl, linkLabel));
        }
        if (isEmail()) {
            return DarksiteLinks.toMailto(StringUtils.defaultIfBlank(linkUrl, linkLabel));
        }
        return DarksiteLinks.toHref(linkUrl);
    }

    public String getLinkLabel() {
        return StringUtils.defaultIfBlank(linkLabel, linkUrl);
    }

    public String getLinkAriaLabel() {
        return linkAriaLabel;
    }

    public boolean isLinkNewWindow() {
        return linkNewWindow && !isPhone() && !isEmail();
    }
}
