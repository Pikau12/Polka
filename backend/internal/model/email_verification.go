package model

import "time"

type EmailVerification struct {
	ID                  string
	UserID              int64
	Email               string
	CodeHash            []byte
	SentAt              time.Time
	ExpiresAt           time.Time
	Attempts            int
	UsedAt              *time.Time
	SentCount           int
	SendWindowStartedAt time.Time
}
