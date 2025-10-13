
// (function(){
//     "use strict";

//     const $controller_submenu = $("[data-cmp-is='submenu']");
    
//     if($controller_submenu.length > 0) {

//         currentPage();

//         $controller_submenu.each(function() {

//            if( $(this).hasClass('cmp-submenu-anchor') ) {

//                 $(this).find('.cmp-submenu__item a').click(function(e) {
//                     e.preventDefault();
//                     goToAnchor($(e.target).attr('href'));
//                 });

//                 const submenuPosition =  $('.cmp-submenu-anchor').offset().top;
//                 $(window).scroll(function() {
//                    stickyAnchorSubmenu(submenuPosition);
//                    insertBorderItemMenuActive();
//                 });

              
//            }

//            $(document).ready(function() {
//                 setLeftPositionAnchor();
//                 setLeftPositionItemMenu();
//             });
//         });


//         function goToAnchor(hash) {
//             const anchorHash = hash
//                 .trim()
//                 .replace("#","");
            
//             const $anchorComponent = $(`[data-anchor][id="${anchorHash}"]`); 
            
//             if($anchorComponent.length > 0) {
//                 $("html, body")
//                 .stop()
//                 .animate(
//                     {
//                     scrollTop:
//                         $anchorComponent.offset().top - 49
//                     },
//                     1000
//                 );
//             }
          
//         }

//         function stickyAnchorSubmenu(position) {
//             const $submenuAnchor = $('.cmp-submenu-anchor');

//             $(window).scrollTop() >= position ? $submenuAnchor.addClass('--fixed') : $submenuAnchor.removeClass('--fixed');

//         }

//         function insertBorderItemMenuActive() {
//             const $anchorComponent = $('[data-cmp-is="anchor"]');


//             $anchorComponent.each(function() {

//                 if( ($(window).scrollTop() >= $(this).offset().top - 49) && ($(window).scrollTop() <= $(this).offset().top + 49) ) {

//                     $(`.cmp-submenu__item`).removeClass("--active");
//                     $(`.cmp-submenu__item[data-anchor="#${$(this).data('anchor')}"]`).addClass("--active");
//                     $('.cmp-submenu-anchor .cmp-submenu__list')
//                     .stop()
//                     .animate(
//                         {
//                         scrollLeft:
//                            $(`.cmp-submenu__item[data-anchor="#${$(this).data('anchor')}"]`).data("left-position") - 16
//                         },
//                         1000
//                     );
//                 }

//                 currentPage();
//             });
//         }

//         function setLeftPositionAnchor() {
//            const $submenuItemAnchor = $(".cmp-submenu__item");
//            $submenuItemAnchor.each(function() {
//                $(this).attr('data-left-position', $(this).offset().left);
//            });

//            if ($submenuItemAnchor.length < 3 ) {
//                $submenuItemAnchor.parent().addClass("--center");
//            }
//         }

//         function setLeftPositionItemMenu() {
//             alert('teste');
//             let url = window.location.href;
//             console.log('last parameter', getLastParameter(url));
//             $('.cmp-submenu .cmp-submenu__list')
//             .stop()
//             .animate(
//                 {
//                 scrollLeft:
//                    $(`.cmp-submenu__item[data-name="${getLastParameter(url)}"]`).data("left-position") - 16
//                 },
//                 1000
//             );
//         }

//         function currentPage(){
//             let url = window.location.href;

//             $(".cmp-submenu__list").each(function(i,e) {
//                 $(e).find(".cmp-submenu__item").each(function(){
//                     if (url.toLowerCase().indexOf(remove_accents($(this).find("a").html().replaceAll(" ", "-").toLowerCase())) > -1) {
//                         $(this).closest("li").addClass("--active");
//                         $(this).closest("li").parent().parent().addClass("--active");
//                     }
//                 })
//             });
//         }

//         function remove_accents(strAccents) {
//             var strAccents = strAccents.split('');
//             var strAccentsOut = new Array();
//             var strAccentsLen = strAccents.length;
//             var accents =    "ÀÁÂÃÄÅàáâãäåÒÓÔÕÕÖØòóôõöøÈÉÊËèéêëðÇçÐÌÍÎÏìíîïÙÚÛÜùúûüÑñŠšŸÿýŽž";
//             var accentsOut = "AAAAAAaaaaaaOOOOOOOooooooEEEEeeeeeCcDIIIIiiiiUUUUuuuuNnSsYyyZz";
//             for (var y = 0; y < strAccentsLen; y++) {
//                 if (accents.indexOf(strAccents[y]) != -1) {
//                     strAccentsOut[y] = accentsOut.substr(accents.indexOf(strAccents[y]), 1);
//                 } else
//                     strAccentsOut[y] = strAccents[y];
//             }
//             strAccentsOut = strAccentsOut.join('');
        
//             return strAccentsOut;
//         }

//         function getLastParameter(path) {
//             return path.substring(path.lastIndexOf('/') + 1);
//         }
//     }
// }());



