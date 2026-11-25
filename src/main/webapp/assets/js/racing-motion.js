(() => {
  const reduced = window.matchMedia('(prefers-reduced-motion: reduce)').matches;
  document.documentElement.classList.add('motion-ready');

  const targets = document.querySelectorAll(
    '.section-head,.car-card,.customer-order,.auth-card,.detail-grid,.reviews-section,.experience-card,.booking-grid,.cart-summary'
  );
  targets.forEach((element, index) => {
    element.classList.add('motion-target');
    element.style.setProperty('--motion-delay', `${(index % 6) * 65}ms`);
  });

  if (!reduced && 'IntersectionObserver' in window) {
    const observer = new IntersectionObserver(entries => {
      entries.forEach(entry => {
        if (entry.isIntersecting) {
          entry.target.classList.add('in-view');
          observer.unobserve(entry.target);
        }
      });
    }, { threshold: 0.12 });
    targets.forEach(element => observer.observe(element));
  } else {
    targets.forEach(element => element.classList.add('in-view'));
  }

  const progress = document.createElement('div');
  progress.className = 'race-progress';
  document.body.appendChild(progress);

  if (!reduced && window.matchMedia('(pointer: fine)').matches) {
    const cursorGlow = document.createElement('div');
    cursorGlow.className = 'race-cursor-glow';
    cursorGlow.setAttribute('aria-hidden', 'true');
    document.body.appendChild(cursorGlow);
    let cursorX = -500;
    let cursorY = -500;
    let cursorFrame = 0;
    let cursorHot = false;
    const pitGrid = document.getElementById('cars');
    const paintCursor = () => {
      cursorFrame = 0;
      cursorGlow.style.transform = `translate3d(${cursorX - 180}px,${cursorY - 180}px,0)`;
      if (pitGrid) {
        const gridRect = pitGrid.getBoundingClientRect();
        const insideGrid = cursorX >= gridRect.left && cursorX <= gridRect.right && cursorY >= gridRect.top && cursorY <= gridRect.bottom;
        if (insideGrid) {
          pitGrid.style.setProperty('--pit-cursor-x', `${cursorX - gridRect.left}px`);
          pitGrid.style.setProperty('--pit-cursor-y', `${cursorY - gridRect.top}px`);
        } else {
          pitGrid.style.setProperty('--pit-cursor-y', '-500px');
        }
      }
    };
    document.addEventListener('pointermove', event => {
      cursorX = event.clientX;
      cursorY = event.clientY;
      cursorGlow.classList.add('is-visible');
      const interactive = event.target.closest && event.target.closest('a,button,input,select,textarea,.car-card,.experience-card,.catalog-filter-panel');
      const nextHot = Boolean(interactive);
      if (nextHot !== cursorHot) {
        cursorHot = nextHot;
        cursorGlow.classList.toggle('is-hot', cursorHot);
      }
      if (!cursorFrame) cursorFrame = requestAnimationFrame(paintCursor);
    }, { passive: true });
    document.documentElement.addEventListener('mouseleave', () => {
      cursorGlow.classList.remove('is-visible');
    });
  }
  let progressFrame = 0;
  const updateProgress = () => {
    progressFrame = 0;
    const max = document.documentElement.scrollHeight - innerHeight;
    progress.style.transform = `scaleX(${max > 0 ? scrollY / max : 0})`;
  };
  const requestProgressUpdate = () => {
    if (progressFrame) return;
    progressFrame = requestAnimationFrame(updateProgress);
  };
  addEventListener('scroll', requestProgressUpdate, { passive: true });
  updateProgress();

  document.querySelectorAll('button,.primary,.primary-button,.login-button').forEach(button => {
    button.addEventListener('click', event => {
      const spark = document.createElement('i');
      const box = button.getBoundingClientRect();
      spark.className = 'race-spark';
      spark.style.left = `${event.clientX - box.left}px`;
      spark.style.top = `${event.clientY - box.top}px`;
      button.appendChild(spark);
      setTimeout(() => spark.remove(), 650);
    });
  });

  const motionScript = document.currentScript;
  if (motionScript && !document.querySelector('script[data-pit-chat]')) {
    const chatbot = document.createElement('script');
    chatbot.src = motionScript.src.replace(/racing-motion\.js(?:\?.*)?$/, 'chatbot.js?v=14');
    chatbot.defer = true;
    chatbot.dataset.pitChat = 'true';
    document.body.appendChild(chatbot);
  }
})();
