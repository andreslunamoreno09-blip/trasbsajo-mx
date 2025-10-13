(function(){
    "use strict";

    const $controller_main_nav = $("[data-cmp-is='main-navigation']");

    if($controller_main_nav.length > 0) {
        let searchBtn = document.querySelectorAll('.cmp-main-nav__search');
        const crossIcon = document.querySelectorAll('.cross');

        searchField();
        menuResponsive();
        dropdown();
        currentPage();

        function searchField(){
            let hiddenArea = document.querySelector('.cmp-main-nav__text');
            let input = document.querySelectorAll('.cmp-main-nav__input');

            searchBtn[0].addEventListener('click', function(e) {
                hiddenArea.classList.toggle("hide");
                input[0].classList.toggle("hide");
            });

            crossIcon[0].addEventListener('click', function(e) {
                hiddenArea.classList.toggle("hide");
                input[0].classList.toggle("hide");
            });
        }

        function menuResponsive(){
            let hamButton = document.querySelector('.container-bars');
            let bars = document.querySelectorAll('div[class^="bar"]');
            let menu = document.querySelector('.cmp-main-nav__mobile-menu');
            let logo = document.querySelector('.cmp-main-nav__mobile > .cmp-main-nav__logo');
            let search = document.querySelector('.cmp-main-nav__mobile > .cmp-main-nav__search');
            let wrapper = document.querySelector('.cmp-main-nav__mobile-wrapper');
            let windSize = document.querySelector('.cmp-main-nav__mobile');
            let body = document.querySelector('body');

            hamButton.addEventListener('click', function() {
                for (let i=0; i< bars.length; i++){
                    bars[i].classList.toggle("change");
                }

                logo.classList.toggle("hide");
                search.classList.toggle("hide");
                windSize.classList.toggle("column");
                wrapper.classList.toggle("opened");
                body.classList.toggle("fixed-position");

                menu.style.cssText+='flex-direction: column;align-items: flex-start;justify-content: center;';
            });

            searchBtn[1].addEventListener('click', function(e) {
                input[1].classList.toggle("hide");
                logo.classList.toggle("hide");
                search.classList.toggle("hide");
                menu.classList.toggle("hide");
            });

            crossIcon[1].addEventListener('click', function(e) {
                input[1].classList.toggle("hide");
                logo.classList.toggle("hide");
                search.classList.toggle("hide");
                menu.classList.toggle("hide");
            });
        }

        function dropdown(){
            let dropdownItems = document.querySelector('.cmp-main-nav__dropdown-content').children;
            for(let i=0; i<dropdownItems.length; i++){
                dropdownItems[i].addEventListener('click', function(e) {
                    clearAll();
                    dropdownItems[i].classList.toggle("select");
                });
            }
        }

        function clearAll(){
            for(let i=0; i<dropdownItems.length; i++){    
                dropdownItems[i].classList.remove("select");
            }
        }

        function currentPage(){
            let url = window.location.href;
            let elements = $controller_main_nav.find(".cmp-navigation__group");

            elements.each(function(i, elements){
                $(elements).find('.cmp-navigation__item').each(function() {
                    if(url.toLowerCase().indexOf($(this).find('a').html().toLowerCase()) > -1){
                        $(this).addClass("--active");
                    }
                });


                //console.log("elements: ", $(this).find('a').html());
               
            })
        }
    
    }

}());

