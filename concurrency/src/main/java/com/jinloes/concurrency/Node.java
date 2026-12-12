package com.jinloes.concurrency;

import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class Node {

    private final Lock lock;

    public Node() {
        this(new ReentrantLock());
    }

    Node(Lock lock) {
        this.lock = lock;
    }

    public void propagateUpdate(String update, Node backup) {
        Objects.requireNonNull(backup, "backup");
        boolean done = false;
        while (!done) {
            boolean acquired = false;
            try {
                acquired = lock.tryLock(1, TimeUnit.SECONDS);
                if (acquired) {
                    log.info("Update received {}", update);
                    done = tryConfirmUpdate(backup, update);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            } finally {
                if (acquired) {
                    lock.unlock();
                }
            }
            if (!done) {
                if (Thread.currentThread().isInterrupted()) {
                    return;
                }
                try {
                    Thread.sleep(ThreadLocalRandom.current().nextLong(50, 250));
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
        }
    }

    private boolean tryConfirmUpdate(Node other, String update) {
        boolean acquired = false;
        try {
            acquired = other.lock.tryLock(1, TimeUnit.SECONDS);
            if (acquired) {
                log.info("Received confirm of update {} from {}", update, other);
                return true;
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            if (acquired) {
                other.lock.unlock();
            }
        }
        return false;
    }
}