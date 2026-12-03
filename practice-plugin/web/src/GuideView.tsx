import { Badge, Group, NavLink, Paper, Progress, Stack, Text, Title, Tooltip } from '@mantine/core';
import { IconCircle, IconCircleCheckFilled } from '@tabler/icons-react';
import { send } from './bridge';
import { difficultyColor, Markdown, Memberships, SectionLabel } from './common';
import type { Guide, GuideLevel, Membership, RecencyLevel } from './types';

const RECENCY_META: Record<RecencyLevel, { label: string; filled: number; className: string }> = {
  high: { label: 'Recent', filled: 3, className: 'recency-meter--high' },
  medium: { label: 'Moderate', filled: 2, className: 'recency-meter--medium' },
  low: { label: 'Older', filled: 1, className: 'recency-meter--low' },
};

function RecencyMeter({ level }: { level: RecencyLevel }) {
  const meta = RECENCY_META[level];
  return (
    <Tooltip label={`Recency: ${meta.label}`} withArrow>
      <span
        className={`recency-meter ${meta.className}`}
        role="img"
        aria-label={`Recency: ${meta.label}`}
      >
        {[1, 2, 3].map((bar) => (
          <span
            key={bar}
            className={bar <= meta.filled ? 'recency-bar recency-bar--filled' : 'recency-bar'}
          />
        ))}
      </span>
    </Tooltip>
  );
}

export function GuideView({ guide }: { guide: Guide }) {
  const exercises = guide.levels.flatMap((level) => level.exercises);
  const passed = exercises.filter((exercise) => exercise.passed).length;
  return (
    <Stack gap="md">
      <Stack gap={4}>
        <SectionLabel>{guide.kind === 'track' ? 'Practice track' : 'Study guide'}</SectionLabel>
        <Title order={3}>{guide.title}</Title>
        <Text c="dimmed" fs="italic" component="div">
          <Markdown content={guide.summary} />
        </Text>
      </Stack>

      <Paper withBorder p="sm">
        <Group justify="space-between">
          <Text size="sm" fw={600}>
            Progress
          </Text>
          <Text size="sm" c="dimmed">
            {passed}/{exercises.length} passed
          </Text>
        </Group>
        <Progress
          mt={6}
          color="teal"
          value={exercises.length === 0 ? 0 : (100 * passed) / exercises.length}
          aria-label="Guide progress"
        />
      </Paper>

      {guide.recencyUpdatedAt && (
        <Paper withBorder p="xs">
          <Group justify="space-between" gap="xs" wrap="wrap">
            <Text size="xs" fw={600}>
              Recency signal · updated {guide.recencyUpdatedAt}
            </Text>
            <Group gap="xs">
              <Group gap={4}>
                <RecencyMeter level="high" />
                <Text size="xs" c="dimmed">Recent</Text>
              </Group>
              <Group gap={4}>
                <RecencyMeter level="medium" />
                <Text size="xs" c="dimmed">Moderate</Text>
              </Group>
              <Group gap={4}>
                <RecencyMeter level="low" />
                <Text size="xs" c="dimmed">Older</Text>
              </Group>
            </Group>
          </Group>
          {guide.recencyNote && (
            <Text size="xs" c="dimmed" mt={4}>
              {guide.recencyNote}
            </Text>
          )}
        </Paper>
      )}

      <Markdown content={guide.lesson} />

      {guide.levels.map((level) => (
        <LevelSection key={level.level} level={level} kind={guide.kind} />
      ))}
    </Stack>
  );
}

function LevelSection({ level, kind }: { level: GuideLevel; kind: Guide['kind'] }) {
  const passed = level.exercises.filter((exercise) => exercise.passed).length;
  return (
    <Stack gap={4}>
      <Group gap="xs">
        <Title order={5}>{level.level}</Title>
        <Badge color={difficultyColor(level.level)} variant="light">
          {passed}/{level.exercises.length} passed
        </Badge>
      </Group>
      {level.exercises.length === 0 ? (
        <Text size="sm" c="dimmed">
          No {level.level} problems in this {kind === 'track' ? 'track' : 'guide'} yet.
        </Text>
      ) : (
        level.exercises.map((exercise) => (
          <NavLink
            key={exercise.id}
            label={exercise.title}
            description={exercise.topics.join(' · ')}
            active={exercise.selected}
            variant="light"
            leftSection={
              exercise.passed ? (
                <IconCircleCheckFilled size={16} color="var(--mantine-color-teal-6)" aria-label="Passed" />
              ) : (
                <IconCircle size={16} color="var(--mantine-color-dimmed)" aria-label="Not passed" />
              )
            }
            rightSection={exercise.recency ? <RecencyMeter level={exercise.recency} /> : undefined}
            onClick={() => send({ type: 'selectExercise', id: exercise.id })}
          />
        ))
      )}
    </Stack>
  );
}

export function ChooserView({ selected }: { selected: Membership | null }) {
  return (
    <Stack gap="md">
      <Text>Choose a guide above to study a topic, or a track to practice its list.</Text>
      {selected && (
        <Paper withBorder p="sm">
          <Stack gap="xs">
            <Text fw={600}>{selected.title}</Text>
            <Memberships guides={selected.guides} tracks={selected.tracks} />
          </Stack>
        </Paper>
      )}
    </Stack>
  );
}
