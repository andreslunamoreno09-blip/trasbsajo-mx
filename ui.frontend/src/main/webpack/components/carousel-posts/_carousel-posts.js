(function ($) {
    "use strict";
    if ($('.cmp-carousel-posts').length){
    const $controllerPartners = $("[data-cmp-is='partners-component']");
    var selectors = {
        self: ".cmp-carousel-posts",
        carouselContainer: '.cmp-carousel-posts__container',
        search: ".cmp-carousel-posts__item",
    };
    
    var searchResultCMP = $(selectors.self);
    const langSelect = $('#header-language').find('.cmp-languagenavigation__dropbtn').data('lang');

    const dataAtribute = $(selectors.self)[0].dataset;

    const URL =  `${dataAtribute.endpointService}?fulltext=&limit=${dataAtribute.newsLength}&offset=0&tag=&lang=${langSelect}`;
    
    function formatDate(lang, date) {
        return new Date(date).toLocaleDateString(`${lang}-GB`, { month: 'short', day: 'numeric', year: 'numeric' });
    }

    $.get(URL, function (response) {

        $(response.data).each(function (i, data) {
            searchResultCMP.find(selectors.carouselContainer).append(
                '<div class="cmp-carousel-posts__item">'+
                '<div class="cmp-carousel-posts__image">'+
                `<a href="${data.path.replace("/content/enel-mx/mx", "")}"><img alt="Enel logo" loading="lazy" 
                src="${data.thumb ? data.thumb : '/content/dam/enel-mx/enel-search.png'}/jcr:content/renditions/cq5dam.thumbnail.319.319.png"></a>` +
			    '</div>'+
                '<div class="cmp-carousel-posts__link">'+
                `<span>${data.category}</span>`+
			    '</div>'+
			    '<div class="cmp-carousel-posts__title">'+
				`<a href="${data.path.replace("/content/enel-mx/mx", "")}"><h2>${data.title}</h2></a>`+
			    '</div>'+
			    '<div class="cmp-carousel-posts__link">'+
				`<span>${formatDate(langSelect, data.date)}</span>`+
			    '</div>'+
			    '</div>'
            );
        });

        if($controllerPartners.length > 0) {

        if(searchResultCMP.find(selectors.search).length <= 1) {
            searchResultCMP.addClass('--single-item');
        } else {
            searchResultCMP.find(selectors.carouselContainer).slick({
                arrows: true,
                speed: 300,
                slidesToShow: 4,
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



        let listTags = '';

        response.tags.forEach(tag => {
            listTags += `<li class="cmp-categorymenu__item"><a href="#"data-tag="${tag}">${tag}</a></li>`;

        });

        $('.cmp-categoryblog__list').append(listTags);

}});



    /**
    * External Lib Config
    */
    AOS.init({
        duration: 1000,
    });
}

})(jQuery);