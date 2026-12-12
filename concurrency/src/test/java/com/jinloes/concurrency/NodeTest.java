package com.jinloes.concurrency;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class NodeTest {

  @Test
  void testPropagateUpdate() throws InterruptedException {
    CountDownLatch latch = new CountDownLatch(2);
    Node node = new Node();
    Node backUp = new Node();

    new Thread(() -> {
      node.propagateUpdate("update", backUp);
      latch.countDown();
    }).start();

    new Thread(() -> {
      backUp.propagateUpdate("update2", node);
      latch.countDown();
    }).start();

    assertThat(latch.await(2, TimeUnit.SECONDS)).isTrue();
  }

  @Test
  void retriesWhenOuterLockOrConfirmLockTimesOut() {
    AtomicInteger outerCalls = new AtomicInteger();
    AtomicInteger backupCalls = new AtomicInteger();
    Node node = new Node(new ScriptedLock(call -> call != 1, call -> {}, outerCalls));
    Node backup = new Node(new ScriptedLock(call -> call != 1, call -> {}, backupCalls));

    node.propagateUpdate("update", backup);

    assertThat(outerCalls.get()).isEqualTo(3);
    assertThat(backupCalls.get()).isEqualTo(2);
  }

  @Test
  void preservesInterruptStatusAndExitsImmediatelyWhenTryLockIsInterrupted() {
    AtomicInteger tryLockCalls = new AtomicInteger();
    Node node = new Node(new ScriptedLock(call -> {
      throw new InterruptedException("interrupted");
    }, call -> {}, tryLockCalls));

    try {
      node.propagateUpdate("update", new Node());
      assertThat(Thread.currentThread().isInterrupted()).isTrue();
      assertThat(tryLockCalls.get()).isEqualTo(1);
    } finally {
      Thread.interrupted();
    }
  }

  @Test
  void exitsPromptlyWhenInterruptedWithRealReentrantLock() throws InterruptedException {
    Node node = new Node();
    Node backup = new Node();
    CountDownLatch done = new CountDownLatch(1);
    java.util.concurrent.atomic.AtomicBoolean interruptPreserved = new java.util.concurrent.atomic.AtomicBoolean();

    Thread worker = new Thread(() -> {
      Thread.currentThread().interrupt();
      node.propagateUpdate("update", backup);
      interruptPreserved.set(Thread.currentThread().isInterrupted());
      done.countDown();
    });
    worker.start();

    assertThat(done.await(2, TimeUnit.SECONDS)).isTrue();
    assertThat(interruptPreserved.get()).isTrue();
  }

  @Test
  void waitsForBackupLockContentionBeforeConfirmingUpdate() throws InterruptedException {
    java.util.concurrent.locks.ReentrantLock backupLock = new java.util.concurrent.locks.ReentrantLock();
    Node node = new Node();
    Node backup = new Node(backupLock);
    CountDownLatch completed = new CountDownLatch(1);

    backupLock.lock();
    try {
      Thread worker = new Thread(() -> {
        node.propagateUpdate("update", backup);
        completed.countDown();
      });
      worker.start();

      assertThat(completed.await(300, TimeUnit.MILLISECONDS)).isFalse();
    } finally {
      backupLock.unlock();
    }

    assertThat(completed.await(3, TimeUnit.SECONDS)).isTrue();
  }

  @Test
  void exitsImmediatelyWhenBackupConfirmTryLockIsInterrupted() {
    AtomicInteger outerCalls = new AtomicInteger();
    AtomicInteger backupCalls = new AtomicInteger();
    Node node = new Node(new ScriptedLock(call -> true, call -> {}, outerCalls));
    Node backup = new Node(new ScriptedLock(call -> {
      throw new InterruptedException("backup interrupted");
    }, call -> {}, backupCalls));

    try {
      node.propagateUpdate("update", backup);
      assertThat(Thread.currentThread().isInterrupted()).isTrue();
      assertThat(outerCalls.get()).isEqualTo(1);
      assertThat(backupCalls.get()).isEqualTo(1);
    } finally {
      Thread.interrupted();
    }
  }

  @Test
  void exitsPromptlyWhenInterruptedDuringRetrySleep() throws InterruptedException {
    AtomicInteger outerCalls = new AtomicInteger();
    CountDownLatch enteredBackoff = new CountDownLatch(1);
    CountDownLatch done = new CountDownLatch(1);
    java.util.concurrent.atomic.AtomicBoolean interruptPreserved = new java.util.concurrent.atomic.AtomicBoolean();

    Node node = new Node(new ScriptedLock(call -> false, call -> enteredBackoff.countDown(), outerCalls));
    Thread worker = new Thread(() -> {
      node.propagateUpdate("update", new Node());
      interruptPreserved.set(Thread.currentThread().isInterrupted());
      done.countDown();
    });
    worker.start();

    assertThat(enteredBackoff.await(2, TimeUnit.SECONDS)).isTrue();
    long waitDeadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(2);
    while (worker.getState() != Thread.State.TIMED_WAITING && System.nanoTime() < waitDeadline) {
      Thread.onSpinWait();
    }
    assertThat(worker.getState()).isEqualTo(Thread.State.TIMED_WAITING);
    worker.interrupt();
    assertThat(done.await(2, TimeUnit.SECONDS)).isTrue();
    assertThat(interruptPreserved.get()).isTrue();
  }

  private static final class ScriptedLock implements Lock {
    @FunctionalInterface
    interface TryLockBehavior {
      boolean apply(int call) throws InterruptedException;
    }

    private final TryLockBehavior behavior;
    private final java.util.function.IntConsumer afterCall;
    private final AtomicInteger calls;

    ScriptedLock(TryLockBehavior behavior, java.util.function.IntConsumer afterCall, AtomicInteger calls) {
      this.behavior = behavior;
      this.afterCall = afterCall;
      this.calls = calls;
    }

    @Override
    public boolean tryLock(long time, TimeUnit unit) throws InterruptedException {
      int call = calls.incrementAndGet();
      try {
        return behavior.apply(call);
      } finally {
        afterCall.accept(call);
      }
    }

    @Override
    public void unlock() {
    }

    @Override
    public void lock() {
      throw new UnsupportedOperationException();
    }

    @Override
    public void lockInterruptibly() {
      throw new UnsupportedOperationException();
    }

    @Override
    public boolean tryLock() {
      throw new UnsupportedOperationException();
    }

    @Override
    public Condition newCondition() {
      throw new UnsupportedOperationException();
    }
  }
}