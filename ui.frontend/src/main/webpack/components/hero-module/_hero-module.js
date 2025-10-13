
(function () {
    "use strict";

    const $controllerHeroModule = $("[data-cmp-is='hero-module']");
    const heroModuleMobileCMP = $(".cmp-hero-module__mobile");
    var previousScroll = 0;

    if ($controllerHeroModule.length > 0) {

        /**
         * Init Functions
         */

        function goToAnchor(hash) {
            const anchorHash = hash
                .trim()
                .replace("#", "");

            const $anchorComponent = $(`[data-cmp-is="elevator-pich-item"][id="${anchorHash}"]`);

            if ($anchorComponent.length > 0) {
                $("html, body")
                    .stop()
                    .animate(
                        {
                            scrollTop:
                                $anchorComponent.offset().top
                        },
                        1000
                    );
            }

        }

        function fixMenuAnchor() {
            const heroModuleComponent = $("[data-hero-module-desktop]");
            const valuePaddingInitialComponent = 130;
            if($(window).scrollTop()  > (heroModuleComponent.offset().top + heroModuleComponent.height() + valuePaddingInitialComponent)) {
                $("[data-hero-module-mobile]").addClass("--open");

                const currentScroll = $(window).scrollTop();

                if (currentScroll > previousScroll) {
                    heroModuleMobileCMP.removeClass('up');
                } else {
                    heroModuleMobileCMP.addClass('up');
                }
    
                previousScroll = currentScroll;
            } else {
                $("[data-hero-module-mobile]").removeClass("--open");
                heroModuleMobileCMP.removeClass('up');
            }
        }

        function insertBorderItemMenu() {
            const $elevatorPichItem = $('.cmp-elevator-pich-item');



            $elevatorPichItem.each(function () {

                if (($(window).scrollTop() >= $(this).offset().top - 60)) {

                    console.log($(this));
                    $(`.cmp-hero-module__item`).removeClass("--active");
                    $(`.cmp-hero-module__item[data-anchor="#${$(this).attr('id')}"]`).addClass("--active");
                    $('.cmp-hero-module__list')
                        .stop()
                        .animate(
                            {
                                scrollLeft:
                                    $(`.cmp-hero-module__item[data-anchor="#${$(this).attr('id')}"]`).data('left') - 30
                            },
                            1000
                        );

                    console.log('scrollleft: ', $(`.cmp-hero-module__item[data-anchor="#${$(this).attr('id')}"]`).offset().left + $(`.cmp-hero-module__item[data-anchor="#${$(this).attr('id')}"]`).width());
                }

            });
        }

        $controllerHeroModule.each(function () {

            /**
             * Component Settings
            */
        

            /**
             * Event Listeners
             */

            $(this).find('.cmp-hero-module__item--link a').click(function (e) {
                e.preventDefault();
                goToAnchor($(e.target).attr('href'));
            });

            $(this).find('.cmp-hero-module__item a').click(function (e) {
                e.preventDefault();
                goToAnchor($(e.target).attr('href'));
            });

        });

        $(window).scroll(function () {
            fixMenuAnchor();
            insertBorderItemMenu();
        });

        /**
         * External Lib Config
         */

        AOS.init({
            duration: 1000,
        });

    }

    $('.cmp-hero-module__item').each(function(){
        $(this).data('left', $(this).offset().left);
    });
}());



