package model

import "time"

type User struct {
	ID                        int64
	BggID                     *int64
	Login                     string
	Username                  string
	PasswordHash              string
	Email                     string
	EmailVerificationRequired bool
	EmailVerifiedAt           *time.Time
}
