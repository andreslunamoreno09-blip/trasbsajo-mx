(function($){
    "use strict";

    var selectors = {
        self: ".cmp-categorymenu",
        categoryList: '.cmp-categorymenu__list',
        categoryItem: '.cmp-categorymenu__item',
        categoryInput: '.cmp-categorymenu__input',
        categoryInputLabelSelected: '.cmp-categorymenu__input-label-selected',
        inputIcon: '.cmp-categorymenu__input-icon > i',
        categoryMenuLink: '.cmp-categorymenu__menulink'
    };

    const categoryMenuCMP = $(selectors.self);
    const submenuCMP = $('.cmp-submenu');
    const navigationCMP = $('#header-container');
    const rootPath = $(selectors.categoryMenuLink).find('a').attr('href');
    var previousScroll = 0;
    const langSelect = $('#header-language').find('.cmp-languagenavigation__dropbtn').data('lang');

    function toggleIconInput() {
        categoryMenuCMP.find(selectors.inputIcon).toggleClass('fa-chevron-down')
        categoryMenuCMP.find(selectors.inputIcon).toggleClass('fa-chevron-up')
    }

    function openCategoryMenu(){
        categoryMenuCMP.find(selectors.categoryList).toggleClass('active');
        $('html,body').toggleClass('overlay-active');
        $('html,body').toggleClass('overflow');
        toggleIconInput();
    }

    function removeAccents(strAccents) {
        var strAccents = strAccents.split('');
        var strAccentsOut = [];
        var strAccentsLen = strAccents.length;
        var accents =    "ÀÁÂÃÄÅàáâãäåÒÓÔÕÕÖØòóôõöøÈÉÊËèéêëðÇçÐÌÍÎÏìíîïÙÚÛÜùúûüÑñŠšŸÿýŽž";
        var accentsOut = "AAAAAAaaaaaaOOOOOOOooooooEEEEeeeeeCcDIIIIiiiiUUUUuuuuNnSsYyyZz";
        for (var y = 0; y < strAccentsLen; y++) {
            if (accents.indexOf(strAccents[y]) != -1) {
                strAccentsOut[y] = accentsOut.substr(accents.indexOf(strAccents[y]), 1);
            } else
                strAccentsOut[y] = strAccents[y];
        }
        strAccentsOut = strAccentsOut.join('');
    
        return strAccentsOut;
    }

    function currentPage(){
        const url = window.location.href;

       

        categoryMenuCMP.find(selectors.categoryList).each(function(i,e) {
            $(e).find(selectors.categoryItem).each(function(){
                if (url.toLowerCase().indexOf(removeAccents($(this).find("a").html().replaceAll(" ", "-").toLowerCase())) > -1) {
                    categoryMenuCMP.find(selectors.categoryItem).removeClass("--active");
                    categoryMenuCMP.find(selectors.categoryInputLabelSelected).html( $(this).find("a").html());
                    $(this).closest("li").addClass("--active");
                    $(this).closest("li").parent().parent().addClass("--active");
                }
            })
        });
    }

    function isMobile() {
        return $(window).width() <= 1023;
    }


    //click function to open category list
    categoryMenuCMP.find(selectors.categoryInput).click(function(){
        openCategoryMenu();
    });

    //insert default label on list just desktop
    if(!isMobile()) {
        categoryMenuCMP.find(selectors.categoryList).prepend(
            '<li  class="cmp-categorymenu__item --active">'+
                `<a href="${rootPath}">${langSelect === 'es' ? "Seleccionar" : "Select"}</a>`+
            '</li>'
        );
    }

   //close category list when click out 
    $('html').click(function(event) {
        if(categoryMenuCMP.find(selectors.categoryList).hasClass('active')) {
            if ($(event.target).closest(selectors.categoryInput, selectors.categoryList).length === 0) {
                categoryMenuCMP.find(selectors.categoryList).removeClass('active');
                $('html,body').removeClass('overlay-active');
                $('html,body').removeClass('overflow');
                toggleIconInput();
            }
        }
    });

    currentPage();

    //identify scroll direction to insert fixed class on header
    $(window).scroll(function(){
        const currentScroll = $(this).scrollTop();
        const navigationHeight = navigationCMP.length ?  navigationCMP.height() : 0;
        const submenuHeight = submenuCMP.length ? submenuCMP.height() : 0;
        const categorymenuHeight = categoryMenuCMP.length ? categoryMenuCMP.height() : 0;

        const navigationGroupHeight = navigationHeight + submenuHeight + categorymenuHeight;

        if(currentScroll > navigationGroupHeight) {
            if (currentScroll > previousScroll){
                categoryMenuCMP.removeClass('down');
                categoryMenuCMP.addClass('up');
            } else {
                categoryMenuCMP.removeClass('up');
                categoryMenuCMP.addClass('down');
            }
        } else {
            categoryMenuCMP.removeClass('up');
            categoryMenuCMP.removeClass('down');
        }
      
        previousScroll = currentScroll;
     });



   
})(jQuery);