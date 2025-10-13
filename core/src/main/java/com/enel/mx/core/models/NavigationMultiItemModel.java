package com.enel.mx.core.models;

import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Model;
import javax.inject.Inject;
import java.util.List;

@Model(adaptables = Resource.class, defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL)
public class NavigationMultiItemModel {

    @Inject
    private List<NavigationItemDetails> itemList;

    public List<NavigationItemDetails> getItemList() {
        return itemList;
    }
    
}
