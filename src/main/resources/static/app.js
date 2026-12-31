document.addEventListener('submit', (event) => {
  const form = event.target;
  if (form.dataset.confirm && !window.confirm(form.dataset.confirm)) {
    event.preventDefault();
    return;
  }
  if (form.dataset.busy) {
    const button = form.querySelector('button[type=submit]');
    button.dataset.label = button.textContent;
    button.disabled = true;
    button.textContent = form.dataset.busy;
  }
});

// Coming back with the browser's back button restores the page as it was left, so undo the busy state.
window.addEventListener('pageshow', () => {
  document.querySelectorAll('button[data-label]').forEach((button) => {
    button.disabled = false;
    button.textContent = button.dataset.label;
  });
});

document.addEventListener('click', async (event) => {
  const button = event.target.closest('[data-copy]');
  if (!button) return;
  const label = button.textContent;
  try {
    await navigator.clipboard.writeText(document.querySelector(button.dataset.copy).textContent);
    button.textContent = '복사했습니다';
  } catch {
    button.textContent = '복사하지 못했습니다';
  }
  setTimeout(() => { button.textContent = label; }, 2000);
});
