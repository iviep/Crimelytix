
function setTheme(t){
  if (t === 'dark') document.body.classList.add('theme-dark'); else document.body.classList.remove('theme-dark');
  localStorage.setItem('theme', t);
}
function initThemeButtons(){
  const stored = localStorage.getItem('theme') || 'light';
  setTheme(stored);
  document.querySelectorAll('[data-theme]').forEach(btn=>{
    btn.addEventListener('click', ()=> setTheme(btn.getAttribute('data-theme')));
  });
}
function initThemeToggle(){ initThemeButtons(); }
