(() => {
  'use strict';

  // Acordeón exclusivo
  const accordions = Array.from(document.querySelectorAll('.toc-accordion'));
  const tocDetails = document.querySelector('.legales-toc-details');
  const tocLinks = document.querySelectorAll('.legales-toc a');

  function openAccordion(targetAcc) {
    if (!targetAcc) return;
    accordions.forEach((acc) => {
      acc.open = (acc === targetAcc);
    });
  }

  function closeAllAccordions() {
    accordions.forEach((acc) => {
      acc.open = false;
    });
  }

  accordions.forEach((acc) => {
    acc.addEventListener('toggle', () => {
      if (acc.open) {
        accordions.forEach((other) => {
          if (other !== acc && other.open) {
            other.open = false;
          }
        });
      }
    });
  });

  // Manejo de redireccionamiento por Hash (#privacidad, #terminos, o sección específica)
  function handleHashNavigation(hash = window.location.hash) {
    if (!hash || hash === '#') {
      // Sin hash: todos cerrados por defecto para mostrar solo la lista compacta
      closeAllAccordions();
      return;
    }

    const targetId = hash.slice(1);
    if (!targetId) return;

    if (targetId === 'terminos') {
      const firstTerminos = document.querySelector('.toc-doc:first-child .toc-accordion');
      if (firstTerminos) openAccordion(firstTerminos);
      setActiveLink('#terminos');
      return;
    }

    if (targetId === 'privacidad') {
      const firstPrivacidad = document.querySelector('.toc-doc:nth-child(2) .toc-accordion');
      if (firstPrivacidad) openAccordion(firstPrivacidad);
      setActiveLink('#privacidad');
      return;
    }

    if (targetId === 'accesibilidad') {
      closeAllAccordions();
      setActiveLink('#accesibilidad');
      return;
    }

    const matchingLink = document.querySelector(`.toc-sublist a[href="#${targetId}"]`);
    if (matchingLink) {
      const parentAcc = matchingLink.closest('.toc-accordion');
      if (parentAcc) openAccordion(parentAcc);
      setActiveLink(`#${targetId}`);
    }
  }

  function setActiveLink(hrefSelector) {
    tocLinks.forEach((link) => link.classList.remove('is-active'));
    const targetLink = document.querySelector(`.legales-toc a[href="${hrefSelector}"]`);
    if (targetLink) {
      targetLink.classList.add('is-active');
    }
  }

  // Interacción al hacer clic en los títulos de documentos
  document.querySelectorAll('.toc-doc-title').forEach((titleLink) => {
    titleLink.addEventListener('click', () => {
      const href = titleLink.getAttribute('href');
      if (href) {
        handleHashNavigation(href);
      }
    });
  });

  // Colapsar automáticamente el índice contenedor en móviles al hacer clic en un enlace
  if (tocDetails) {
    tocLinks.forEach((link) => {
      link.addEventListener('click', () => {
        if (window.innerWidth < 1024) {
          tocDetails.removeAttribute('open');
        }
      });
    });
  }

  // Ejecutar apertura según hash al cargar la página o al cambiarlo
  handleHashNavigation();
  window.addEventListener('hashchange', () => {
    handleHashNavigation();
  });

  // Resaltado del ítem activo en el índice según scroll
  if (!('IntersectionObserver' in window)) return;

  const sectionsToTrack = document.querySelectorAll('.legal-section, .legal-article');
  if (!sectionsToTrack.length || !tocLinks.length) return;

  const linksByTargetId = new Map();
  tocLinks.forEach((link) => {
    const href = link.getAttribute('href');
    if (href && href.startsWith('#')) {
      linksByTargetId.set(href.slice(1), link);
    }
  });

  let currentActiveId = null;

  const observer = new IntersectionObserver(
    (entries) => {
      entries.forEach((entry) => {
        if (entry.isIntersecting) {
          const id = entry.target.id;
          if (id && linksByTargetId.has(id)) {
            currentActiveId = id;
          }
        }
      });

      if (currentActiveId) {
        tocLinks.forEach((link) => link.classList.remove('is-active'));
        const activeLink = linksByTargetId.get(currentActiveId);
        if (activeLink) {
          activeLink.classList.add('is-active');
          const parentAcc = activeLink.closest('.toc-accordion');
          if (parentAcc && !parentAcc.open) {
            openAccordion(parentAcc);
          }
        }
      }
    },
    {
      rootMargin: '-80px 0px -60% 0px',
      threshold: 0
    }
  );

  sectionsToTrack.forEach((section) => {
    if (section.id) {
      observer.observe(section);
    }
  });
})();
