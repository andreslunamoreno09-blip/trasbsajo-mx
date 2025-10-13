
package com.enel.mx.core.models;

import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Model;
import javax.inject.Inject;
import java.util.List;

@Model(adaptables = Resource.class, defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL)
public class MultiItemModel {

    @Inject
    private List<ItemDetails> itemList;

    @Inject
    private List<ItemDetails> itemListLang;

    public List<ItemDetails> getItemList() {
        return itemList;
    }

    public List<ItemDetails> getItemListLang(){
        return itemListLang;
    }
}
