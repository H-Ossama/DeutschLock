const languageButton = document.querySelector('.language-toggle');
const translatable = document.querySelectorAll('[data-en][data-ar]');

function setLanguage(language) {
  const arabic = language === 'ar';
  document.documentElement.lang = arabic ? 'ar' : 'en';
  document.documentElement.dir = arabic ? 'rtl' : 'ltr';
  translatable.forEach((element) => {
    element.textContent = element.dataset[arabic ? 'ar' : 'en'];
  });
  languageButton.textContent = arabic ? 'EN' : 'عربي';
  languageButton.setAttribute('aria-label', arabic ? 'Switch to English' : 'التبديل إلى العربية');
  languageButton.setAttribute('aria-pressed', String(arabic));
  try { localStorage.setItem('deutschlock-site-language', arabic ? 'ar' : 'en'); } catch { /* Private browsing may block storage. */ }
}

let savedLanguage = 'en';
try { savedLanguage = localStorage.getItem('deutschlock-site-language') || 'en'; } catch { /* Keep English as the default. */ }
setLanguage(savedLanguage);
languageButton.addEventListener('click', () => {
  setLanguage(document.documentElement.lang === 'ar' ? 'en' : 'ar');
});
