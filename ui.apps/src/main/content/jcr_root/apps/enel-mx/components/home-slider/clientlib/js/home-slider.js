
    const $controller_home_slider = $("[data-cmp-is='home-slider']");
    if($controller_home_slider.length > 0) {

            let currentSlide = 0;
            const slides = document.querySelectorAll('.slide');
            const dots = document.querySelectorAll('.dot');
            const pauseicon = document.querySelector('.pause');
            const playicon = document.querySelector('.play');
            let pause = false;
        
            const init = (n) => {
            slides.forEach((slide, index) => {
                slide.style.display = "none";
                dots.forEach((dot, index) => {
                    dot.classList.remove("active");
                })
            })
                slides[n].style.display = "block";
                dots[n].classList.add("active");
            }
        
            document.addEventListener("DOMContentLoaded", init(currentSlide))
            const next = () => {
                clearAll(dots);
                currentSlide >= slides.length - 1 ? currentSlide = 0 : currentSlide++;
                init(currentSlide);
            }
        
            const prev = () => {
                clearAll(dots);
                currentSlide <= 0 ? currentSlide = slides.length - 1 : currentSlide--;
                init(currentSlide);
            }
        
            const pauseAct = () => {
                if(pause){
                    pause = false;
                    pauseicon.classList.remove("hide");
                    playicon.classList.add("hide");
                }else{
                    pause = true;
                    pauseicon.classList.add("hide");
                    playicon.classList.remove("hide");
                }
            }
        
            document.querySelector(".cmp-home-slider__next").addEventListener('click', next);
        
            document.querySelector(".cmp-home-slider__prev").addEventListener('click', prev);
        
            document.querySelector(".cmp-home-slider__pause").addEventListener('click', pauseAct);
        
        
            setInterval(() => {
                if(!pause){
                    next();
                }
            }, 15000);
        
            dots.forEach((dot, i) => {
                dot.addEventListener("click", () => {
                    clearAll(dots);
                    init(i);
                    currentSlide = i;
                })
            })
        
        let overlay = document.querySelectorAll('.overlay');
        for(let i=0; i<overlay.length; i++){
            let background = overlay[i].getAttribute('data-background');
            overlay[i].style.opacity = background;
        }
        
        let overlays = document.querySelectorAll('.overlay');
        let slider_texts = document.querySelectorAll('.cmp-home-slider__text');
        
        grabSlide(overlays);
        grabSlide(slider_texts);
        

        function grabSlide(element){
            let enter = 0;
            let out = 0;
            let isClick = false;
            for(let i=0; i<element.length; i++){
                element[i].addEventListener('mousedown', (e)=>{
                    isClick = true;
                    element[i].style.cursor = 'grabbing';
                    enter = e.offsetX;
                });
            
                element[i].addEventListener('touchstart', (e)=>{
                    enter = e.touches[0].clientX;
                });
            
                element[i].addEventListener('mouseover', ()=>{
                    element[i].style.cursor = 'grab';
                });
    
                element[i].addEventListener('mousemove', ()=>{
                    if(isClick){
                        element[i].style.cursor = 'grabbing';
                    }
                });
            
                element[i].addEventListener('mouseup', (e)=>{
                    if(isClick){
                        element[i].style.cursor = 'grab';
                        out = e.offsetX;

                        if(enter > out){
                            next();
                        }else if(enter < out){
                            prev();
                        }
                    }
                    enter = 0;
                    out = 0;
                    isClick = false;
                });

                element[i].addEventListener('touchmove', ()=>{
                    isClick = true;
                });                
            
                element[i].addEventListener('touchend', (e)=>{
                    if(isClick)
                    {
                        out = e.changedTouches[0].clientX - enter;
                        console.log(enter+" "+out);
                
                        if(enter > out){
                            next();
                        }else if(enter < out){
                            prev();
                        }
    
                    }
                    enter = 0;
                    out = 0;
                    isClick = false;
                });
            }
        }

        function clearAll(list){
            for(let i=0; i< list.length; i++)
            {
                list[i].classList.remove('active');
            }
        }
    }
