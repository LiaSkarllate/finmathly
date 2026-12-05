const wide = matchMedia('(min-width: 56em)');
const mark = () => document.documentElement.classList.toggle('compact', !wide.matches);

mark();
wide.addEventListener('change', mark);
