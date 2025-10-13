(function ($) {
    "use strict";
    if ($('.cmp-blog').length) {
        var selectors = {
            self: ".cmp-search-result-blog",
            searchList: ".cmp-search-result-blog__list",
            categoryList: '.cmp-categoryblog__list',
            categoryItem: '.cmp-categoryblog__item',
            categoryInput: '.cmp-categoryblog__input',
            categoryInputLabelSelected: '.cmp-categoryblog__input-label-selected',
            inputIcon: '.cmp-categoryblog__input-icon > i',
            categoryMenuLink: '.cmp-categoryblog__menulink',

        };

        var searchResultCMP = $(selectors.self);
        var orderQuery = 'desc';
        var previousScroll = 0;
        const categoryMenuCMP = $(".cmp-categoryblog");
        const submenuCMP = $('.cmp-submenu');
        const navigationCMP = $('#header-container');
        const langSelect = $('#header-language').find('.cmp-languagenavigation__dropbtn').data('lang') || 'es';
        const endpointSearch = $('.cmp-blog').data('endpointsearch');
        const imageDefaultResult = searchResultCMP.data('image-default');

        const filterCategory = (searchResultCMP.data('category') || '').split('/').pop();
        function formatDate(lang, date) {
            return new Date(date).toLocaleDateString(`${lang}-GB`, { month: 'short', day: 'numeric', year: 'numeric' });
        }

        function toggleIconInput() {
            categoryMenuCMP.find(selectors.inputIcon).toggleClass('fa-chevron-down')
            categoryMenuCMP.find(selectors.inputIcon).toggleClass('fa-chevron-up')
        }

        function searchPages(category = '') {
            
            $.get(`/${endpointSearch}.blog.json?fulltext=&limit=0&offset=0&tag=${category}&lang=${langSelect}&orderby.sort=${orderQuery}`, function (response) {
                $('#cmp-search-result-blog-table').DataTable().clear().destroy();
                $('.cmp-categoryblog__result-query').text(response.total);
                $(response.data).each(function (i, data) {
                    searchResultCMP.find(selectors.searchList).append(
                        '<tr>' +
                        `<td class="cmp-search-result-blog__item" data-aos="fade-up" title="${data.title}">` +
                        `<a href="${data.path.replace("/content/enel-mx/mx", "")}">` +
                        '<div class="cmp-search-result-blog__image">' +
                        `<img loading="lazy" src="${data.thumb ? data.thumb : imageDefaultResult}/jcr:content/renditions/cq5dam.thumbnail.319.319.png" alt="Enel logo">` +
                        '</div>' +
                        '<div class="cmp-search-result-blog__content">' +
                        '<div class="cmp-search-result-blog__category">' +
                        `<span>${data.category}</span>` +
                        '</div>' +
                        '<div class="cmp-search-result-blog__title">' +
                        `<h2>${data.title}</h2>` +
                        '</div>' +
                        '<div class="cmp-search-result-blog__description">' +
                        `<p>${data.description}</p>` +
                        '</div>' +
                        '<div class="cmp-search-result-blog__date">' +
                        `<p>${formatDate(langSelect, data.date)}</p>` +
                        '</div>' +
                        '</div>' +
                        '</a>' +
                        '</td>' +
                        '</tr>'
                    );

                });

                let listTags = '';

                if ($('.cmp-categoryblog .cmp-categoryblog__item').length === 1) {
                    response.tags.forEach(tag => {
                        let classActive = '';
                        if (filterCategory && tag.name == filterCategory) {
                            categoryMenuCMP.find(selectors.categoryItem).removeClass("--active");
                            categoryMenuCMP.find(selectors.categoryInputLabelSelected).text(tag.title);
                            classActive = '--active';
                        }
                        listTags += `<li class="cmp-categoryblog__item ${classActive}"><a href="${tag.path.replace("/content/enel-mx/mx", "")}">${tag.title}</a></li>`;

                    });

                    $('.cmp-categoryblog .cmp-categoryblog__list').append(listTags);
                }

                const pageLength = +$('.cmp-blog').data('pagelength');
                if (pageLength <= response.total) {
                    $('#cmp-search-result-blog-table').DataTable({
                        pagingType: 'simple_numbers',
                        pageLength,
                        info: false,
                        searching: false,
                        lengthChange: false,
                        destroy: true,
                        order: [],
                        language: {
                            paginate: {
                                previous: '<i class= "fa fa-chevron-left" ></i>',
                                next: '<i class="fa fa-chevron-right"></i>'
                            }
                        }
                    });
                }

                AOS.init({
                    duration: 1000,
                });
            });
        }

        function openCategoryMenu() {
            categoryMenuCMP.find(selectors.categoryList).toggleClass('active');
            toggleIconInput();
        }

        function removeAccents(strAccents) {
            var strAccents = strAccents.split('');
            var strAccentsOut = [];
            var strAccentsLen = strAccents.length;
            var accents = "ÀÁÂÃÄÅàáâãäåÒÓÔÕÕÖØòóôõöøÈÉÊËèéêëðÇçÐÌÍÎÏìíîïÙÚÛÜùúûüÑñŠšŸÿýŽž";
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

        function currentPage() {
            const url = window.location.href;
            categoryMenuCMP.find(selectors.categoryList).each(function (i, e) {
                $(e).find(selectors.categoryItem).each(function () {
                    if (url.toLowerCase().indexOf(removeAccents($(this).find("a").html().replaceAll(" ", "-").toLowerCase())) > -1) {
                        categoryMenuCMP.find(selectors.categoryItem).removeClass("--active");
                        categoryMenuCMP.find(selectors.categoryInputLabelSelected).html($(this).find("a").html());
                        $(this).closest("li").addClass("--active");
                        $(this).closest("li").parent().parent().addClass("--active");
                    }
                })
            });
        }

        $('.cmp-sortblog .cmp-categoryblog__item').on('click', function (e) {
            e.preventDefault();
            const category = $('.cmp-categoryblog .cmp-categoryblog__item.--active').data('tag');
            $('.cmp-categoryblog .cmp-search-result-blog__item').parent().remove();
            orderQuery = $(this).data('sortby');
            searchPages(category);
            const categoryMenuCMP = $(".cmp-sortblog"),
                titleCategory = $(this).data('titlecategory');

            categoryMenuCMP.find(selectors.categoryItem).removeClass("--active");
            categoryMenuCMP.find(selectors.categoryInputLabelSelected).text(titleCategory);

            $(this).closest("li").addClass("--active");
            $(this).closest("li").parent().parent().addClass("--active");
        });

        //close category list when click out  
        $('html').click(function (event) {
            if ($(".cmp-sortblog").find('.cmp-categoryblog__list').hasClass('active')) {
                if ($(event.target).closest('.cmp-sortblog .cmp-categoryblog__input', '.cmp-sortblog .cmp-categoryblog__list').length === 0) {
                    $(".cmp-sortblog").find('.cmp-categoryblog__list').removeClass('active');
                    $(".cmp-sortblog").find(selectors.inputIcon).toggleClass('fa-chevron-down')
                    $(".cmp-sortblog").find(selectors.inputIcon).toggleClass('fa-chevron-up')
                }
            }
        });

        //close category list when click out 
        $('html').click(function (event) {
            if (categoryMenuCMP.find(selectors.categoryList).hasClass('active')) {
                if ($(event.target).closest(selectors.categoryInput, selectors.categoryList).length === 0) {
                    categoryMenuCMP.find(selectors.categoryList).removeClass('active');
                    toggleIconInput();
                }
            }
        });

        //click function to open category list
        categoryMenuCMP.find(selectors.categoryInput).click(function () {
            openCategoryMenu();
        });

        $(".cmp-sortblog").find(selectors.categoryInput).click(function () {
            $(".cmp-sortblog").find(selectors.categoryList).toggleClass('active');
            $(".cmp-sortblog").find(selectors.inputIcon).toggleClass('fa-chevron-down')
            $(".cmp-sortblog").find(selectors.inputIcon).toggleClass('fa-chevron-up')
        });

        //identify scroll direction to insert fixed class on header
        $(window).scroll(function () {
            const currentScroll = $(this).scrollTop();
            const navigationHeight = navigationCMP.length ? navigationCMP.height() : 0;
            const submenuHeight = submenuCMP.length ? submenuCMP.height() : 0;
            const categorymenuHeight = categoryMenuCMP.length ? categoryMenuCMP.height() : 0;
            const navigationGroupHeight = navigationHeight + submenuHeight + categorymenuHeight;

            if (currentScroll > navigationGroupHeight) {
                if (currentScroll > previousScroll) {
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

        function calcRightCategories() {
            var position = $('.cmp-categoryblog__input-icon').position();
            const fullWidthWindow = $(window).width();
            const rightCategories = fullWidthWindow - position.left - 25;
            $('.cmp-categoryblog__list').first().css('right', rightCategories + 'px');
        }

        $(window).resize(calcRightCategories);

        currentPage();
        searchPages(filterCategory);
        calcRightCategories()

        /**
        * External Lib Config
        */

    }

})(jQuery);
