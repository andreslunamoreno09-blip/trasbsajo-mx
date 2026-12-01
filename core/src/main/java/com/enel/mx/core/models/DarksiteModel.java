package com.enel.mx.core.models;

import org.apache.commons.lang3.StringUtils;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.injectorspecific.Self;

import javax.inject.Inject;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

@Model(adaptables = Resource.class, defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL)
public class DarksiteModel {

    private static final String SIZE_SMALL = "small";
    private static final String SIZE_MEDIUM = "medium";
    private static final String SIZE_BIG = "big";
    private static final String DEFAULT_KEY = "darksite";

    @Self
    private Resource resource;

    @Inject
    private boolean deactivate;

    @Inject
    private boolean autoOpen;

    @Inject
    private String modalSize;

    @Inject
    private String titleHeading;

    @Inject
    private String paddingTop;

    @Inject
    private String paddingBottom;

    @Inject
    private String eventId;

    @Inject
    private String anchorId;

    @Inject
    private String mainAriaLabel;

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
    private boolean linkNewWindow;

    @Inject
    private String ctaUrl;

    @Inject
    private String ctaLabel;

    @Inject
    private String ctaAriaLabel;

    @Inject
    private boolean ctaNewWindow;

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
        String size = StringUtils.trimToEmpty(modalSize).toLowerCase(Locale.ROOT);
        if (SIZE_MEDIUM.equals(size) || SIZE_BIG.equals(size)) {
            return size;
        }
        return SIZE_SMALL;
    }

    public boolean isBig() {
        return SIZE_BIG.equals(getModalSize());
    }

    public String getTitleHeading() {
        return DarksiteLinks.toHeading(titleHeading, "h2");
    }

    public String getPaddingTop() {
        return DarksiteLinks.toPadding(paddingTop);
    }

    public String getPaddingBottom() {
        return DarksiteLinks.toPadding(paddingBottom);
    }

    public String getStorageKey() {
        String base = StringUtils.defaultIfBlank(eventId, DEFAULT_KEY);
        return base.replaceAll("[^a-zA-Z0-9_-]", "-").toLowerCase(Locale.ROOT);
    }

    /**
     * Unique id prefix: several components may share the same node name in different containers.
     */
    public String getUniqueId() {
        return "cmp-darksite-" + Integer.toHexString(resource.getPath().hashCode());
    }

    public String getAnchorId() {
        return StringUtils.trimToNull(StringUtils.removeStart(StringUtils.trimToEmpty(anchorId), "#"));
    }

    public String getMainAriaLabel() {
        return mainAriaLabel;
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
        return DarksiteLinks.toHref(linkUrl);
    }

    public String getLinkLabel() {
        return StringUtils.defaultIfBlank(linkLabel, "Leer más");
    }

    public String getLinkAriaLabel() {
        return linkAriaLabel;
    }

    public boolean isLinkNewWindow() {
        return linkNewWindow;
    }

    public String getCtaUrl() {
        return DarksiteLinks.toHref(ctaUrl);
    }

    public String getCtaLabel() {
        return ctaLabel;
    }

    public String getCtaAriaLabel() {
        return ctaAriaLabel;
    }

    public boolean isCtaNewWindow() {
        return ctaNewWindow;
    }

    /**
     * The call to action is only part of the Big (Homepage Takeover) layout.
     */
    public boolean isShowCta() {
        return isBig() && StringUtils.isNotBlank(ctaUrl) && StringUtils.isNotBlank(ctaLabel);
    }

    public String getIconPath() {
        return iconPath;
    }

    public String getIconAlt() {
        return StringUtils.defaultString(iconAlt);
    }

    public String getLogoPath() {
        return logoPath;
    }

    public String getLogoAlt() {
        return StringUtils.defaultString(logoAlt);
    }

    public String getTriggerAriaLabel() {
        return StringUtils.defaultIfBlank(triggerAriaLabel, "Abrir aviso de contingencia");
    }

    public String getCloseAriaLabel() {
        return StringUtils.defaultIfBlank(closeAriaLabel, "Cerrar aviso de contingencia");
    }

    /**
     * Contact items belong to the Medium and Big layouts only.
     */
    public List<DarksiteItemDetails> getItemList() {
        if (itemList == null || SIZE_SMALL.equals(getModalSize())) {
            return Collections.emptyList();
        }
        return Collections.unmodifiableList(itemList);
    }
}
