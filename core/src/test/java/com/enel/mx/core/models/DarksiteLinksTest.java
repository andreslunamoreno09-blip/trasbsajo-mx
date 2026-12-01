package com.enel.mx.core.models;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class DarksiteLinksTest {

    @Test
    void addsExtensionToInternalPagesOnly() {
        assertEquals("/content/enel-mx/mx/es/aviso.html", DarksiteLinks.toHref("/content/enel-mx/mx/es/aviso"));
        assertEquals("/content/enel-mx/mx/es/aviso.html#a", DarksiteLinks.toHref("/content/enel-mx/mx/es/aviso#a"));
        assertEquals("/content/enel-mx/mx/es/aviso.html?a=1", DarksiteLinks.toHref("/content/enel-mx/mx/es/aviso?a=1"));
        assertEquals("/content/enel-mx/mx/es/aviso.html", DarksiteLinks.toHref("/content/enel-mx/mx/es/aviso.html"));
        assertEquals("/content/dam/enel-mx/doc.pdf", DarksiteLinks.toHref("/content/dam/enel-mx/doc.pdf"));
        assertEquals("https://example.com/a", DarksiteLinks.toHref("https://example.com/a"));
        assertNull(DarksiteLinks.toHref(" "));
        assertNull(DarksiteLinks.toHref(null));
    }

    @Test
    void buildsContactLinks() {
        assertEquals("tel:5512345678", DarksiteLinks.toTel("55 1234 5678"));
        assertEquals("tel:+525512345678", DarksiteLinks.toTel("+52 (55) 1234-5678"));
        assertEquals("tel:+525512345678", DarksiteLinks.toTel("tel:+525512345678"));
        assertNull(DarksiteLinks.toTel("sin numero"));
        assertNull(DarksiteLinks.toTel(null));
        assertEquals("mailto:a@example.com", DarksiteLinks.toMailto("a@example.com"));
        assertEquals("mailto:a@example.com", DarksiteLinks.toMailto("mailto:a@example.com"));
        assertNull(DarksiteLinks.toMailto(""));
    }

    @Test
    void restrictsHeadingAndPadding() {
        assertEquals("h4", DarksiteLinks.toHeading("H4", "h2"));
        assertEquals("h2", DarksiteLinks.toHeading("script", "h2"));
        assertEquals("h2", DarksiteLinks.toHeading(null, "h2"));
        assertEquals("large", DarksiteLinks.toPadding("large"));
        assertEquals("default", DarksiteLinks.toPadding("huge"));
        assertEquals("default", DarksiteLinks.toPadding(null));
    }
}
