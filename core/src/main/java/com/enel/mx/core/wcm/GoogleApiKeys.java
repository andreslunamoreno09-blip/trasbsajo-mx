package com.enel.mx.core.wcm;

import com.adobe.cq.sightly.WCMUsePojo;
import com.enel.mx.core.constants.EnelConstants;
import com.enel.mx.core.services.GoogleConfig;
import com.enel.mx.core.utils.EnelUtils;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class GoogleApiKeys extends WCMUsePojo {
    private static final Logger LOG = LoggerFactory.getLogger(GoogleApiKeys.class);

    private String appName;

    private String googleMapsApiKey;
    private String googleMapsClientId;
    private String googleMapsChannel;
    private String googgleCaptchaKey;
    private String googgleCaptchaSecretKey;

    private String[] googleMapsApiKeyArray;
    private String[] googleMapsClientIdArray;
    private String[] googleMapsChannelArray;
    private String[] googgleCaptchaKeyArray;
    private String[] googgleCaptchaSecretKeyArray;


    public GoogleApiKeys() {
        this.appName = EnelConstants.SITE_NAME;;
        initCaptcha(appName);
    }

    public GoogleApiKeys(String appName) {
        this.appName = appName;
        initCaptcha(appName);
    }

    @Override
    @SuppressWarnings("squid:S2221")
    public void activate() throws Exception {
        if (getRequest() != null) {
            if (getRequest().getAttribute("" + GoogleApiKeys.class) == null)
                try {
                    if (StringUtils.isBlank(this.appName)) {
                        this.appName = EnelConstants.SITE_NAME;
                    }
                    googleMapsApiKeyArray = GoogleConfig.getApiKey();
                    googleMapsClientIdArray = GoogleConfig.getClientID();
                    googleMapsChannelArray = GoogleConfig.getChannel();

                    googleMapsApiKey = EnelUtils.getConfigValueBySitename(googleMapsApiKeyArray, this.appName);
                    googleMapsClientId = EnelUtils.getConfigValueBySitename(googleMapsClientIdArray, this.appName);
                    googleMapsChannel = EnelUtils.getConfigValueBySitename(googleMapsChannelArray, this.appName);

                    getRequest().setAttribute("" + GoogleApiKeys.class, googleMapsApiKey);
                    initCaptcha(this.appName);
                } catch (Exception e) {
                    LOG.error("Generic error:", e);
                }
        }

    }

    private void initCaptcha(String appName) {
        googgleCaptchaKey = EnelUtils.getConfigValueBySitename(GoogleConfig.getCaptchaKey(), appName);
        googgleCaptchaSecretKey = EnelUtils.getConfigValueBySitename(GoogleConfig.getCaptchaSecretKey(), appName);
    }

    public String getGoogleMapsApiKey() {
        return googleMapsApiKey;
    }

    public String getGoogleMapsClientId() {
        return googleMapsClientId;
    }

    public String getGoogleMapsChannel() {
        return googleMapsChannel;
    }

    public String getGooggleCaptchaKey() {
        return googgleCaptchaKey;
    }

    public String getGooggleCaptchaSecretKey() {
        return googgleCaptchaSecretKey;
    }

}
