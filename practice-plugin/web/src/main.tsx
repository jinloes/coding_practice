import '@mantine/core/styles.css';
import './page.css';
import './bridge';
import { createRoot } from 'react-dom/client';
import { App } from './App';

// Block accidental trackpad pinch-zoom (dispatched as ctrl+wheel in Chromium) and browser zoom shortcuts
// inside JCEF, where IntelliJ intercepts Cmd/Ctrl+- and Cmd/Ctrl+0 so users cannot zoom back out.
document.addEventListener(
  'wheel',
  (event) => {
    if (event.ctrlKey || event.metaKey) {
      event.preventDefault();
    }
  },
  { passive: false, capture: true },
);
window.addEventListener('gesturestart', (event) => event.preventDefault());
window.addEventListener('gesturechange', (event) => event.preventDefault());
window.addEventListener('keydown', (event) => {
  if ((event.ctrlKey || event.metaKey) && ['+', '=', '-', '_', '0'].includes(event.key)) {
    event.preventDefault();
  }
});

// If native macOS pinch-zoom still scales Chromium's visual viewport, ask Java to reload and reset zoom.
let zoomResetRequested = false;
window.visualViewport?.addEventListener('resize', () => {
  const scale = window.visualViewport?.scale ?? 1;
  if (!zoomResetRequested && Math.abs(scale - 1) > 0.05) {
    zoomResetRequested = true;
    window.practiceSend?.(JSON.stringify({ type: 'resetZoom' }));
  }
});

createRoot(document.getElementById('root')!).render(<App />);

if (import.meta.env.DEV) {
  void import('./sample').then((sample) => sample.renderSample());
}
