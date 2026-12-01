package com.enel.mx.core.models;

import com.day.cq.wcm.api.Page;
import org.apache.commons.lang3.StringUtils;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

/**
 * Press release shown by the DarkSite Content component.
 */
public class DarksitePressItem {

    private final String title;
    private final String description;
    private final String url;
    private final String date;
    private final long time;

    DarksitePressItem(Page page, Locale locale) {
        this.title = StringUtils.firstNonBlank(page.getPageTitle(), page.getTitle(), page.getName());
        this.description = page.getDescription();
        this.url = DarksiteLinks.toHref(page.getPath());
        Calendar calendar = page.getOnTime() != null ? page.getOnTime() : page.getLastModified();
        this.time = calendar == null ? 0L : calendar.getTimeInMillis();
        this.date = format(calendar, locale);
    }

    private static String format(Calendar calendar, Locale locale) {
        if (calendar == null) {
            return null;
        }
        SimpleDateFormat dateFormat = new SimpleDateFormat("d MMMM yyyy", locale);
        dateFormat.setTimeZone(calendar.getTimeZone());
        return dateFormat.format(calendar.getTime());
    }

    long getTime() {
        return time;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getUrl() {
        return url;
    }

    public String getDate() {
        return date;
    }
}
