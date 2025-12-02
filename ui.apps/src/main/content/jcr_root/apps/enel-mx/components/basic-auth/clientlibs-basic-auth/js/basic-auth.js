/**
 * Basic Auth Component JavaScript
 * Handles form submission via AJAX to custom authentication endpoint
 */

(function() {
    'use strict';

    /**
     * Initialize the basic auth form when DOM is ready
     */
    function initBasicAuthForm() {
        const form = document.querySelector('form.basicauthform');
        if (!form) {
            console.warn('Basic Auth: Form not found');
            return;
        }

        // Remove form action to prevent default submission
        form.removeAttribute('action');
        form.removeAttribute('method');

        // Add submit event listener
        form.addEventListener('submit', handleFormSubmit);
    }

    /**
     * Handle form submission
     * @param {Event} event - The submit event
     */
    function handleFormSubmit(event) {
        event.preventDefault();

        const form = event.target;
        const submitButton = form.querySelector('.cta-button');
        const formData = new FormData(form);

        // Disable submit button and show loading state
        setLoadingState(submitButton, true);

        // Prepare form data for XHR
        const params = new URLSearchParams();
        for (let [key, value] of formData.entries()) {
            params.append(key, value);
        }

        // Make AJAX request
        makeAuthRequest(params.toString(), submitButton);
    }

    /**
     * Make the authentication request via XHR
     * @param {string} formData - URL encoded form data
     * @param {HTMLElement} submitButton - The submit button element
     */
    function makeAuthRequest(formData, submitButton) {
        const xhr = new XMLHttpRequest();
        const authUrl = '/bin/customBasicAuth';

        xhr.open('POST', authUrl, true);
        xhr.setRequestHeader('Content-Type', 'application/x-www-form-urlencoded');
        xhr.setRequestHeader('X-Requested-With', 'XMLHttpRequest');

        xhr.onload = function() {
            handleAuthResponse(xhr, submitButton);
        };

        xhr.onerror = function() {
            handleAuthError(submitButton);
        };

        xhr.timeout = 30000; // 30 second timeout
        xhr.ontimeout = function() {
            handleAuthError(submitButton, 'Request timeout');
        };

        console.log('Basic Auth: Sending authentication request');
        xhr.send(formData);
    }

    /**
     * Handle authentication response
     * @param {XMLHttpRequest} xhr - The XHR object
     * @param {HTMLElement} submitButton - The submit button element
     */
    function handleAuthResponse(xhr, submitButton) {
        setLoadingState(submitButton, false);

        if (xhr.status >= 200 && xhr.status < 300) {
            // Success - redirect or handle success

            // Check for redirect URL in response headers or body
            if(xhr.responseText && JSON.parse(xhr.responseText).success === true){
                const redirectUrl = getRedirectUrl(xhr);
                if (redirectUrl) {
                    window.location.href = redirectUrl;
                } else {
                    // Default redirect to home
                    window.location.href = '/';
                }
            }else{
                handleAuthError(submitButton, 'Authentication failed');
            }

        } else {
            // Error - handle authentication failure
            console.error('Basic Auth: Authentication failed with status', xhr.status);
            handleAuthError(submitButton, xhr.responseText || 'Authentication failed');
        }
    }

    /**
     * Handle authentication error
     * @param {HTMLElement} submitButton - The submit button element
     * @param {string} errorMessage - Optional error message
     */
    function handleAuthError(submitButton, errorMessage) {
        setLoadingState(submitButton, false);

        const message = 'Authentication failed. Please try again.';

        // Show error message (you can enhance this with a proper error display)
        alert(message);

        // You could also update the DOM to show error messages
        // For example, add error classes or show error text
        console.error('Basic Auth Error:', message);
    }

    /**
     * Extract redirect URL from response
     * @param {XMLHttpRequest} xhr - The XHR object
     * @returns {string|null} - The redirect URL or null
     */
    function getRedirectUrl(xhr) {

        let form = document.querySelector('form.basicauthform');
        if (form) {
            let resourceInput = form.querySelector('input[name="resource"]');
            if (resourceInput && resourceInput.value.trim()) {
                return resourceInput.value.trim();
            }
        }

        let qsparams = new URLSearchParams(window.location.search);
        const resourceParam = qsparams.get('resource');
        if(resourceParam){
            return resourceParam;
        }

        return null;
    }

    /**
     * Set loading state for submit button
     * @param {HTMLElement} button - The submit button
     * @param {boolean} isLoading - Whether to show loading state
     */
    function setLoadingState(button, isLoading) {
        if (!button) return;

        const span = button.querySelector('span');
        if (!span) return;

        if (isLoading) {
            button.disabled = true;
            button.style.opacity = '0.7';
            span.textContent = 'Logging in...';
        } else {
            button.disabled = false;
            button.style.opacity = '1';
            span.textContent = span.getAttribute('data-original-text') || 'Login';
        }
    }

    /**
     * Store original button text for restoration
     */
    function storeOriginalButtonText() {
        const button = document.querySelector('.cta-button');
        if (button) {
            const span = button.querySelector('span');
            if (span && !span.getAttribute('data-original-text')) {
                span.setAttribute('data-original-text', span.textContent);
            }
        }
    }

    /**
     * Initialize when DOM is ready
     */
    function init() {
        if (document.readyState === 'loading') {
            document.addEventListener('DOMContentLoaded', onDomReady);
        } else {
            onDomReady();
        }
    }

    function onDomReady() {
        storeOriginalButtonText();
        initBasicAuthForm();
    }

    // Initialize
    init();

})();