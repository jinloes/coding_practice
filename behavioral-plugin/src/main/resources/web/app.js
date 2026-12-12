(() => {
  let state = null;
  let query = '';
  let trackFilter = 'microsoft-core-values';
  let competencyFilter = 'all';
  let sortOrder = 'recent';
  let timerSeconds = 300;
  let timerRunning = false;
  let timerId = null;
  let timerDisplayEl = null;
  let timerToggleBtn = null;
  const followUpDrafts = new Map();

  const RECENCY_LABELS = { high: 'Recent', medium: 'Moderate', low: 'Older' };
  const RECENCY_RANK = { high: 0, medium: 1, low: 2 };

  function send(event) {
    if (typeof window.behavioralSend === 'function') {
      window.behavioralSend(JSON.stringify(event));
    }
  }

  function el(tag, attrs = {}, ...children) {
    const node = document.createElement(tag);
    for (const [k, v] of Object.entries(attrs)) {
      if (k === 'className') node.className = v;
      else if (k.startsWith('on') && typeof v === 'function') node.addEventListener(k.slice(2).toLowerCase(), v);
      else if (k === 'disabled' || k === 'selected') node[k] = Boolean(v);
      else if (k === 'value') node.value = v;
      else node.setAttribute(k, String(v));
    }
    for (const child of children) {
      if (child == null) continue;
      node.appendChild(typeof child === 'string' ? document.createTextNode(child) : child);
    }
    return node;
  }

  function applyTheme(theme) {
    if (!theme) return;
    const root = document.documentElement.style;
    root.setProperty('--bg', theme.background);
    root.setProperty('--fg', theme.foreground);
    root.setProperty('--muted', theme.secondary);
    root.setProperty('--border', theme.border);
    root.setProperty('--accent', theme.accent);
    root.setProperty('--font', theme.fontFamily);
    root.setProperty('--font-size', `${theme.fontSize}px`);
  }

  function formatTimer(sec) {
    const m = Math.floor(sec / 60);
    const s = sec % 60;
    return `${String(m).padStart(2, '0')}:${String(s).padStart(2, '0')}`;
  }

  function updateTimerUi() {
    if (timerDisplayEl) {
      timerDisplayEl.textContent = `STAR Timer: ${formatTimer(timerSeconds)}`;
    }
    if (timerToggleBtn) {
      timerToggleBtn.textContent = timerRunning ? 'Pause' : 'Start 5m';
    }
  }

  function toggleTimer() {
    if (timerRunning) {
      clearInterval(timerId);
      timerId = null;
      timerRunning = false;
    } else {
      timerRunning = true;
      timerId = setInterval(() => {
        if (timerSeconds > 0) timerSeconds -= 1;
        else { clearInterval(timerId); timerId = null; timerRunning = false; }
        updateTimerUi();
      }, 1000);
    }
    updateTimerUi();
  }

  function filteredQuestions(activeRecency, effectiveSort) {
    const qLower = query.trim().toLowerCase();
    let filtered = state.questions.filter((q) => {
      if (trackFilter !== 'all' && !q.tracks.includes(trackFilter)) return false;
      if (competencyFilter !== 'all' && q.competency !== competencyFilter) return false;
      if (qLower && !`${q.title} ${q.competency} ${q.summary}`.toLowerCase().includes(qLower)) return false;
      return true;
    });
    if (effectiveSort === 'recent' && activeRecency) {
      filtered = [...filtered].sort((a, b) => {
        const ra = RECENCY_RANK[activeRecency.levels[a.id]] ?? 3;
        const rb = RECENCY_RANK[activeRecency.levels[b.id]] ?? 3;
        return ra - rb;
      });
    }
    return filtered;
  }

  function populateQuestionList(listEl, activeRecency, effectiveSort) {
    listEl.textContent = '';
    const filtered = filteredQuestions(activeRecency, effectiveSort);
    if (filtered.length === 0) {
      listEl.appendChild(el('div', { className: 'muted', style: 'padding:10px' }, 'No questions match current filters.'));
      return;
    }
    for (const q of filtered) {
      const levelKey = activeRecency ? activeRecency.levels[q.id] : null;
      const badges = el('div', { className: 'badges' },
        levelKey ? el('span', { className: `badge badge-${levelKey}` }, RECENCY_LABELS[levelKey]) : null,
        q.reviewed ? el('span', { className: 'badge badge-verdict' }, q.verdict || 'Reviewed') : null,
        el('span', { className: 'badge' }, q.competency)
      );
      listEl.appendChild(el('button', {
        className: `q-item${q.selected ? ' active' : ''}`,
        onClick: () => send({ type: 'selectQuestion', id: q.id }),
      },
        el('div', {},
          el('div', { className: 'q-title' }, q.title),
          el('div', { className: 'muted' }, q.summary)
        ),
        badges
      ));
    }
  }

  function render() {
    const root = document.getElementById('app');
    if (!root || !state) return;
    applyTheme(state.theme);
    root.textContent = '';
    timerDisplayEl = null;
    timerToggleBtn = null;

    const activeTrack = state.tracks.find((t) => t.id === trackFilter) || null;
    const activeRecency = activeTrack ? activeTrack.recency : null;
    const effectiveSort = activeRecency ? sortOrder : 'default';

    const competencies = Array.from(new Set(state.questions.map((q) => q.competency))).sort();

    const reviewedCount = state.questions.filter((q) => q.reviewed).length;
    const passingCount = state.questions.filter((q) => q.verdict === 'Strong hire' || q.verdict === 'Hire').length;

    const levelSelect = el('select', {
      'aria-label': 'Target level',
      style: 'width:auto',
      onChange: (e) => send({ type: 'selectLevel', level: e.target.value }),
    }, ...state.levels.map((lvl) => el('option', { value: lvl, selected: lvl === state.targetLevel }, lvl)));

    const header = el('div', { className: 'row-between' },
      el('div', { className: 'muted' }, `Reviewed ${reviewedCount}/${state.questions.length} · Hire+: ${passingCount}`),
      el('div', { className: 'row' },
        levelSelect,
        el('button', { onClick: () => send({ type: 'openSettings' }) }, 'Settings')
      )
    );

    const list = el('div', { className: 'q-list' });
    populateQuestionList(list, activeRecency, effectiveSort);

    const searchInput = el('input', {
      placeholder: 'Search behavioral prompts or competencies...',
      value: query,
      onInput: (e) => {
        query = e.target.value;
        populateQuestionList(list, activeRecency, effectiveSort);
      },
    });

    const trackSelect = el('select', {
      'aria-label': 'Track filter',
      onChange: (e) => { trackFilter = e.target.value; render(); },
    },
      el('option', { value: 'all', selected: trackFilter === 'all' }, 'All tracks'),
      ...state.tracks.map((t) => el('option', { value: t.id, selected: t.id === trackFilter }, t.title))
    );

    const compSelect = el('select', {
      'aria-label': 'Competency filter',
      onChange: (e) => { competencyFilter = e.target.value; render(); },
    },
      el('option', { value: 'all', selected: competencyFilter === 'all' }, 'All competencies'),
      ...competencies.map((c) => el('option', { value: c, selected: c === competencyFilter }, c))
    );

    const sortSelect = el('select', {
      'aria-label': 'Sort order',
      disabled: !activeRecency,
      onChange: (e) => { sortOrder = e.target.value; render(); },
    },
      el('option', { value: 'default', selected: effectiveSort === 'default' }, 'Default order'),
      el('option', { value: 'recent', selected: effectiveSort === 'recent' }, 'Most recent')
    );

    const children = [
      header,
      searchInput,
      el('div', { className: 'grid-2' }, trackSelect, compSelect),
      el('div', { className: 'row-between' },
        el('div', { className: 'muted' }, activeTrack ? activeTrack.summary : 'All behavioral questions'),
        el('div', { style: 'min-width:130px' }, sortSelect)
      ),
      activeRecency ? el('div', { className: 'muted' }, `${activeRecency.note} (Updated ${activeRecency.updatedAt})`) : null,
      state.error ? el('div', { className: 'card error' }, state.error) : null,
      list,
    ];

    if (state.selected) {
      const sel = state.selected;
      const attemptSelect = sel.attempts.length > 0
        ? el('select', {
            style: 'width:auto;min-width:180px',
            onChange: (e) => send({ type: 'selectAttempt', id: e.target.value }),
          }, ...sel.attempts.map((a) => el('option', { value: a.id, selected: a.id === sel.selectedAttempt }, a.label)))
        : null;

      timerDisplayEl = el('span', { className: 'muted' }, `STAR Timer: ${formatTimer(timerSeconds)}`);
      timerToggleBtn = el('button', { onClick: toggleTimer }, timerRunning ? 'Pause' : 'Start 5m');

      const selectedCard = el('div', { className: 'card stack' },
        el('div', { className: 'row-between' },
          el('h2', {}, sel.title),
          el('span', { className: 'badge' }, `${sel.competency} · ${sel.level}`)
        ),
        el('div', {}, sel.prompt),
        el('div', { className: 'row-between' },
          el('div', { className: 'row' },
            timerDisplayEl,
            timerToggleBtn,
            el('button', { onClick: () => { timerSeconds = 300; updateTimerUi(); } }, 'Reset')
          ),
          el('button', { className: 'primary', onClick: () => send({ type: 'newAttempt', id: sel.id }) }, '+ New Story Draft')
        ),
        sel.attempts.length > 0 ? el('div', { className: 'row' },
          attemptSelect,
          el('button', { onClick: () => send({ type: 'openAttempt', id: sel.selectedAttempt }) }, 'Open story.md'),
          el('button', {
            disabled: sel.hints.length >= sel.hintCount,
            onClick: () => send({ type: 'revealHint', id: sel.selectedAttempt }),
          }, `Hint (${sel.hints.length}/${sel.hintCount})`),
          el('button', {
            className: 'primary',
            disabled: state.running,
            onClick: () => send({ type: 'requestFeedback', id: sel.selectedAttempt }),
          }, state.running ? 'Reviewing...' : 'Ask Copilot Interviewer'),
          state.running ? el('button', { onClick: () => send({ type: 'cancelFeedback' }) }, 'Cancel') : null,
          el('button', { onClick: () => send({ type: 'deleteAttempt', id: sel.selectedAttempt }) }, 'Delete')
        ) : el('div', { className: 'muted' }, 'Click "+ New Story Draft" to open a STAR+R template in the editor.'),
        sel.hints.length > 0 ? el('div', {},
          el('h3', {}, 'Coaching Hints'),
          el('ul', {}, ...sel.hints.map((h) => el('li', {}, h)))
        ) : null,
        el('div', {},
          el('h3', {}, 'Likely Interviewer Follow-Ups'),
          el('ul', {}, ...sel.followUps.map((f) => el('li', {}, f)))
        )
      );
      children.push(selectedCard);

      if (state.reviews.length > 0) {
        const latest = state.reviews[0];
        const draftKey = sel.selectedAttempt || '';
        const followUpInput = el('textarea', {
          placeholder: 'Draft your spoken response to the interviewer follow-up questions...',
          value: followUpDrafts.get(draftKey) || '',
          onInput: (e) => { followUpDrafts.set(draftKey, e.target.value); },
        });
        const fbCard = el('div', { className: 'card stack' },
          el('div', { className: 'row-between' },
            el('h3', {}, `Latest Feedback (${latest.level} · ${latest.round})`),
            el('span', { className: 'badge badge-verdict' }, latest.verdict || 'Unparsed')
          ),
          latest.stale ? el('div', { className: 'muted' }, 'Story edited since this review — re-run to refresh.') : null,
          el('div', {}, latest.parsed ? latest.summary : latest.raw),
          latest.dimensions.length > 0 ? el('div', { className: 'stack' },
            ...latest.dimensions.map((d) => el('div', { className: 'card' },
              el('div', { className: 'row-between' },
                el('strong', {}, d.name),
                el('span', { className: 'badge' }, `${d.score}/4`)
              ),
              d.strengths.length ? el('div', { className: 'muted' }, `Strengths: ${d.strengths.join('; ')}`) : null,
              d.gaps.length ? el('div', { className: 'muted' }, `Gaps: ${d.gaps.join('; ')}`) : null
            ))
          ) : null,
          latest.missedSignals.length > 0 ? el('div', {},
            el('h3', {}, 'Missed Signals'),
            el('ul', {}, ...latest.missedSignals.map((m) => el('li', {}, m)))
          ) : null,
          latest.followUpQuestions.length > 0 ? el('div', { className: 'stack' },
            el('h3', {}, 'Interviewer Follow-Up Probes'),
            el('ul', {}, ...latest.followUpQuestions.map((q) => el('li', {}, q))),
            followUpInput,
            el('button', {
              className: 'primary',
              disabled: state.running,
              onClick: () => {
                const answers = followUpDrafts.get(draftKey) || '';
                followUpDrafts.delete(draftKey);
                send({ type: 'submitFollowUp', id: sel.selectedAttempt, answers });
              },
            }, 'Submit Follow-Up Response')
          ) : null
        );
        children.push(fbCard);
      }
    }

    root.appendChild(el('div', { className: 'stack' }, ...children));
  }

  window.behavioralRender = (nextState) => {
    state = nextState;
    render();
  };
})();
