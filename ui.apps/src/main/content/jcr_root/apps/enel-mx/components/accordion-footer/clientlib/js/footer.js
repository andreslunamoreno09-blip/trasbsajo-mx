$controller_footer = $("[data-cmp-is='footer']");

if($controller_footer.length > 0) {
  let accordionItems = document.querySelectorAll('.accordion-title');
  let allContent = document.querySelectorAll('.cmp-footer__links-text--vertical, .cmp-footer__links-text--horizontal');
  let chevron = document.querySelectorAll('.chevron-footer');
  let externalLink = $('.cmp-footer__links-text--horizontal a');
  let flag = document.querySelector('.language-flag a');
  let shadow = document.querySelector('.cmp-footer__shadow');
  let popover = document.querySelector('.popover');

  externalLink.each(function(){
    $(this).attr("target", "_blank");
  });

  for (let i = 0; i < accordionItems.length; i++) {
    accordionItems[i].addEventListener('click', function() {

      var setClasses = !this.classList.contains('active');

      for (let i=0; i<accordionItems.length; i++){
          allContent[i].classList.remove("show");
          allContent[i].classList.remove("open-accordion");
          accordionItems[i].classList.remove("active");
          chevron[i].style.cssText='transform: rotate(0deg);transition: transform .3s linear';

          let children = allContent[i].children;
          for(let j=0;  j<children.length; j++){
            children[j].classList.remove("animate");
          }
      }

      if (setClasses) {
          this.classList.toggle("active");
          allContent[i].classList.toggle("show");
          chevron[i].style.cssText = 'transform: rotate(-180deg);transition: transform .3s linear';
          allContent[i].classList.toggle("open-accordion");

          let children = allContent[i].children;
          for(let j=0;  j<children.length; j++){
            children[j].classList.toggle("animate");
          }
        }
    });
  }

  flag.addEventListener('click', function() {
    popover.classList.toggle('open');
    shadow.classList.toggle('open');
  });



  shadow.addEventListener('click', function() {
    if(shadow.classList.contains('open')){
      popover.classList.toggle('open');
      shadow.classList.toggle('open');
      }
  });

}