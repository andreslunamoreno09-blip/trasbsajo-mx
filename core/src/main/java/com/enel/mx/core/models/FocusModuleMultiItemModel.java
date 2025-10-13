package com.enel.mx.core.models;

import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Model;
import javax.inject.Inject;
import java.util.List;

@Model(adaptables = Resource.class, defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL)
public class FocusModuleMultiItemModel {

    @Inject
    private List<FocusModuleItemDetails> itemList;

    @Inject
    private String focusLayout;

    public List<FocusModuleItemDetails> getItemList() {
        return itemList;
    }

    public String getFocusLayout() {
        return focusLayout;
    }
}