package com.enel.mx.core.models;

import org.apache.commons.lang3.StringUtils;

import java.util.Locale;

/**
 * Link and value helpers shared by the DarkSite models.
 */
final class DarksiteLinks {

    private static final String CONTENT_ROOT = "/content/";
    private static final String DAM_ROOT = "/content/dam/";
    private static final String HTML_EXTENSION = ".html";

    private DarksiteLinks() {
    }

    /**
     * Adds the .html extension to internal page paths, keeping query string and fragment.
     */
    static String toHref(String value) {
        String link = StringUtils.trimToNull(value);
        if (link == null || !link.startsWith(CONTENT_ROOT) || link.startsWith(DAM_ROOT)) {
            return link;
        }
        int end = StringUtils.indexOfAny(link, "?", "#");
        String path = end < 0 ? link : link.substring(0, end);
        String suffix = end < 0 ? "" : link.substring(end);
        String name = path.substring(path.lastIndexOf('/') + 1);
        if (name.isEmpty() || name.indexOf('.') >= 0) {
            return link;
        }
        return path + HTML_EXTENSION + suffix;
    }

    /**
     * Builds a tel: link that only contains digits and an optional leading plus sign.
     */
    static String toTel(String value) {
        String phone = StringUtils.trimToEmpty(value);
        String digits = phone.replaceAll("[^0-9]", "");
        if (digits.isEmpty()) {
            return null;
        }
        boolean international = phone.startsWith("+") || phone.startsWith("tel:+");
        return "tel:" + (international ? "+" : "") + digits;
    }

    static String toMailto(String value) {
        String mail = StringUtils.trimToNull(value);
        if (mail == null) {
            return null;
        }
        return mail.startsWith("mailto:") ? mail : "mailto:" + mail;
    }

    /**
     * Returns the configured heading when it is one of h2 to h6, the default otherwise.
     */
    static String toHeading(String value, String defaultHeading) {
        String heading = StringUtils.trimToEmpty(value).toLowerCase(Locale.ROOT);
        return heading.matches("h[2-6]") ? heading : defaultHeading;
    }

    /**
     * Returns the configured padding when it is allowed, "default" otherwise.
     */
    static String toPadding(String value) {
        String padding = StringUtils.trimToEmpty(value).toLowerCase(Locale.ROOT);
        return padding.matches("none|small|medium|large") ? padding : "default";
    }
}
