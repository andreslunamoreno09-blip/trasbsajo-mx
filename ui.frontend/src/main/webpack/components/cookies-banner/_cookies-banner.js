/*(function(){
    "use strict";

    var selectors = {
        self: '.cmp-cookies-banner',
        container: '.cmp-cookies-banner__container',
        acceptBtn: '.cmp-cookies-banner__description-accept',
        crossBtn: '.cmp-cookies-banner__icon'
    };
    
    const cookiesCMP = $(selectors.self);
    const consentPopup = document.querySelector(selectors.container);
    const acceptBtn = document.querySelector(selectors.acceptBtn);
    const crossBtn = document.querySelector(selectors.crossBtn);
    
    if(cookiesCMP.length > 0) {

        const cookieStorage = {
            getItem: (key) => {
                const cookies = document.cookie
                    .split(';')
                    .map(cookie => cookie.split('='))
                    .reduce((acc, [key, value]) => ({ ...acc, [key.trim()]: value}), {})
                    
                    
                return cookies[key];
            },
            setItem: (key, value) => {
                document.cookie = `${key}=${value};path=/`
            }
        }
        
        const storageType =  cookieStorage;
        const consentPropertyName = 'enel_consent';
        
        const shouldShowPopup = () => !storageType.getItem(consentPropertyName);
        const saveToStorage = () => storageType.setItem(consentPropertyName, true);
        
        window.addEventListener('load', () => {
           
        
            const acceptFn = (e) => {
                saveToStorage(storageType);
                consentPopup.classList.add('cookies-close');
            };
        
            crossBtn.addEventListener('click', ()=>{
                consentPopup.classList.add('cookies-close');
            });
        
            acceptBtn.addEventListener('click', acceptFn);
        
            if (shouldShowPopup(storageType)) {
                consentPopup.classList.remove('cookies-close');
            }
        });
    }
}());*/