
(function($){
    'use strict';
    

    var selectors = {
        self : '.cmp-jobresult',
        jobFilter: '.cmp-jobfilter',
        //jobFilterCategory: '.cmp-jobfilter__input--select[name="category"]',
        jobFilterField: '.cmp-jobfilter__filter-list',
        jobFilterFieldWrapper: '.cmp-jobfilter__filter-wrapper',
        jobFilterItemValue: '.cmp-jobfilter__filter-item input[type="radio"][name="checkbox-filterfield"]:checked',
        jobFieldSelect: '.cmp-jobfilter__input--select',
        jobFilterSelectIcon: '.cmp-jobfilter__input--select-icon > i',
        jobFilterApplyBtn: '.cmp-jobfilter__filter-button.apply',
        jobFilterRestartBtn: '.cmp-jobfilter__filter-button.restart',
        jobFilterSpan: '.cmp-jobfilter__input--select-span span',
        jobResult : '.cmp-jobfilter__result',
        jobList: '.cmp-jobresult__list',
        jobItem: '.cmp-jobresult__item',
        jobCountry: '.cmp-jobresult__category span a',
        seemore: '.cmp-jobresult__seemore a',
        noresult: '.cmp-jobresult__no-results'
    };

    const jobresultCMP = $(selectors.self);
    const jobfilterCMP = $(selectors.jobFilter);
    const initialCountry = 'Mexico';
    const initialField = '';
    var offset = 0;
    const langSelect = $('#header-language').find('.cmp-languagenavigation__dropbtn').data('lang');

    if(jobresultCMP.length > 0) {

        function requestJobOffer(country, jobtitle) {
            ///content/enel-mx/mx/es/jcr:content.jobOffer.json?country=Spain&field=Infrastructure%20and%20Networks&limit=5&offset=10
            $.ajax({
                url: `/content/enel-mx/mx/es/jcr:content.jobOffer.json?country=${country && country !== 'all' ? country : ''}&field=${jobtitle && jobtitle !== 'all' ? jobtitle : ''}&limit=5&offset=${offset}`,
                dataType: 'json',
                beforeSend: function(){
                    $('.cmp-loading').removeClass('hide');
                },
                success: function(req){
                    //check if result is more than 1, to set plural in label
                    req.count <= 1 ? jobfilterCMP.find(selectors.jobResult).html(`<span>${req.count} ${ langSelect === 'es' ? "resultado" : "result"  }</span>`) : jobfilterCMP.find(selectors.jobResult).html(`<span>${req.count} ${ langSelect === 'es' ? "resultados" : "results"  }</span>`);
                    if(req.items.length > 0) {
                        //check if have no results
                        jobresultCMP.find(selectors.noresult).hide();
                    //check if has minus then 4 items, removing see more button
                        req.items.length > 4 ? jobresultCMP.find(selectors.seemore).parent().show() : jobresultCMP.find(selectors.seemore).parent().hide(); 
                    //each items to mount list
                        $(req.items).each(function(index,job){
                            jobresultCMP.find(selectors.jobList).append(
                            '<li class="cmp-jobresult__item" data-aos="fade-up">'+
                                '<div class="cmp-jobresult__item--content">'+
                                    '<div class="cmp-jobresult__category">'+
                                        `<span>México</span>`+
                                    '</div>'+
                                    '<div class="cmp-jobresult__title">'+
                                        `<h2><a href="${$(job)[0].pagePath}">${$(job)[0].jobTitle}</a></h2>`+
                                    '</div>'+
                                    '<div class="cmp-jobresult__description">'+
                                        `<p>${truncateText($(job)[0].jobDescription, 200)}</p>`+
                                    '</div>'+
                                    '<div class="cmp-jobresult__date">'+
                                    `<span>${new Date($(job)[0].openDate).toLocaleDateString('en-GB', { day: 'numeric', month: 'short', year: 'numeric' })}</span>`+
                                    '</div>'+
                                '</div>'+
                            ' <div class="cmp-jobresult__link">'+
                                ` <a href="${$(job)[0].pagePath}" target="_blank">${langSelect === 'es' ? 'Postúlate' : 'Apply'}</a>`+
                                '<span class="cmp-jobresult__link-icon"></span>'+
                            ' </div>'+
                        ' </li>'
                            );
                        });
                    } else {
                        jobresultCMP.find(selectors.noresult).show();
                        jobresultCMP.find(selectors.seemore).parent().hide();
                    }
                },
                complete: function (){
                    setTimeout(() => {
                        $('.cmp-loading').addClass('hide');
                    }, 500);
                }
            });
        }

        function mountJobFilter() {
            $.ajax({
                url: `/content/enel-mx/mx/es/jcr:content.jobOffer.json`,
                dataType: 'json',
                success: function(req){
                    //mount select option category
                    // $(req.countries).each(function(index,country){
                    //     jobfilterCMP.find(selectors.jobFilterCategory).append(
                    //         $('<option>', {
                    //             value: country,
                    //             text: country
                    //         })
                    //     );
                    // });
            
                    //mount select items professional area
                    $(req.fields).each(function(index,field){
                        jobfilterCMP.find(selectors.jobFilterField).append(
                            '<li class="cmp-jobfilter__filter-item">'+
                                `<span>${ field }</span>`+
                                `<input class="cmp-jobfilter__filter-item-filterfield" type="radio" role="radio" value="${ field }" name="checkbox-filterfield">`+
                            '</li>'
                        );
                    });
                }
            });
        }

        function truncateText(text,maxLength){
            return text.substring(0,maxLength) + '...';
        }

        mountJobFilter();
        requestJobOffer(initialCountry, initialField);

        // jobfilterCMP.find(selectors.jobFieldSelects).change(function(){
        //     offset = 0;
        //     jobresultCMP.find(selectors.jobList).html('');
        //     requestJobOffer(initialCountry, jobfilterCMP.find(selectors.jobFilterField).val());
        // });

        jobfilterCMP.find(selectors.jobFilterApplyBtn).click(function(e) {
            e.preventDefault();
            jobresultCMP.find(selectors.jobList).html('');
            requestJobOffer(initialCountry, jobfilterCMP.find(selectors.jobFilterItemValue).val());
            jobfilterCMP.find(selectors.jobFilterFieldWrapper).toggleClass('hidewrapper');
            jobfilterCMP.find(selectors.jobFilterSpan).html(jobfilterCMP.find(selectors.jobFilterItemValue).val());
            $(".cmp-jobfilter__filter-item").removeClass('active');
            jobfilterCMP.find(selectors.jobFilterItemValue).parent().addClass('active');
        });

        jobfilterCMP.find(selectors.jobFilterRestartBtn).click(function(e) {
            e.preventDefault();
            jobresultCMP.find(selectors.jobList).html('');
            requestJobOffer(initialCountry, initialField);
            jobfilterCMP.find(selectors.jobFilterFieldWrapper).toggleClass('hidewrapper');
            jobfilterCMP.find(selectors.jobFilterItemValue).each(function() {
                $(this).checked = false;
            });
        });

        jobresultCMP.find(selectors.seemore).click(function(e){
            e.preventDefault();
            offset += 5;
            if(jobfilterCMP.find(selectors.jobFilterField).val()) {
                requestJobOffer(initialCountry,jobfilterCMP.find(selectors.jobFilterItemValue).val());
            } else {
                requestJobOffer(initialCountry,initialField);
            }
        
        });

        jobfilterCMP.find(selectors.jobFieldSelect).click(function(){
            jobfilterCMP.find(selectors.jobFilterFieldWrapper).toggleClass('hidewrapper');
            jobfilterCMP.find(selectors.jobFilterSelectIcon).toggleClass('fa-chevron-down');
            jobfilterCMP.find(selectors.jobFilterSelectIcon).toggleClass('fa-chevron-up');
        });

        if(langSelect === "en") {
            $(".cmp-jobresult__morejobs a").attr("href", "https://www.enel.com/careers/job-openings?");
        }

        AOS.init({
            duration: 1000,
        });
    }

})(jQuery);