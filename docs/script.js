// MILES landing page — theme toggle and screenshot carousel.
// Vanilla JS, no dependencies. The initial theme is set by an inline script in <head>.

(function () {
  'use strict';

  var root = document.documentElement;

  /* ---------- Theme toggle ---------- */
  var toggle = document.querySelector('.theme-toggle');

  function storedTheme() {
    try {
      var t = localStorage.getItem('miles-theme');
      return t === 'light' || t === 'dark' ? t : null;
    } catch (e) {
      return null;
    }
  }

  function applyTheme(theme) {
    root.setAttribute('data-theme', theme);
    if (!toggle) return;
    var isDark = theme === 'dark';
    toggle.textContent = isDark ? '🌙' : '☀️';
    toggle.setAttribute('aria-label', isDark ? 'Switch to light mode' : 'Switch to dark mode');
  }

  applyTheme(root.getAttribute('data-theme') === 'light' ? 'light' : 'dark');

  if (toggle) {
    toggle.addEventListener('click', function () {
      var next = root.getAttribute('data-theme') === 'dark' ? 'light' : 'dark';
      applyTheme(next);
      try { localStorage.setItem('miles-theme', next); } catch (e) {}
    });
  }

  // Follow the OS setting live, but only until the visitor picks a theme themselves.
  var lightQuery = window.matchMedia('(prefers-color-scheme: light)');
  var onSystemChange = function (e) {
    if (!storedTheme()) applyTheme(e.matches ? 'light' : 'dark');
  };
  if (lightQuery.addEventListener) lightQuery.addEventListener('change', onSystemChange);
  else if (lightQuery.addListener) lightQuery.addListener(onSystemChange);
})();

/* ---------- Screenshot carousel ---------- */
(function () {
  'use strict';

  var carousel = document.querySelector('.screenshot-carousel');
  var track = document.querySelector('.screenshot-track');
  var slides = document.querySelectorAll('.slide');
  var dots = document.querySelectorAll('.dot');
  var prevBtn = document.querySelector('.carousel-btn.prev');
  var nextBtn = document.querySelector('.carousel-btn.next');
  var dotList = document.querySelector('.carousel-dots');

  if (!carousel || !track || slides.length === 0) return;

  var total = slides.length;
  var current = 0;

  function goTo(index, opts) {
    opts = opts || {};
    current = (index + total) % total;

    // The track is exactly one viewport wide and each slide is flex: 0 0 100%,
    // so one slide = 100% of the track width.
    track.style.transform = 'translateX(-' + current * 100 + '%)';

    slides.forEach(function (slide, i) {
      var active = i === current;
      slide.setAttribute('aria-hidden', active ? 'false' : 'true');
      if (active) slide.removeAttribute('inert');
      else slide.setAttribute('inert', '');
    });

    dots.forEach(function (dot, i) {
      var active = i === current;
      dot.classList.toggle('active', active);
      dot.setAttribute('aria-selected', active ? 'true' : 'false');
      dot.tabIndex = active ? 0 : -1;
      if (active && opts.focusDot) dot.focus();
    });
  }

  if (prevBtn) prevBtn.addEventListener('click', function () { goTo(current - 1); });
  if (nextBtn) nextBtn.addEventListener('click', function () { goTo(current + 1); });

  dots.forEach(function (dot, i) {
    dot.addEventListener('click', function () { goTo(i); });
  });

  // Arrow keys move between dots (tabs pattern)
  if (dotList) {
    dotList.addEventListener('keydown', function (e) {
      var next = null;
      if (e.key === 'ArrowRight') next = current + 1;
      else if (e.key === 'ArrowLeft') next = current - 1;
      else if (e.key === 'Home') next = 0;
      else if (e.key === 'End') next = total - 1;
      if (next === null) return;
      e.preventDefault();
      goTo(next, { focusDot: true });
    });
  }

  // Arrow keys on the carousel itself, only while it has focus (never hijacks page scrolling)
  carousel.addEventListener('keydown', function (e) {
    if (e.target !== carousel && !carousel.contains(e.target)) return;
    if (e.key === 'ArrowLeft') { e.preventDefault(); goTo(current - 1); }
    else if (e.key === 'ArrowRight') { e.preventDefault(); goTo(current + 1); }
  });

  /* Swipe (pointer events: touch, pen and mouse drag) */
  var startX = 0;
  var startY = 0;
  var tracking = false;

  carousel.addEventListener('pointerdown', function (e) {
    if (e.target.closest('.carousel-btn')) return;
    tracking = true;
    startX = e.clientX;
    startY = e.clientY;
  });

  function endSwipe(e) {
    if (!tracking) return;
    tracking = false;
    var dx = e.clientX - startX;
    var dy = e.clientY - startY;
    // Horizontal swipe of at least 40px that is more horizontal than vertical
    if (Math.abs(dx) > 40 && Math.abs(dx) > Math.abs(dy)) {
      goTo(dx < 0 ? current + 1 : current - 1);
    }
  }

  carousel.addEventListener('pointerup', endSwipe);
  carousel.addEventListener('pointercancel', function () { tracking = false; });

  goTo(0);
})();
