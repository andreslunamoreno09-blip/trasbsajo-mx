package com.enel.mx.core.models;

import com.day.cq.wcm.api.Page;
import io.wcm.testing.mock.aem.junit5.AemContext;
import io.wcm.testing.mock.aem.junit5.AemContextExtension;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(AemContextExtension.class)
class DarksiteContentModelTest {

    private static final String PRESS = "/content/landing/press";

    private Page landing;

    @BeforeEach
    void setup(AemContext context) {
        landing = context.create().page("/content/landing");
        context.create().page(PRESS);
        context.create().page(PRESS + "/2026");
        press(context, "old", 1);
        press(context, "new", 20);
        press(context, "mid", 10);
    }

    private void press(AemContext context, String name, int day) {
        Calendar date = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        date.clear();
        date.set(2026, Calendar.MARCH, day, 12, 0);
        context.create().page(PRESS + "/2026/" + name, "/apps/t", "jcr:title", "Title " + name,
            "jcr:description", "Copy " + name, "cq:lastModified", date, "jcr:language", "es");
    }

    @Test
    void listsLeafPagesNewestFirst(AemContext context) {
        DarksiteContentModel model = context.create().resource(landing, "list", "basePath", PRESS)
            .adaptTo(DarksiteContentModel.class);
        assertNotNull(model);
        assertEquals(3, model.getItems().size());
        assertEquals("Title new", model.getItems().get(0).getTitle());
        assertEquals("Title old", model.getItems().get(2).getTitle());
        assertEquals(PRESS + "/2026/new.html", model.getItems().get(0).getUrl());
        assertTrue(model.getItems().get(0).getDate().contains("2026"));
        assertEquals("Title new", model.getTitle());
        assertEquals("Copy new", model.getCopy());
        assertFalse(model.isShowLoadMore());
    }

    @Test
    void appliesLimitsAndConfiguredHeader(AemContext context) {
        DarksiteContentModel model = context.create().resource(landing, "list", "basePath", PRESS,
            "maxItems", 2L, "initialItems", "1", "itemsPerPage", "x", "title", "Custom").adaptTo(DarksiteContentModel.class);
        assertNotNull(model);
        assertEquals(2, model.getItems().size());
        assertEquals(1, model.getInitialItems());
        assertEquals(6, model.getItemsPerPage());
        assertTrue(model.isShowLoadMore());
        assertEquals("Custom", model.getTitle());
    }

    @Test
    void handlesMissingBasePath(AemContext context) {
        DarksiteContentModel model = context.create().resource(landing, "list", "basePath", "/content/none")
            .adaptTo(DarksiteContentModel.class);
        assertNotNull(model);
        assertTrue(model.isEmpty());
        assertNull(model.getTitle());
    }
}
