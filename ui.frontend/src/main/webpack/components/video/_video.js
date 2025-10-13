
(function(){
    "use strict";

    var selectors = {
        self: '.cmp-video',
        videoList: '.cmp-video__list',
        form: '.cmp-form',
        formSubmit: '.cmp-form-button[name="input-submit"]'
    };

    const videoCMP = $(selectors.self);
    const formCMP = $(selectors.form);
    const langSelect = $('#header-language').find('.cmp-languagenavigation__dropbtn').data('lang');

    if(videoCMP.length > 0) {


        function checkToken(){
            return localStorage.getItem("allowVideosMEM");
        }

        function alreadySentForm() {
            
            if( checkToken() ) {
               formCMP.find(selectors.formSubmit).attr("disabled", true);
               formCMP.find(selectors.formSubmit).addClass("--disable");
            } 
         
        }

        function mountBlockVideoList(data) {
            $(data.entities).each(function(index,video){

                videoCMP.find(selectors.videoList).append(
                    '<div class="cmp-video__item" data-aos="fade-up">'+
                       '<div class="cmp-video__image">'+
                            `<img src="${ video.properties.elements.image.value }" alt="${ video.properties.elements.description.value }">`+
                       '</div>'+
                        '<div class="cmp-video__title">'+
                            `<h2>${ langSelect === 'en' && video.properties.elements.description.variations.en ?  video.properties.elements.description.variations.en.value : video.properties.elements.description.value }</h2>`+
                        '</div>'+
                    '</div>'
                );
            });
        }

        function mountVideoList(data) {
            
            $(data.entities).each(function(index,video){
                
                videoCMP.find(selectors.videoList).append(
                    '<div class="cmp-video__item" data-aos="fade-up">'+
                       '<div class="cmp-video__video">'+
                       `<video poster="${ video.properties.elements.image.value }" controls="controls">`+
                           `<source src="${  langSelect === 'en' && video.properties.elements.video.variations.en ? video.properties.elements.video.variations.en.value : video.properties.elements.video.value }" type="video/mp4"  />`+
                        '</video>'+
                       '</div>'+
                        '<div class="cmp-video__title">'+
                            `<h2>${ langSelect === 'en' && video.properties.elements.description.variations.en ?  video.properties.elements.description.variations.en.value : video.properties.elements.description.value }</h2>`+
                        '</div>'+
                    '</div>'
                );
            });
        }

        function fetchVideoList() {

            const BASE_URL = "/api/assets/enel-mx/content-fragment/videos.json";

            $.get(BASE_URL, function(data) {
                !checkToken() ? mountBlockVideoList(data) : mountVideoList(data);
            });
        }

        function getPermissionVideo() {

            if(!checkToken()) {
                $('#videos-form').submit();
            } 

        }

        function validateFields() {
            let isValid = false;
            $('input[required]').each(function() {
                if(isValid) {
                    return isValid;
                }
                isValid = $.trim($(this).val()).length > 0;
            });
            return isValid;
        }

        videoCMP.each(function() {
            alreadySentForm();
            fetchVideoList();
            validateFields();

           formCMP.find(selectors.formSubmit).click(function(){
                if(validateFields()) {
                    getPermissionVideo();
                } 
            });
        });

        if(localStorage.getItem("allowVideosMEM")) {
            $("#videos-form").hide();
        }
     
    }
}());



