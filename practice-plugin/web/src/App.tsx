import { useEffect, useMemo, useSyncExternalStore } from 'react';
import { Box, createTheme, MantineProvider, type CSSVariablesResolver } from '@mantine/core';
import { snapshot, subscribe } from './bridge';
import { CoachView } from './CoachView';
import { ChooserView, GuideView } from './GuideView';
import { HintsView } from './HintsView';
import { ProblemView } from './ProblemView';
import { ResultsView } from './ResultsView';
import type { Page, Theme } from './types';

/**
 * Mantine's rem scale assumes a 16px root (md=16px, sm=14px, xs=12px). Setting the root directly to
 * IntelliJ's 12-13px label font shrinks body, code, and badge text well below comfortable reading size.
 */
export function rootFontSizePx(themeFontSize: number): number {
  return Math.max(16, Math.round(themeFontSize + 2));
}

export function App() {
  const state = useSyncExternalStore(subscribe, snapshot);
  const theme = state?.theme;
  const mantine = useMemo(() => (theme ? mantineTheme(theme) : undefined), [theme]);
  const resolver = useMemo(() => (theme ? variables(theme) : undefined), [theme]);

  useEffect(() => {
    if (theme) {
      document.documentElement.style.fontSize = `${rootFontSizePx(theme.fontSize)}px`;
    }
  }, [theme]);

  // Refreshes of the same page (progress, theme) keep the scroll position; a different page starts at the top.
  const identity = state ? pageIdentity(state.page) : '';
  useEffect(() => {
    window.scrollTo(0, 0);
  }, [identity]);

  if (!state || !theme) {
    return null;
  }
  return (
    <MantineProvider theme={mantine} cssVariablesResolver={resolver} forceColorScheme={theme.dark ? 'dark' : 'light'}>
      {state.page.kind === 'coach' ? (
        <Box className="coach-shell">
          <PageView page={state.page} />
        </Box>
      ) : (
        <Box p="md">
          <PageView page={state.page} />
        </Box>
      )}
    </MantineProvider>
  );
}

function PageView({ page }: { page: Page }) {
  switch (page.kind) {
    case 'problem':
      return <ProblemView key={page.problem?.id ?? 'empty'} problem={page.problem} />;
    case 'guide':
      return <GuideView guide={page.guide} />;
    case 'chooser':
      return <ChooserView selected={page.selected} />;
    case 'hints':
      return <HintsView hints={page.hints} />;
    case 'results':
      return <ResultsView results={page.results} />;
    case 'coach':
      return <CoachView key={page.coach.attemptId ?? page.coach.exerciseId ?? 'empty'} coach={page.coach} />;
  }
}

function pageIdentity(page: Page): string {
  switch (page.kind) {
    case 'problem':
      return `problem:${page.problem?.id ?? ''}`;
    case 'guide':
      return `guide:${page.guide.id}`;
    case 'chooser':
      return `chooser:${page.selected?.title ?? ''}`;
    case 'hints':
      return `hints:${page.hints.exerciseTitle ?? ''}`;
    case 'results':
      return `results:${page.results.banner}:${page.results.checkedAt}`;
    case 'coach':
      return `coach:${page.coach.attemptId ?? page.coach.exerciseId ?? ''}`;
  }
}

function mantineTheme(theme: Theme) {
  return createTheme({
    fontFamily: theme.fontFamily,
    fontFamilyMonospace: theme.codeFontFamily,
    headings: { fontFamily: theme.fontFamily },
    primaryColor: 'blue',
    defaultRadius: 'sm',
  });
}

function variables(theme: Theme): CSSVariablesResolver {
  const colors = {
    '--mantine-color-body': theme.background,
    '--mantine-color-text': theme.foreground,
    '--mantine-color-dimmed': theme.secondary,
    '--mantine-color-default-border': theme.border,
    '--mantine-color-anchor': theme.accent,
  };
  return () => ({ variables: {}, light: colors, dark: colors });
}
