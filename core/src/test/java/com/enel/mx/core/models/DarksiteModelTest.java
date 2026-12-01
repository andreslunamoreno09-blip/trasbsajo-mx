package com.enel.mx.core.models;

import io.wcm.testing.mock.aem.junit5.AemContext;
import io.wcm.testing.mock.aem.junit5.AemContextExtension;
import org.apache.sling.api.resource.Resource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(AemContextExtension.class)
class DarksiteModelTest {

    private static final String PATH = "/content/page/darksite";

    private DarksiteModel create(AemContext context, String size) {
        context.create().resource(PATH, "modalSize", size, "autoOpen", true, "deactivate", false,
            "anchorId", "#aviso", "linkUrl", "/content/page/a", "ctaUrl", "/content/page/b", "ctaLabel", "Ir");
        context.create().resource(PATH + "/itemList");
        context.create().resource(PATH + "/itemList/item0", "contactType", "phone", "linkLabel", "55 1234 5678");
        context.create().resource(PATH + "/itemList/item1", "contactType", "email", "linkLabel", "a@example.com");
        context.create().resource(PATH + "/itemList/item2", "linkUrl", "/content/page/c", "linkNewWindow", true);
        Resource resource = context.resourceResolver().getResource(PATH);
        assertNotNull(resource);
        return resource.adaptTo(DarksiteModel.class);
    }

    @Test
    void bigLayoutExposesCtaAndContacts(AemContext context) {
        DarksiteModel model = create(context, "big");
        assertNotNull(model);
        assertTrue(model.isVisible());
        assertTrue(model.isAutoOpen());
        assertTrue(model.isShowCta());
        assertEquals("aviso", model.getAnchorId());
        assertEquals("/content/page/a.html", model.getLinkUrl());
        assertEquals("/content/page/b.html", model.getCtaUrl());
        assertEquals(3, model.getItemList().size());
        assertEquals("tel:5512345678", model.getItemList().get(0).getLinkUrl());
        assertEquals("mailto:a@example.com", model.getItemList().get(1).getLinkUrl());
        assertEquals("/content/page/c.html", model.getItemList().get(2).getLinkUrl());
        assertTrue(model.getItemList().get(2).isLinkNewWindow());
    }

    @Test
    void smallLayoutHidesCtaAndContacts(AemContext context) {
        DarksiteModel model = create(context, "small");
        assertNotNull(model);
        assertTrue(model.getItemList().isEmpty());
        assertFalse(model.isShowCta());
    }

    @Test
    void appliesDefaults(AemContext context) {
        DarksiteModel model = context.create().resource("/content/empty").adaptTo(DarksiteModel.class);
        assertNotNull(model);
        assertTrue(model.isVisible());
        assertFalse(model.isAutoOpen());
        assertEquals("small", model.getModalSize());
        assertEquals("h2", model.getTitleHeading());
        assertEquals("darksite", model.getStorageKey());
        assertNull(model.getAnchorId());
        assertNull(model.getLinkUrl());
    }
}
