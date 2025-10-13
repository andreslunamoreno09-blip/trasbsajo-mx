package com.enel.mx.core.configurations.impl;


import com.enel.mx.core.configurations.PdfViewerConfigService;
import org.apache.commons.lang.NullArgumentException;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.metatype.annotations.AttributeDefinition;
import org.osgi.service.metatype.annotations.Designate;
import org.osgi.service.metatype.annotations.ObjectClassDefinition;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.osgi.framework.Constants;

@Component(service = {PdfViewerConfigService.class})
@Designate(ocd = PdfViewerConfigServiceImpl.PdfViewerConfig.class)
public class PdfViewerConfigServiceImpl implements PdfViewerConfigService {

    private static final Logger LOG = LoggerFactory.getLogger(PdfViewerConfigServiceImpl.class);

    private static PdfViewerConfigServiceImpl instance = null;
    private static String clientID;

    @Activate
    protected void activate(PdfViewerConfig config) throws NullPointerException, NullArgumentException {

        LOG.info("*********************************************************************************************");
        LOG.info("** Bundle Configuration PDF loading");
        PdfViewerConfigServiceImpl.instance = this;

        PdfViewerConfigServiceImpl.clientID = config.getClientID();

    }

    public String getClientID() {
        return clientID;
    }


    /**
     * Configuration class
     */
    @ObjectClassDefinition(name="Enel MX - Pdf API embed", description = "New Enel - Service PDF")
     @interface PdfViewerConfig {

        @AttributeDefinition(name = "Pdf API embed ClientID", description = "", cardinality = 15)
        String getClientID() default "";

    }

}
