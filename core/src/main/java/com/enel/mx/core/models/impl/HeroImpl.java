package com.enel.mx.core.models.impl;

import java.util.Collections;
import java.util.List;
import javax.annotation.PostConstruct;
import javax.inject.Inject;

import org.apache.commons.lang3.StringUtils;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.injectorspecific.OSGiService;
import org.apache.sling.models.annotations.injectorspecific.Self;
import org.apache.sling.models.annotations.injectorspecific.ValueMapValue;
import org.apache.sling.models.factory.ModelFactory;
import com.enel.mx.core.models.Hero;
import com.adobe.cq.wcm.core.components.models.Image;

@Model(
        adaptables = {SlingHttpServletRequest.class},
        adapters = {Hero.class},
        resourceType = {HeroImpl.RESOURCE_TYPE},
        defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL
)
public class HeroImpl implements Hero {
    protected static final String RESOURCE_TYPE = "enel-mx/components/content/hero";

    @Self
    private SlingHttpServletRequest request;

    @OSGiService
    private ModelFactory modelFactory;

    @ValueMapValue
    private String heroLayout;

    @ValueMapValue
    private String title;

    @ValueMapValue
    private String subtitle;

    @ValueMapValue
    private String nameLink;

    @ValueMapValue
    private String link;

    @ValueMapValue
    private String image;

    @ValueMapValue
    private String textColor;

    @Override
    public String getHeroLayout() {
        return heroLayout;
    }
    @Override
    public String getTitle() {
        return title;
    }
    @Override
    public String getSubtitle() {
        return subtitle;
    }
    @Override
    public String getNameLink() {
        return nameLink;
    }
    @Override
    public String getLink() {
        return link;
    }

    @Override
    public String getImage() {
        return image;
    }

    @Override
    public String getTextColor() {
        return textColor;
    }
}