(function ($) {
  "use strict";
  var selectors = {
    self: ".cmp-search",
    searchBtn: ".cmp-search__search",
    searchInputBtn: ".cmp-search__inputsearch",
    clearBtn: ".cmp-search__clear-icon",
    searchBar: ".cmp-search__bar",
    headerContainer: "#header-container",
    navigation: ".navigation",
    languagenavigation: ".languagenavigation",
    inputSearch: ".cmp-search__input",
    form: ".cmp-search__form",
    imageLogo: ".cmp-image__image"
    
  };
  var searchCMP = $(selectors.self);
  var headerCMP = $(selectors.headerContainer);
  const mobileRes = 1023;

  function isMobile(){
    return $(window).width() <= mobileRes;
  }

  searchCMP.each(function() {
    $(this).find(selectors.searchBtn).click(() => {
      $(this).closest("div").addClass("seachbar-show");
      $(selectors.headerContainer).find(selectors.navigation).hide();
      $(selectors.headerContainer).find(selectors.languagenavigation).hide();
      $(this).find(selectors.searchBar).show();
      $(this).find(selectors.inputSearch).focus();
      $('html, body').addClass('overlay-search');
    });
  
    $(this).find(selectors.clearBtn).click(() => {
      $(this).closest("div").removeClass("seachbar-show");
      $(selectors.headerContainer).find(selectors.navigation).show();
      !isMobile() ? $(selectors.headerContainer).find(selectors.languagenavigation).show() : '';
      $(this).find(selectors.searchBar).hide();
      $(this).find(selectors.form).trigger("reset");
      $('html, body').removeClass('overlay-search');
    });
   
    $(this).find(selectors.inputSearch).keyup((e) => {
      if(e.keyCode == 13){
        $(e.target).closest(selectors.form).submit();
      }
    });

    $(this).find(selectors.searchInputBtn).click(function(e){
      $(e.target).closest(selectors.form).submit();
    });
  });
})(jQuery);
