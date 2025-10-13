(function($){
    "use strict";

    const $controllerSpacer = $("[data-cmp-is='spacer']");

    if($controllerSpacer.length > 0) {

        $controllerSpacer.ready(function() {
    
            $controllerSpacer.each((i, e) => {
    
                const spacerValue = $(window).width() > '768' ?  $(e).data("spacer-desktop") : $(e).data("spacer-mobile") ;
                $(e).css("padding-bottom", spacerValue);
    
            });
    
        });  
    }
})(jQuery)



