import { useEffect, useRef, useState } from 'react';
import {
  Alert,
  Badge,
  Button,
  Group,
  Loader,
  Paper,
  Stack,
  Text,
  Textarea,
  Title,
} from '@mantine/core';
import { send } from './bridge';
import { Markdown } from './common';
import type { Coach } from './types';

const MAX_FOLLOW_UP_CHARS = 2000;

export function CoachView({ coach }: { coach: Coach }) {
  const [draft, setDraft] = useState('');
  const messagesEndRef = useRef<HTMLDivElement | null>(null);
  const hasChecked = coach.hasChecked ?? coach.unlocked;
  const canAsk = coach.unlocked && !coach.running;
  const canAskPostCheck = canAsk && hasChecked;
  const trimmedDraft = draft.trim();

  useEffect(() => {
    messagesEndRef.current?.scrollIntoView?.({ behavior: 'smooth', block: 'end' });
  }, [coach.turns.length, coach.running, coach.error]);

  function submitFollowUp() {
    if (!canAsk || trimmedDraft.length === 0) {
      return;
    }
    send({ type: 'coachFollowUp', text: trimmedDraft });
    setDraft('');
  }

  return (
    <div className="coach-layout">
      <div className="coach-header">
        <Stack gap="sm">
          <Group justify="space-between" align="flex-start" wrap="wrap" gap="xs">
            <Stack gap={4}>
              <Title order={2}>
                {coach.exerciseTitle ? `AI Coach — ${coach.exerciseTitle}` : 'AI Coach'}
              </Title>
              <Group gap="xs" wrap="wrap">
                {coach.checkSummary && (
                  <Badge variant="light" color="blue">
                    {coach.checkSummary}
                  </Badge>
                )}
                <Badge variant="outline" color="gray">
                  Model: {coach.modelLabel || 'CLI default'}
                </Badge>
              </Group>
            </Stack>
            <Group gap="xs">
              <Button
                size="xs"
                variant="default"
                onClick={() => send({ type: 'coachSettings' })}
              >
                Settings
              </Button>
              <Button
                size="xs"
                variant="default"
                disabled={!coach.unlocked || (coach.turns.length === 0 && !coach.running)}
                onClick={() => send({ type: 'coachClear' })}
              >
                Clear chat
              </Button>
            </Group>
          </Group>

          {!coach.unlocked && (
            <Alert color="blue" title="AI Coach is locked" py="xs">
              {coach.lockReason || 'Start or resume an attempt to use the AI Coach.'}
            </Alert>
          )}

          {coach.unlocked && !hasChecked && (
            <Alert color="blue" title="Pre-submission coaching" py="xs">
              Ask for a nudge, trace a small example, or ask a question without spoilers. Run Check once
              to unlock Diagnose, Translate, and Compare.
            </Alert>
          )}

          {coach.unlocked && hasChecked && coach.stale && (
            <Alert color="yellow" title="Edited since last check" py="xs">
              Your solution changed after the last check. AI Coach will use your current editor code
              alongside the last check result.
            </Alert>
          )}

          <Stack gap={4}>
            <Group gap="xs" wrap="wrap">
              <Button
                size="xs"
                variant={hasChecked ? 'light' : 'filled'}
                disabled={!canAsk}
                onClick={() => send({ type: 'coachGuide' })}
              >
                Guide me
              </Button>
              <Button
                size="xs"
                variant="light"
                disabled={!canAsk}
                onClick={() => send({ type: 'coachTrace' })}
              >
                Trace an example
              </Button>
              <Button
                size="xs"
                variant={hasChecked ? 'filled' : 'light'}
                disabled={!canAskPostCheck}
                onClick={() => send({ type: 'coachDiagnose' })}
              >
                Diagnose my attempt
              </Button>
              <Button
                size="xs"
                variant="light"
                disabled={!canAskPostCheck}
                onClick={() => send({ type: 'coachTranslate' })}
              >
                Translate my approach
              </Button>
              <Button
                size="xs"
                variant="light"
                disabled={!canAskPostCheck}
                onClick={() => send({ type: 'coachCompare' })}
              >
                Compare with optimal
              </Button>
              {coach.running && (
                <Button
                  size="xs"
                  variant="outline"
                  color="red"
                  onClick={() => send({ type: 'coachCancel' })}
                >
                  Cancel
                </Button>
              )}
            </Group>
            <Text size="xs" c="dimmed">
              Coaching prioritizes clean interview-accepted approaches first. Compare with optimal
              contrasts interview-accepted and bonus optimal approaches inferred from the problem
              statement, not a bundled reference solution.
            </Text>
          </Stack>
        </Stack>
      </div>

      <div className="coach-messages" role="region" aria-label="Coaching conversation">
        <Stack gap="sm">
          {coach.turns.length === 0 && !coach.running && !coach.error ? (
            <Text size="sm" c="dimmed">
              {coach.unlocked
                ? hasChecked
                  ? 'Choose a coaching action above or ask a follow-up question about your checked attempt.'
                  : 'Click Guide me, Trace an example, or ask a question below to get unstuck.'
                : 'Start or resume an attempt to get pre-submission guidance, or run Check to diagnose failures and compare approaches.'}
            </Text>
          ) : (
            coach.turns.map((turn, index) => {
              const isAssistant = turn.role === 'assistant';
              return (
                <Paper key={`${turn.createdAt}-${index}`} withBorder p="sm" radius="sm">
                  <Text size="xs" fw={600} c={isAssistant ? 'blue' : 'dimmed'} mb={6}>
                    {isAssistant ? 'AI Coach' : 'You'}
                  </Text>
                  <Markdown content={turn.markdown} />
                </Paper>
              );
            })
          )}

          {coach.running && (
            <Group gap="xs" wrap="nowrap" align="center" style={{ contain: 'layout paint' }}>
              <Loader size="xs" style={{ flexShrink: 0 }} />
              <Text size="sm" c="dimmed">
                AI Coach is analyzing your attempt...
              </Text>
            </Group>
          )}

          {coach.error && (
            <Alert color="red" title="Coach error">
              {coach.error}
            </Alert>
          )}
          <div ref={messagesEndRef} />
        </Stack>
      </div>

      <div className="coach-composer">
        <Stack gap="xs">
          <Textarea
            aria-label="Follow-up question"
            placeholder={
              coach.unlocked
                ? hasChecked
                  ? 'Ask a follow-up question (e.g., how do I turn my memoized recursion into a bottom-up loop?)'
                  : 'Ask where you are stuck (e.g., what state should I track, or why does greedy fail here?)'
                : 'Start an attempt first to ask the AI Coach'
            }
            rows={2}
            maxLength={MAX_FOLLOW_UP_CHARS}
            disabled={!canAsk}
            value={draft}
            onChange={(event) => setDraft(event.currentTarget.value)}
            onKeyDown={(event) => {
              if ((event.metaKey || event.ctrlKey) && event.key === 'Enter') {
                event.preventDefault();
                submitFollowUp();
              }
            }}
          />
          <Group justify="space-between" align="center">
            <Text size="xs" c="dimmed">
              {draft.length}/{MAX_FOLLOW_UP_CHARS}
            </Text>
            <Button
              size="xs"
              disabled={!canAsk || trimmedDraft.length === 0}
              onClick={submitFollowUp}
            >
              Ask
            </Button>
          </Group>
        </Stack>
      </div>
    </div>
  );
}
