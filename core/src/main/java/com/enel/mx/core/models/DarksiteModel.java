package com.enel.mx.core.models;

import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.injectorspecific.Self;
import org.apache.commons.lang3.StringUtils;

import javax.inject.Inject;
import java.util.Collections;
import java.util.List;

@Model(adaptables = Resource.class, defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL)
public class DarksiteModel {

    private static final String DEFAULT_SIZE = "small";

    @Self
    private Resource resource;

    @Inject
    private boolean deactivate;

    @Inject
    private boolean autoOpen;

    @Inject
    private String modalSize;

    @Inject
    private String eventId;

    @Inject
    private String dateText;

    @Inject
    private String title;

    @Inject
    private String description;

    @Inject
    private String linkUrl;

    @Inject
    private String linkLabel;

    @Inject
    private String linkAriaLabel;

    @Inject
    private String iconPath;

    @Inject
    private String iconAlt;

    @Inject
    private String logoPath;

    @Inject
    private String logoAlt;

    @Inject
    private String triggerAriaLabel;

    @Inject
    private String closeAriaLabel;

    @Inject
    private List<DarksiteItemDetails> itemList;

    public boolean isVisible() {
        return !deactivate;
    }

    public boolean isAutoOpen() {
        return autoOpen;
    }

    public String getModalSize() {
        return StringUtils.defaultIfBlank(modalSize, DEFAULT_SIZE);
    }

    public String getStorageKey() {
        String base = StringUtils.defaultIfBlank(eventId, "darksite");
        return base.replaceAll("[^a-zA-Z0-9_-]", "-").toLowerCase();
    }

    public String getDateText() {
        return dateText;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getLinkUrl() {
        return linkUrl;
    }

    public String getLinkLabel() {
        return linkLabel;
    }

    public String getLinkAriaLabel() {
        return StringUtils.defaultIfBlank(linkAriaLabel, linkLabel);
    }

    public String getIconPath() {
        return iconPath;
    }

    public String getIconAlt() {
        return iconAlt;
    }

    public String getLogoPath() {
        return logoPath;
    }

    public String getLogoAlt() {
        return logoAlt;
    }

    public String getTriggerAriaLabel() {
        return StringUtils.defaultIfBlank(triggerAriaLabel, "Abrir aviso de contingencia");
    }

    public String getCloseAriaLabel() {
        return StringUtils.defaultIfBlank(closeAriaLabel, "Cerrar aviso de contingencia");
    }

    public List<DarksiteItemDetails> getItemList() {
        return itemList == null ? Collections.emptyList() : itemList;
    }
}
