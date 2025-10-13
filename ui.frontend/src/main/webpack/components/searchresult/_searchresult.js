


(function ($) {
    "use strict";
    var selectors = {
        self: ".cmp-search-result",
        searchBar: ".cmp-search__bar",
        searchInput: ".cmp-search__search",
        searchList: ".cmp-search-result__list",
        searchItem: ".cmp-search-result__item",
        searchResult: ".cmp-search-result__result > span",
        searchNoResult: ".cmp-search-result__noresult",
        btnSeeMore: ".cmp-search-result__seemore",
    };
    var searchResultCMP = $(selectors.self);
    var offset = 0;
    const valueToIncrementOffset = 4;
    const langSelect = $('#header-language').find('.cmp-languagenavigation__dropbtn').data('lang');
    const imageDefaultResult = searchResultCMP.data('image-default');

    if (searchResultCMP.length) {

        function fetchResultList() {
            const searchParams = new URLSearchParams(window.location.search);
            const searchKeyFilter = searchParams.get("fulltext");
            const searchSetParams = `.search.json?fulltext=${searchKeyFilter}&limit=${valueToIncrementOffset}&offset=${offset}`;
            const baseURL = searchResultCMP.data('path') + searchSetParams;

            searchResultCMP.find(selectors.searchBar + " .cmp-search__input").val(searchKeyFilter);

            $.get(baseURL, function (req) {

                if (req.total === 0) {
                    //no results

                    langSelect === 'es' ? searchResultCMP.find(selectors.searchResult).text(`0 Resultados`) : searchResultCMP.find(selectors.searchResult).text(`0 results`);
                    searchResultCMP.find(selectors.searchNoResult).removeClass('hide');
                } else {
                    if (req.total > 1) {
                        if (langSelect === 'es') {
                            searchResultCMP.find(selectors.searchResult).text(`${req.total} resultados`)
                        } else {
                            searchResultCMP.find(selectors.searchResult).text(`${req.total} results`)
                        }

                        searchResultCMP.find(selectors.searchNoResult).addClass('hide');

                    }
                };

                $(req.data).each(function (i, data) {
                    searchResultCMP.find(selectors.searchList).append(
                        `<li class="cmp-search-result__item" data-aos="fade-up" title="${data.title}">` +
                        `<a href="${data.path.replace("/content/enel-mx/mx", "")}">` +
                        '<div class="cmp-search-result__image">' +
                        `<img src="${data.thumb ? data.thumb : imageDefaultResult}" alt="Enel logo">` +
                        '</div>' +
                        '<div class="cmp-search-result__content">' +
                        '<div class="cmp-search-result__category">' +
                        `<span>${langSelect === 'es' ? "Página" : "Page"}</span>` +
                        '</div>' +
                        '<div class="cmp-search-result__title">' +
                        `<h2>${data.title}</h2>` +
                        '</div>' +
                        '<div class="cmp-search-result__description">' +
                        `<p>${data.description}</p>` +
                        '</div>' +
                        '</div>' +
                        '</a>' +
                        '</li>'
                    );
                });
                if (offset >= (req.total - valueToIncrementOffset)) {
                    searchResultCMP.find(selectors.btnSeeMore).hide();
                    if (offset == (req.total - valueToIncrementOffset)) {
                        searchResultCMP.find(selectors.btnSeeMore).hide();
                    }
                }
            });
        }

        /**
        * Init Functions
        */

        fetchResultList();

        /**
         * Component Settings
        */

        searchResultCMP.find(selectors.searchBar).addClass("--searchresult");
        searchResultCMP.find(selectors.searchInput).addClass("hide");

        /**
        * Event Listeners
        */
        searchResultCMP.find(selectors.btnSeeMore).click(function () {
            offset += valueToIncrementOffset;
            fetchResultList();
        });

        /**
        * External Lib Config
        */
        AOS.init({
            duration: 1000,
        });

    }
})(jQuery);
