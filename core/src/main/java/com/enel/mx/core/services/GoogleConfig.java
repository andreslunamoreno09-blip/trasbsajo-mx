package com.enel.mx.core.services;

import org.apache.commons.math.exception.NullArgumentException;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.metatype.annotations.AttributeDefinition;
import org.osgi.service.metatype.annotations.Designate;
import org.osgi.service.metatype.annotations.ObjectClassDefinition;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Arrays;

@Designate(ocd = GoogleConfig.GoogleConfigConfig.class)
@Component(immediate = true, service = {GoogleConfig.class})

public class GoogleConfig {

    private static final Logger LOG = LoggerFactory.getLogger(GoogleConfig.class);

    /**
     * Configuration class
     */
    @ObjectClassDefinition(name="Enel MX- Google API Configuration", description = "New Enel - Service")
    public static @interface GoogleConfigConfig {

        @AttributeDefinition(name = "Google Maps API key", description = "", cardinality = 15)
        String[] getApiKey() default "";

        @AttributeDefinition(name="Google Maps Client ID", description = "", cardinality = 15)
        String[] getClientID() default "";

        @AttributeDefinition(name="Google Maps Channel", description = "", cardinality = 15)
        String[] getChannel() default "";

        @AttributeDefinition(name="Google Search Console", description = "",  cardinality = 15)
        String[] getConsole() default "search";

        @AttributeDefinition(name = "Google Captcha API key", description = "", cardinality = 15)
        String[] getCaptchaKey() default "";

        @AttributeDefinition(name = "Google Captcha API Secret key", description = "", cardinality = 15)
        String[] getCaptchaSecretKey() default "";
    }

    private static GoogleConfig _instance = null;

    private static String[] apiKey;
    private static String[] clientID;
    private static String[] channel;
    private static String[] searchConsole;
    private static String[] captchaKey;
    private static String[] captchaSecretKey;

    @Activate
    protected void start(GoogleConfigConfig config) throws NullPointerException, NullArgumentException {
        _instance = this;
        LOG.info("*********************************************************************************************");
        LOG.info("** Bundle Configuration loading");

        GoogleConfig.apiKey = config.getApiKey();
        GoogleConfig.clientID = config.getClientID();
        GoogleConfig.channel = config.getChannel();
        GoogleConfig.searchConsole=config.getConsole();
        GoogleConfig.captchaKey=config.getCaptchaKey();
        GoogleConfig.captchaSecretKey=config.getCaptchaSecretKey();
    }

    public static GoogleConfig get_instance() {
        return _instance;
    }

    public static String[] getApiKey() {
        return apiKey != null ? Arrays.copyOf(apiKey, apiKey.length) : null;
    }

    public static String[] getClientID() {
        return clientID != null ? Arrays.copyOf(clientID,clientID.length) : null;
    }

    public static String[] getChannel() {
        return channel != null ? Arrays.copyOf(channel,channel.length) : null;
    }

    public static String[] getSearchConsole() {
        return searchConsole != null ? Arrays.copyOf(searchConsole,searchConsole.length) : null;
    }

    public static String[] getCaptchaKey() {
        return captchaKey != null ? Arrays.copyOf(captchaKey,captchaKey.length) : null;
    }

    public static String[] getCaptchaSecretKey() {
        return captchaSecretKey != null ? Arrays.copyOf(captchaSecretKey,captchaSecretKey.length) : null;
    }
}
