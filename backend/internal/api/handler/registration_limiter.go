package handler

import (
	"sync"
	"time"
)

const (
	maxRegistrationsPerIP = 5
	registrationWindow    = 10 * time.Minute
)

type registrationAttempts struct {
	count     int
	expiresAt time.Time
}

type registrationLimiter struct {
	mu          sync.Mutex
	attempts    map[string]registrationAttempts
	nextCleanup time.Time
}

func (l *registrationLimiter) allow(ip string) bool {
	now := time.Now()
	l.mu.Lock()
	defer l.mu.Unlock()

	if l.attempts == nil {
		l.attempts = make(map[string]registrationAttempts)
	}
	if !now.Before(l.nextCleanup) {
		for key, attempts := range l.attempts {
			if !now.Before(attempts.expiresAt) {
				delete(l.attempts, key)
			}
		}
		l.nextCleanup = now.Add(registrationWindow)
	}

	attempts := l.attempts[ip]
	if !now.Before(attempts.expiresAt) {
		attempts = registrationAttempts{expiresAt: now.Add(registrationWindow)}
	}
	if attempts.count >= maxRegistrationsPerIP {
		return false
	}
	attempts.count++
	l.attempts[ip] = attempts
	return true
}
