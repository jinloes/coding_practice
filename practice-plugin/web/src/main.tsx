import '@mantine/core/styles.css';
import './page.css';
import './bridge';
import { createRoot } from 'react-dom/client';
import { App } from './App';

// Block accidental trackpad pinch-zoom (dispatched as ctrl+wheel in Chromium) and browser zoom shortcuts
// inside JCEF, where IntelliJ intercepts Cmd/Ctrl+- and Cmd/Ctrl+0 so users cannot zoom back out.
window.addEventListener(
  'wheel',
  (event) => {
    if (event.ctrlKey || event.metaKey) {
      event.preventDefault();
    }
  },
  { passive: false },
);
window.addEventListener('gesturestart', (event) => event.preventDefault());
window.addEventListener('gesturechange', (event) => event.preventDefault());
window.addEventListener('keydown', (event) => {
  if ((event.ctrlKey || event.metaKey) && ['+', '=', '-', '_', '0'].includes(event.key)) {
    event.preventDefault();
  }
});

createRoot(document.getElementById('root')!).render(<App />);

if (import.meta.env.DEV) {
  void import('./sample').then((sample) => sample.renderSample());
}
