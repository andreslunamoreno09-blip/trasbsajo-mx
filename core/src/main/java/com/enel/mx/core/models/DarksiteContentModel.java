package com.enel.mx.core.models;

import com.day.cq.wcm.api.Page;
import com.day.cq.wcm.api.PageFilter;
import com.day.cq.wcm.api.PageManager;
import org.apache.commons.lang3.StringUtils;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.injectorspecific.Self;

import javax.annotation.PostConstruct;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

/**
 * Lists the DarkSite press releases found under a base path, newest first.
 */
@Model(adaptables = Resource.class, defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL)
public class DarksiteContentModel {

    private static final int DEFAULT_PAGE_SIZE = 6;
    private static final int DEFAULT_MAX_ITEMS = 50;
    private static final int LIMIT_MAX_ITEMS = 200;

    @Self
    private Resource resource;

    @Inject
    private String basePath;

    @Inject
    private String initialItems;

    @Inject
    private String itemsPerPage;

    @Inject
    private String maxItems;

    @Inject
    private String titleHeading;

    @Inject
    private String title;

    @Inject
    private String dateText;

    @Inject
    private String copy;

    @Inject
    private String ctaLabel;

    @Inject
    private String loadMoreLabel;

    @Inject
    private String loadMoreAriaLabel;

    private List<DarksitePressItem> items = Collections.emptyList();

    @PostConstruct
    protected void init() {
        PageManager pageManager = resource.getResourceResolver().adaptTo(PageManager.class);
        if (pageManager == null || StringUtils.isBlank(basePath)) {
            return;
        }
        Page root = pageManager.getPage(basePath.trim());
        if (root == null) {
            return;
        }
        Page current = pageManager.getContainingPage(resource);
        Locale locale = (current == null ? root : current).getLanguage(false);
        List<DarksitePressItem> found = new ArrayList<>();
        Iterator<Page> pages = root.listChildren(new PageFilter(false, true), true);
        while (pages.hasNext()) {
            Page page = pages.next();
            /* year or month folders are not press releases */
            boolean isLeaf = !page.listChildren().hasNext();
            boolean isCurrent = current != null && current.getPath().equals(page.getPath());
            if (isLeaf && !isCurrent) {
                found.add(new DarksitePressItem(page, locale));
            }
        }
        found.sort(Comparator.comparingLong(DarksitePressItem::getTime).reversed());
        int max = Math.min(toNumber(maxItems, DEFAULT_MAX_ITEMS), LIMIT_MAX_ITEMS);
        items = new ArrayList<>(found.subList(0, Math.min(max, found.size())));
    }

    private static int toNumber(String value, int defaultValue) {
        try {
            int number = (int) Double.parseDouble(StringUtils.trimToEmpty(value));
            return number > 0 ? number : defaultValue;
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    public List<DarksitePressItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public int getInitialItems() {
        return toNumber(initialItems, DEFAULT_PAGE_SIZE);
    }

    public int getItemsPerPage() {
        return toNumber(itemsPerPage, DEFAULT_PAGE_SIZE);
    }

    public boolean isShowLoadMore() {
        return items.size() > getInitialItems();
    }

    public String getTitleHeading() {
        return DarksiteLinks.toHeading(titleHeading, "h2");
    }

    /**
     * Header values fall back to the newest press release when they are not configured.
     */
    public String getTitle() {
        return StringUtils.defaultIfBlank(title, isEmpty() ? null : items.get(0).getTitle());
    }

    public String getDateText() {
        return StringUtils.defaultIfBlank(dateText, isEmpty() ? null : items.get(0).getDate());
    }

    public String getCopy() {
        return StringUtils.defaultIfBlank(copy, isEmpty() ? null : items.get(0).getDescription());
    }

    public String getCtaLabel() {
        return StringUtils.defaultIfBlank(ctaLabel, "Leer más");
    }

    public String getLoadMoreLabel() {
        return StringUtils.defaultIfBlank(loadMoreLabel, "Cargar más");
    }

    public String getLoadMoreAriaLabel() {
        return loadMoreAriaLabel;
    }
}
