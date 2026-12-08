import { useEffect, useRef, useState } from 'react';
import { Accordion, Badge, Button, Code, Group, NavLink, Paper, Stack, Text, ThemeIcon, Title, Tooltip } from '@mantine/core';
import { IconCheck, IconCircle, IconCircleCheckFilled } from '@tabler/icons-react';
import { send } from './bridge';
import { DifficultyBadge, Markdown, Memberships, SectionLabel } from './common';
import type { Problem } from './types';

export function ProblemView({ problem }: { problem: Problem | null }) {
  const [copied, setCopied] = useState(false);
  const [easierTopic, setEasierTopic] = useState<string>('All');
  const copyTimer = useRef<number | null>(null);

  useEffect(() => () => {
    if (copyTimer.current !== null) {
      window.clearTimeout(copyTimer.current);
    }
  }, []);

  useEffect(() => {
    setEasierTopic('All');
  }, [problem?.id]);

  if (!problem) {
    return (
      <Stack gap="xs" align="flex-start">
        <Text c="dimmed">No exercises match these filters.</Text>
        <Button variant="light" size="xs" onClick={() => send({ type: 'clearFilters' })}>
          Reset filters
        </Button>
      </Stack>
    );
  }

  const runDisabledReason = problem.hasAttempt
    ? 'Wait for the active run to finish'
    : 'Start an attempt to run examples';

  const easierAll = problem.easier ?? [];
  const easierByTopic = problem.easierByTopic ?? {};
  const easierTopics = Object.keys(easierByTopic);
  const activeEasierTopic = easierTopic !== 'All' && easierByTopic[easierTopic] ? easierTopic : 'All';
  const displayedEasier = activeEasierTopic === 'All' ? easierAll : (easierByTopic[activeEasierTopic] ?? []);

  return (
    <Stack gap="md">
      <Stack gap={6}>
        <Group gap="xs" wrap="nowrap">
          <Title order={3}>{problem.title}</Title>
          {problem.passed && (
            <Tooltip label="Passed a full check before">
              <ThemeIcon color="teal" size="sm" radius="xl" aria-label="Passed">
                <IconCheck size={14} />
              </ThemeIcon>
            </Tooltip>
          )}
        </Group>
        <Group gap={6} wrap="wrap">
          <DifficultyBadge difficulty={problem.difficulty} />
          {problem.topics.map((topic) => (
            <Badge key={topic} color="gray" variant="light" size="sm" style={{ textTransform: 'none' }}>
              {topic}
            </Badge>
          ))}
        </Group>
        <Text size="sm" c="dimmed">
          {problem.acceptedTime
            ? `Interview-accepted: ${problem.acceptedTime} time, ${problem.acceptedSpace} space · Optimal: ${problem.intendedTime} time, ${problem.intendedSpace} space`
            : `Target: ${problem.intendedTime} time, ${problem.intendedSpace} space`}
        </Text>
        <Group gap="xs" mt={4}>
          <Button size="sm" onClick={() => send({ type: 'startOrOpen' })}>
            {problem.hasAttempt ? 'Open Solution.java' : 'Start Attempt'}
          </Button>
          <Tooltip label={runDisabledReason} disabled={problem.canRunExamples}>
            <span style={{ display: 'inline-block' }}>
              <Button
                size="sm"
                variant="default"
                disabled={!problem.canRunExamples}
                onClick={() => send({ type: 'runExamples' })}
              >
                Run Examples
              </Button>
            </span>
          </Tooltip>
        </Group>
      </Stack>

      <Markdown content={problem.statement} />

      {problem.diagram && (
        <Stack gap="xs">
          <SectionLabel>Illustration</SectionLabel>
          <Paper withBorder p="xs" className="problem-diagram-frame">
            <img
              src={problem.diagram.dataUri}
              alt={problem.diagram.alt}
              className="problem-diagram-img"
            />
          </Paper>
        </Stack>
      )}

      <Stack gap="xs">
        <SectionLabel>Visible examples</SectionLabel>
        {problem.examples.map((example, index) => (
          <Paper key={`${problem.id}-example-${index}`} withBorder p="sm">
            <Stack gap={6}>
              <Text size="sm" fw={600}>
                Example {index + 1}
              </Text>
              <Field label="Input" value={example.input} />
              <Field label="Output" value={example.output} />
            </Stack>
          </Paper>
        ))}
      </Stack>

      <Accordion variant="contained" transitionDuration={0}>
        <Accordion.Item value="input">
          <Accordion.Control>Custom input format</Accordion.Control>
          <Accordion.Panel>
            <Stack gap="xs">
              <Field label="Format" value={problem.inputSyntax} />
              <Field label="Sample input" value={problem.sampleInput} />
              <Group gap="xs">
                <Button
                  size="sm"
                  variant="default"
                  onClick={() => {
                    void copyText(problem.sampleInput).then((ok) => {
                      if (!ok) {
                        return;
                      }
                      setCopied(true);
                      if (copyTimer.current !== null) {
                        window.clearTimeout(copyTimer.current);
                      }
                      copyTimer.current = window.setTimeout(() => {
                        setCopied(false);
                        copyTimer.current = null;
                      }, 2000);
                    });
                  }}
                >
                  Copy sample input
                </Button>
                <Tooltip label={runDisabledReason} disabled={problem.canRunExamples}>
                  <span style={{ display: 'inline-block' }}>
                    <Button
                      size="sm"
                      variant="light"
                      disabled={!problem.canRunExamples}
                      onClick={() => send({ type: 'runSample' })}
                    >
                      Run sample
                    </Button>
                  </span>
                </Tooltip>
                {copied && (
                  <Text size="sm" c="teal">
                    Copied
                  </Text>
                )}
              </Group>
            </Stack>
          </Accordion.Panel>
        </Accordion.Item>
      </Accordion>

      {easierAll.length > 0 && (
        <Stack gap={4}>
          <SectionLabel>Easier warm-up problems</SectionLabel>
          <Text size="xs" c="dimmed">
            Practice an easier problem with the same data structure, algorithm, or pattern
          </Text>
          {easierTopics.length > 1 && (
            <Group gap={6} wrap="wrap" mb={2}>
              {['All', ...easierTopics].map((topic) => (
                <Button
                  key={topic}
                  size="compact-xs"
                  variant={activeEasierTopic === topic ? 'filled' : 'light'}
                  aria-pressed={activeEasierTopic === topic}
                  onClick={() => setEasierTopic(topic)}
                >
                  {topic}
                </Button>
              ))}
            </Group>
          )}
          {displayedEasier.map((item) => (
            <NavLink
              key={item.id}
              label={item.title}
              description={item.topics.join(' · ')}
              variant="light"
              leftSection={
                item.passed ? (
                  <IconCircleCheckFilled size={16} color="var(--mantine-color-teal-6)" aria-label="Passed" />
                ) : (
                  <IconCircle size={16} color="var(--mantine-color-dimmed)" aria-label="Not passed" />
                )
              }
              rightSection={<DifficultyBadge difficulty={item.difficulty} />}
              onClick={() => send({ type: 'selectExercise', id: item.id })}
            />
          ))}
        </Stack>
      )}

      {problem.similar && problem.similar.length > 0 && (
        <Stack gap={4}>
          <SectionLabel>Similar problems</SectionLabel>
          {problem.similar.map((item) => (
            <NavLink
              key={item.id}
              label={item.title}
              variant="light"
              leftSection={
                item.passed ? (
                  <IconCircleCheckFilled size={16} color="var(--mantine-color-teal-6)" aria-label="Passed" />
                ) : (
                  <IconCircle size={16} color="var(--mantine-color-dimmed)" aria-label="Not passed" />
                )
              }
              rightSection={<DifficultyBadge difficulty={item.difficulty} />}
              onClick={() => send({ type: 'selectExercise', id: item.id })}
            />
          ))}
        </Stack>
      )}

      <Memberships guides={problem.guides} tracks={problem.tracks} />
    </Stack>
  );
}

async function copyText(value: string): Promise<boolean> {
  const clipboard = navigator.clipboard;
  if (clipboard && typeof clipboard.writeText === 'function') {
    try {
      await clipboard.writeText(value);
      return true;
    } catch {
      return fallbackCopy(value);
    }
  }
  return fallbackCopy(value);
}

function fallbackCopy(value: string): boolean {
  const area = document.createElement('textarea');
  area.value = value;
  area.setAttribute('readonly', 'true');
  area.style.position = 'fixed';
  area.style.opacity = '0';
  document.body.appendChild(area);
  area.select();
  try {
    return document.execCommand?.('copy') === true;
  } catch {
    return false;
  } finally {
    document.body.removeChild(area);
  }
}

function Field({ label, value }: { label: string; value: string }) {
  return (
    <div>
      <Text size="sm" c="dimmed">
        {label}
      </Text>
      <Code block style={{ whiteSpace: 'pre-wrap', wordBreak: 'break-word' }}>
        {value}
      </Code>
    </div>
  );
}
