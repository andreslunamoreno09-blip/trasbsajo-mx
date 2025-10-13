(function($){
    "use strict";

    var selectors = {
        self: '#header-container',
        navigationLogo: '#header-logo',
        navigationButton: '#btnMenu',
        navigationGroupCmp: '.navigation',
        navigationButtonClose: '.btn-close',
        navigationItem: '.cmp-navigation__item'
    }

    const navigationCMP = $(selectors.self);
    const navigationGroup = $(selectors.navigationGroupCmp);
    const submenuCMP = $('.cmp-submenu');
    const categoryMenuCMP = $('.cmp-categorymenu');
    var previousScroll = 0;

    /*
        Functions
    */

    function isMobile() {
        return $(window).height() < 1023;
    }

    /**
     * Event Listeners
     */
    

    navigationCMP.find(selectors.navigationButton).click(function(){
        navigationGroup.toggleClass('open');
        $('.cmp-navigation').toggleClass('open');
        $('.tw-menu-container').toggleClass('open');
        $('html,body').toggleClass('overflow');
        
    });

    //identify scroll direction to insert fixed class on header
    $(window).scroll(function(){
        const currentScroll = $(this).scrollTop();
        const navigationHeight = navigationCMP.length ?  navigationCMP.height() : 0;
        const submenuHeight = submenuCMP.length ? submenuCMP.height() : 0;
        const categorymenuHeight = categoryMenuCMP.length ? categoryMenuCMP.height() : 0;

        const navigationGroupHeight = navigationHeight + submenuHeight + categorymenuHeight;


        if(currentScroll > navigationGroupHeight) {
            if (currentScroll > previousScroll){
                navigationCMP.removeClass('down');
                navigationCMP.addClass('up');
            } else {
                navigationCMP.removeClass('up');
                navigationCMP.addClass('down');
            }
        } else {
            navigationCMP.removeClass('down');
            navigationCMP.removeClass('up');
        }
      
        previousScroll = currentScroll;
     });

    
    

     $('.cmp-navigation__item--level-0').click(function(){
        $(this).find('.cmp-navigation__group').toggleClass('open'); 
        $(this).toggleClass('open');
    });

})(jQuery);