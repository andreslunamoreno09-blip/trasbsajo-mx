(function($){
    'use strict';

    var selectors = {
        self: '.cmp-languagenavigation',
        languageFooter: '.language-flag',
        languageSelector: '.cmp-languagenavigation__dropbtn',
        languageGroup: '.cmp-languagenavigation__group--container',
        languageShadow: '.cmp-footer__shadow'
    };

    const languageNavigationCMP = $(selectors.self);
    const languageNavigationFooterCMP = $(selectors.languageFooter);

    //Language Navigation from Footer
    if(languageNavigationFooterCMP.length > 0) {

        languageNavigationFooterCMP.find(selectors.languageSelector).click(function(){
            languageNavigationFooterCMP.find(selectors.languageGroup).addClass('show');
            $(selectors.languageShadow).addClass('open');
        });

        $(selectors.languageShadow).click(function(){
            $(selectors.languageShadow).removeClass('open');
            languageNavigationFooterCMP.find(selectors.languageGroup).removeClass('show');
        });

        AOS.init({
            duration: 1000,
        });

    }
 
})(jQuery);