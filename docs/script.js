// MILES Landing Page — Vanilla JS Interactivity
// Theme toggle and mobile navigation

(function() {
  // Check for saved theme preference or system preference
  const prefersDark = window.matchMedia('(prefers-color-scheme: dark)').matches;
  const savedTheme = localStorage.getItem('miles-theme');
  const html = document.documentElement;
  
  // Set initial theme
  if (savedTheme) {
    html.setAttribute('data-theme', savedTheme);
  } else if (prefersDark) {
    html.setAttribute('data-theme', 'dark');
  }
  
  // Theme toggle button
  const themeToggle = document.createElement('button');
  themeToggle.className = 'mobile-nav-btn';
  themeToggle.setAttribute('aria-label', 'Toggle light/dark mode');
  themeToggle.innerHTML = '🌙';
  themeToggle.style.cssText = `
    position: fixed;
    top: 24px;
    right: 24px;
    z-index: 100;
    background: var(--bg-card);
    border: 1px solid var(--border);
    border-radius: 50%;
    width: 48px;
    height: 48px;
    display: flex;
    align-items: center;
    justify-content: center;
    color: var(--fg-primary);
    transition: var(--transition);
  `;
  
  themeToggle.addEventListener('click', () => {
    const currentTheme = html.getAttribute('data-theme');
    const newTheme = currentTheme === 'dark' ? 'light' : 'dark';
    html.setAttribute('data-theme', newTheme);
    localStorage.setItem('miles-theme', newTheme);
    // Update icon
    themeToggle.innerHTML = newTheme === 'dark' ? '🌙' : '☀️';
  });
  
  document.body.insertBefore(themeToggle, document.body.firstChild);
  
  // Close buttons and CTA interactions
  const ctaButtons = document.querySelectorAll('.btn-primary, .btn-secondary');
  ctaButtons.forEach(btn => {
    btn.addEventListener('focus', () => btn.classList.add('focus-visible'));
    btn.addEventListener('blur', () => btn.classList.remove('focus-visible'));
  });
  
  // Smooth scroll for anchor links
  document.querySelectorAll('a[href^="#"]').forEach(anchor => {
    anchor.addEventListener('click', function(e) {
      e.preventDefault();
      const target = document.querySelector(this.getAttribute('href'));
      if (target) {
        target.scrollIntoView({ behavior: 'smooth' });
      }
    });
  });
  
  // Intersection Observer for section fade-in animations
  const observerOptions = {
    threshold: 0.1,
    rootMargin: '0px 0px -60px 0px'
  };
  
  const observer = new IntersectionObserver((entries) => {
    entries.forEach(entry => {
      if (entry.isIntersecting) {
        entry.target.style.opacity = '1';
        entry.target.style.transform = 'translateY(0)';
      }
    });
  }, observerOptions);
  
  // Observe all sections
  document.querySelectorAll('section').forEach(section => {
    section.style.opacity = '0';
    section.style.transform = 'translateY(20px)';
    section.style.transition = 'opacity 0.6s ease, transform 0.6s ease';
    observer.observe(section);
  });
  
  // F-Droid badge badge pulse on load (subtle)
  setTimeout(() => {
    const fdtBtn = document.querySelector('.btn-secondary');
    if (fdtBtn) {
      fdtBtn.style.transition = 'transform 0.3s ease';
    }
  }, 500);
  
  console.log('MILES landing page initialized');
})();

// Screenshot Carousel
(function() {
  const track = document.querySelector('.screenshot-track');
  const images = document.querySelectorAll('.screenshot-img');
  const dots = document.querySelectorAll('.dot');
  const prevBtn = document.querySelector('.carousel-btn.prev');
  const nextBtn = document.querySelector('.carousel-btn.next');
  
  if (!track || images.length === 0) return;
  
  let currentIndex = 0;
  const total = images.length;
  
  function goToSlide(index) {
    if (index < 0) index = total - 1;
    if (index >= total) index = 0;
    
    track.style.transform = `translateX(-${index * 100}%)`;
    
    images.forEach((img, i) => {
      img.classList.toggle('active', i === index);
    });
    dots.forEach((dot, i) => {
      dot.classList.toggle('active', i === index);
    });
    currentIndex = index;
  }
  
  prevBtn?.addEventListener('click', () => goToSlide(currentIndex - 1));
  nextBtn?.addEventListener('click', () => goToSlide(currentIndex + 1));
  
  dots.forEach((dot, i) => {
    dot.addEventListener('click', () => goToSlide(i));
  });
  
  // Keyboard navigation
  document.addEventListener('keydown', (e) => {
    if (e.key === 'ArrowLeft') goToSlide(currentIndex - 1);
    if (e.key === 'ArrowRight') goToSlide(currentIndex + 1);
  });
  
  // Auto-advance
  let autoAdvance = setInterval(() => goToSlide(currentIndex + 1), 5000);
  
  track.addEventListener('mouseenter', () => clearInterval(autoAdvance));
  track.addEventListener('mouseleave', () => {
    autoAdvance = setInterval(() => goToSlide(currentIndex + 1), 5000);
  });
})();
