(function($){
    const $controllerPartners = $("[data-cmp-is='partners-component']");
    var selectors = {
        self: '.cmp-carousel-component',
        carouselContainer: '.cmp-carousel-component__container',
        carouselItem: '.cmp-carousel-component__item'
    }

    const carouselCMP = $(selectors.self);

    if($controllerPartners.length > 0) {

        /**
         * Init Functions
         */

            /**
             * Component Settings
            */

            if(carouselCMP.find(selectors.carouselItem).length <= 1) {
                carouselCMP.addClass('--single-item');
            } else {
                carouselCMP.find(selectors.carouselContainer).slick({
                    centerMode: true,
                    centerPadding: '100px',
                    arrows: true,
                    speed: 300,
                    slidesToShow: 3,
                    slidesToScroll: 1,
                    prevArrow:"<img class='a-left control-c prev slick-prev' src='/content/dam/enel-mx/conoce-enel-mx/arrow-left.png'>",
                    nextArrow:"<img class='a-right control-c next slick-next' src='/content/dam/enel-mx/conoce-enel-mx/arrow-right.png'>",
                    responsive: [
                        {
                            breakpoint: 768,
                            settings: {
                                centerMode: false,
                                slidesToShow: 1,
                                dots: true
                            }
                        }
                    ] 
                });
            }

            /**
             * Event Listeners
             */
            
        /**
        * External Lib Config
        */

        AOS.init({
            duration: 1000,
        });
    }

})(jQuery);

