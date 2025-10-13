
(function($){
    "use strict";

    const $controllerSubmenu = $("[data-cmp-is='submenu']");
    var previousScroll = 0;

    
    if($controllerSubmenu.length > 0) {

             /**
     * Init Functions
     */
    function goToAnchor(hash) {
        const anchorHash = hash
            .trim()
            .replace("#","");
        
        const $anchorComponent = $(`[data-anchor][id="${anchorHash}"]`); 
        
        if($anchorComponent.length > 0) {
            $("html, body")
            .stop()
            .animate(
                {
                scrollTop:
                    $anchorComponent.offset().top - 49
                },
                1000
            );
        }
      
    }

    function stickyAnchorSubmenu(position) {
        const $submenuAnchor = $('.cmp-submenu-anchor');

        $(window).scrollTop() >= position ? $submenuAnchor.addClass('--fixed') :  $submenuAnchor.removeClass('--fixed');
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

    function getLastParameter(path) {
        return path.substring(path.lastIndexOf('/') + 1).replace('.html?wcmmode=disabled', '').replace('-',' ');
    }

    function currentPage(){
        const url = window.location.href;

        $(".cmp-submenu__list").each(function(i,e) {
            $(e).find(".cmp-submenu__item").each(function(){
                if (url.toLowerCase().indexOf(removeAccents($(this).find("a").html().replaceAll(" ", "-").toLowerCase())) > -1) {
                    $(this).closest("li").addClass("--active");
                    $(this).closest("li").parent().parent().addClass("--active");
                }
            })
        });
    }

    function insertBorderItemMenuActive() {
        const $anchorComponent = $('[data-cmp-is="anchor"]');


        $anchorComponent.each(function() {

            if( ($(window).scrollTop() >= $(this).offset().top - 49) && ($(window).scrollTop() <= $(this).offset().top + 49) ) {

                $(`.cmp-submenu__item`).removeClass("--active");
                $(`.cmp-submenu__item[data-anchor="#${$(this).data('anchor')}"]`).addClass("--active");
                $('.cmp-submenu-anchor .cmp-submenu__list')
                .stop()
                .animate(
                    {
                    scrollLeft:
                       $(`.cmp-submenu__item[data-anchor="#${$(this).data('anchor')}"]`).data("left-position") - 16
                    },
                    1000
                );
            }

            currentPage();
        });
    }

    function setLeftPositionAnchor() {
       const $submenuItemAnchor = $(".cmp-submenu__item");
       $submenuItemAnchor.each(function() {
           $(this).attr('data-left-position', $(this).offset().left);
       });

       if ($submenuItemAnchor.length < 3 ) {
           $submenuItemAnchor.parent().addClass("--center");
       }
    }

    function setLeftPositionItemMenu() {
        $(".cmp-submenu__list").each(function(i,e) {
            console.log('position:', $(this).find(`.cmp-submenu__item.--active`).data("left-position"));

            $(this)
            .stop()
            .animate(
                {
                scrollLeft:
                   $(this).find(`.cmp-submenu__item.--active`).data("left-position") - 31
                },
                1000
            );
        });

    }


        currentPage();

        $controllerSubmenu.each(function() {

           if( $(this).hasClass('cmp-submenu-anchor') ) {

                $(this).find('.cmp-submenu__item a').click(function(e) {
                    e.preventDefault();
                    goToAnchor($(e.target).attr('href'));
                });

                const submenuPosition =  $('.cmp-submenu-anchor').offset().top;
                $(window).scroll(function() {
                   stickyAnchorSubmenu(submenuPosition);
                   insertBorderItemMenuActive();
                });

              
           }

            setLeftPositionAnchor();
            setLeftPositionItemMenu();

            //identify scroll direction to insert fixed class on header
            $(window).scroll(function(){
               
                const currentScroll = $(this).scrollTop();
                const navigationHeight = $('#header-container').length ?  $('#header-container').height() : 0;
                const submenuHeight =  $controllerSubmenu.length ?  $controllerSubmenu.height() : 0;
                const categorymenuHeight = $('.cmp-categorymenu').length ? $('.cmp-categorymenu').height() : 0;
        
                const navigationGroupHeight = navigationHeight + submenuHeight + categorymenuHeight;
        

                if(currentScroll > navigationGroupHeight) {
                    if (currentScroll > previousScroll){
                        $controllerSubmenu.removeClass('down');
                        $controllerSubmenu.addClass('up');
                    } else {
                        $controllerSubmenu.removeClass('up');
                        $controllerSubmenu.addClass('down');
                    }
                } else {
                    $controllerSubmenu.removeClass('down');
                    $controllerSubmenu.removeClass('up');
                }
              
                previousScroll = currentScroll;
            });
        });



    }
}(jQuery));



