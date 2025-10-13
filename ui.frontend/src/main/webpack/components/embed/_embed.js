(function () {
    "use strict"

    var selectors = {
        self: '.cmp-embed'
    };

    const embedCMP = $(selectors.self);


    setTimeout(() => {

        embedCMP.each(function () {

            $(this).find('.able-left-controls').each(function (i, e) {
                $(e).addClass(`able-index-${i}`);
            });

            $(this).find('.able-right-controls').each(function (i, e) {
                $(e).addClass(`able-index-${i}`);
            });

            $(this).resize();
        });

    }, 4000);


})(jQuery);



