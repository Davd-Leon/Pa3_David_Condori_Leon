(() => {
    const menuButton = document.querySelector('.menu-toggle');
    const navigation = document.querySelector('.main-nav');

    if (menuButton && navigation) {
        menuButton.addEventListener('click', () => {
            const isOpen = navigation.classList.toggle('is-open');
            menuButton.setAttribute('aria-expanded', String(isOpen));
            menuButton.setAttribute('aria-label', isOpen ? 'Cerrar menú' : 'Abrir menú');
        });

        navigation.querySelectorAll('a').forEach(link => {
            link.addEventListener('click', () => {
                navigation.classList.remove('is-open');
                menuButton.setAttribute('aria-expanded', 'false');
            });
        });
    }

    const lightbox = document.querySelector('#lightbox');
    if (lightbox) {
        const lightboxImage = lightbox.querySelector('img');
        const closeButton = lightbox.querySelector('.lightbox-close');

        document.querySelectorAll('[data-lightbox]').forEach(image => {
            image.addEventListener('click', () => {
                lightboxImage.src = image.currentSrc || image.src;
                lightboxImage.alt = image.alt || 'Fotografía ampliada';
                if (typeof lightbox.showModal === 'function') lightbox.showModal();
            });
        });

        closeButton?.addEventListener('click', () => lightbox.close());
        lightbox.addEventListener('click', event => {
            if (event.target === lightbox) lightbox.close();
        });
        lightbox.addEventListener('close', () => { lightboxImage.src = ''; });
    }

    const dateInput = document.querySelector('#bookingDate');
    if (dateInput && !dateInput.value) {
        const today = new Date();
        const localDate = new Date(today.getTime() - today.getTimezoneOffset() * 60000).toISOString().slice(0, 10);
        dateInput.min = dateInput.min || localDate;
    }
})();
