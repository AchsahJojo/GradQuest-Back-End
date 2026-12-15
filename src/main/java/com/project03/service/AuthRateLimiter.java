package com.project03.service;

import org.springframework.stereotype.Component;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Simple in-memory sliding-window limiter for signup/login.
 * Keys are typically "ip:email".
 */
@Component
public class AuthRateLimiter {

  private static final int MAX_ATTEMPTS = 20;
  private static final long WINDOW_MS = 15 * 60 * 1000L;

  private final Map<String, Deque<Long>> hits = new ConcurrentHashMap<>();

  /**
   * @return true if the call is allowed; false if the caller should receive 429
   */
  public boolean tryAcquire(String key) {
    if (key == null || key.isBlank()) {
      key = "unknown";
    }
    long now = System.currentTimeMillis();
    Deque<Long> q = hits.computeIfAbsent(key, k -> new ArrayDeque<>());
    synchronized (q) {
      while (!q.isEmpty() && now - q.peekFirst() > WINDOW_MS) {
        q.removeFirst();
      }
      if (q.size() >= MAX_ATTEMPTS) {
        return false;
      }
      q.addLast(now);
      return true;
    }
  }
}
