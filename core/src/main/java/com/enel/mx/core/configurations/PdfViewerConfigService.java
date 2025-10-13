package com.enel.mx.core.configurations;

import org.osgi.annotation.versioning.ProviderType;

@ProviderType
public interface PdfViewerConfigService {

    String getClientID();

}
