package repository

import (
	"bytes"
	"context"
	"errors"
	"fmt"
	"time"

	"github.com/polka/backend/internal/model"
	"gorm.io/gorm"
	"gorm.io/gorm/clause"
	"gorm.io/gorm/logger"
)

var ErrEmailVerificationNotFound = errors.New("email verification not found")

func (r *UserRepository) CreateUserWithVerification(ctx context.Context, user *model.User, verification *model.EmailVerification) error {
	db := r.db.WithContext(ctx).Session(&gorm.Session{Logger: logger.Discard})
	return db.Transaction(func(tx *gorm.DB) error {
		user.EmailVerificationRequired = true
		if err := createUser(tx, user); err != nil {
			return err
		}

		verification.UserID = user.ID
		verification.Email = user.Email
		if err := tx.Create(verification).Error; err != nil {
			return fmt.Errorf("create email verification: %w", err)
		}
		return nil
	})
}

func (r *UserRepository) GetEmailVerificationByUserID(ctx context.Context, userID int64) (*model.EmailVerification, error) {
	var verification model.EmailVerification
	if err := r.db.WithContext(ctx).Where("user_id = ?", userID).Take(&verification).Error; err != nil {
		if errors.Is(err, gorm.ErrRecordNotFound) {
			return nil, ErrEmailVerificationNotFound
		}
		return nil, fmt.Errorf("get email verification by user ID: %w", err)
	}
	return &verification, nil
}

func (r *UserRepository) WithEmailVerification(ctx context.Context, id string, update func(*model.User, *model.EmailVerification) error) error {
	db := r.db.WithContext(ctx).Session(&gorm.Session{Logger: logger.Discard})
	return db.Transaction(func(tx *gorm.DB) error {
		lock := clause.Locking{Strength: "UPDATE"}

		var verification model.EmailVerification
		if err := tx.Clauses(lock).Where("id = ?", id).Take(&verification).Error; err != nil {
			if errors.Is(err, gorm.ErrRecordNotFound) {
				return ErrEmailVerificationNotFound
			}
			return fmt.Errorf("lock email verification: %w", err)
		}

		var user model.User
		if err := tx.Clauses(lock).Where("id = ?", verification.UserID).Take(&user).Error; err != nil {
			return fmt.Errorf("lock email verification user: %w", err)
		}

		original := verification
		original.CodeHash = bytes.Clone(verification.CodeHash)
		original.UsedAt = cloneTime(verification.UsedAt)
		verifiedAt := cloneTime(user.EmailVerifiedAt)
		if err := update(&user, &verification); err != nil {
			return err
		}

		if !equalTime(verifiedAt, user.EmailVerifiedAt) {
			if err := tx.Model(&model.User{}).Where("id = ?", original.UserID).
				Update("email_verified_at", user.EmailVerifiedAt).Error; err != nil {
				return fmt.Errorf("set email verified: %w", err)
			}
		}

		changes := emailVerificationChanges(original, verification)
		if len(changes) > 0 {
			if err := tx.Model(&model.EmailVerification{}).Where("id = ?", id).Updates(changes).Error; err != nil {
				return fmt.Errorf("update email verification: %w", err)
			}
		}
		return nil
	})
}

func emailVerificationChanges(original, current model.EmailVerification) map[string]any {
	changes := make(map[string]any)
	if !bytes.Equal(original.CodeHash, current.CodeHash) {
		changes["code_hash"] = current.CodeHash
	}
	if !original.SentAt.Equal(current.SentAt) {
		changes["sent_at"] = current.SentAt
	}
	if !original.ExpiresAt.Equal(current.ExpiresAt) {
		changes["expires_at"] = current.ExpiresAt
	}
	if original.Attempts != current.Attempts {
		changes["attempts"] = current.Attempts
	}
	if !equalTime(original.UsedAt, current.UsedAt) {
		changes["used_at"] = current.UsedAt
	}
	if original.SentCount != current.SentCount {
		changes["sent_count"] = current.SentCount
	}
	if !original.SendWindowStartedAt.Equal(current.SendWindowStartedAt) {
		changes["send_window_started_at"] = current.SendWindowStartedAt
	}
	return changes
}

func cloneTime(value *time.Time) *time.Time {
	if value == nil {
		return nil
	}
	copied := *value
	return &copied
}

func equalTime(left, right *time.Time) bool {
	if left == nil || right == nil {
		return left == right
	}
	return left.Equal(*right)
}
