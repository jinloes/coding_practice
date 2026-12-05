import { useState } from 'react';
import { Badge, Group, NavLink, Paper, Progress, SegmentedControl, Stack, Text, Title, Tooltip } from '@mantine/core';
import { IconCircle, IconCircleCheckFilled } from '@tabler/icons-react';
import { send } from './bridge';
import { difficultyColor, Markdown, Memberships, SectionLabel } from './common';
import type { Guide, GuideExercise, GuideLevel, Membership, RecencyLevel } from './types';

type SortMode = 'difficulty' | 'recency';

const RECENCY_ORDER: RecencyLevel[] = ['high', 'medium', 'low'];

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
  const [sortBy, setSortBy] = useState<SortMode>('difficulty');
  const exercisesWithDifficulty = guide.levels.flatMap((level) =>
    level.exercises.map((exercise) => ({ ...exercise, difficulty: level.level })),
  );
  const passed = exercisesWithDifficulty.filter((exercise) => exercise.passed).length;
  const hasRecency = exercisesWithDifficulty.some((exercise) => exercise.recency != null);
  const effectiveSort: SortMode = hasRecency ? sortBy : 'difficulty';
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
            {passed}/{exercisesWithDifficulty.length} passed
          </Text>
        </Group>
        <Progress
          mt={6}
          color="teal"
          value={exercisesWithDifficulty.length === 0 ? 0 : (100 * passed) / exercisesWithDifficulty.length}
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

      {hasRecency && (
        <Group justify="space-between" align="center" gap="xs">
          <Text size="xs" fw={600} c="dimmed">
            Sort problems
          </Text>
          <SegmentedControl
            size="xs"
            aria-label="Sort problems"
            value={effectiveSort}
            onChange={(value) => setSortBy(value as SortMode)}
            data={[
              { value: 'difficulty', label: 'Difficulty' },
              { value: 'recency', label: 'Most recent' },
            ]}
          />
        </Group>
      )}

      {effectiveSort === 'recency' ? (
        <RecencySections exercises={exercisesWithDifficulty} />
      ) : (
        guide.levels.map((level) => (
          <LevelSection key={level.level} level={level} kind={guide.kind} />
        ))
      )}
    </Stack>
  );
}

type RatedExercise = GuideExercise & { difficulty: string };

function RecencySections({ exercises }: { exercises: RatedExercise[] }) {
  const unrated = exercises.filter((exercise) => exercise.recency == null);
  return (
    <>
      {RECENCY_ORDER.map((level) => {
        const items = exercises.filter((exercise) => exercise.recency === level);
        const passed = items.filter((exercise) => exercise.passed).length;
        const meta = RECENCY_META[level];
        return (
          <Stack key={level} gap={4}>
            <Group gap="xs">
              <RecencyMeter level={level} />
              <Title order={5}>{meta.label}</Title>
              <Badge color="gray" variant="light">
                {passed}/{items.length} passed
              </Badge>
            </Group>
            {items.length === 0 ? (
              <Text size="sm" c="dimmed">
                No {meta.label.toLowerCase()} problems in this track yet.
              </Text>
            ) : (
              items.map((exercise) => (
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
                  rightSection={
                    <Badge color={difficultyColor(exercise.difficulty)} variant="light" size="xs">
                      {exercise.difficulty}
                    </Badge>
                  }
                  onClick={() => send({ type: 'selectExercise', id: exercise.id })}
                />
              ))
            )}
          </Stack>
        );
      })}
      {unrated.length > 0 && (
        <Stack gap={4}>
          <Group gap="xs">
            <Title order={5}>Unrated</Title>
            <Badge color="gray" variant="light">
              {unrated.filter((exercise) => exercise.passed).length}/{unrated.length} passed
            </Badge>
          </Group>
          {unrated.map((exercise) => (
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
              rightSection={
                <Badge color={difficultyColor(exercise.difficulty)} variant="light" size="xs">
                  {exercise.difficulty}
                </Badge>
              }
              onClick={() => send({ type: 'selectExercise', id: exercise.id })}
            />
          ))}
        </Stack>
      )}
    </>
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
