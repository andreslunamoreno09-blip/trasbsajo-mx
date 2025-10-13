
    const controller = $('[data-cmp-is="breadcrumb"]').length > 0 ? $('[data-cmp-is="breadcrumb"]') : $('.cmp-breadcrumb') ;
    const langSelect = $('#header-language').find('.cmp-languagenavigation__dropbtn').data('lang');

    if(controller.length > 0) {

        //var textColor = $(".cmp-breadcrumb__list").attr("data-color");
        //$(".cmp-breadcrumb__list").css("color", textColor);

        controller.find('.cmp-breadcrumb__list').prepend(
            '<li class="cmp-breadcrumb__item cmp-breadcrumb__item" title="inicio"  itemprop="itemListElement" itemscope="" itemtype="http://schema.org/ListItem">'+
            `<a href="${langSelect === 'es' ? "/es.html" : "/en.html"}" class="cmp-breadcrumb__item-link" itemprop="item" data-cmp-clickable="">`+
                `<span itemprop="name">${langSelect === 'es' ? "Inicio" : "Home"}</span>`+
            '</a>'+
            '<meta itemprop="position" content=01">'+
            '</li>'
        );

        //$(".cmp-breadcrumb__item-link").css("color", textColor);

    
    }