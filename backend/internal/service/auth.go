package service

import (
	"context"
	"crypto/hmac"
	"crypto/rand"
	"crypto/sha256"
	"encoding/base64"
	"errors"
	"fmt"
	"math/big"
	"time"

	"github.com/polka/backend/internal/api/dto"
	"github.com/polka/backend/internal/auth/jwt"
	"github.com/polka/backend/internal/model"
	"github.com/polka/backend/internal/repository"
)

type AuthRepository interface {
	CreateUserWithVerification(ctx context.Context, user *model.User, verification *model.EmailVerification) error
	FindByLogin(ctx context.Context, login string) (*model.User, error)
	GetByID(ctx context.Context, id int64) (*model.User, error)
	GetEmailVerificationByUserID(ctx context.Context, userID int64) (*model.EmailVerification, error)
	WithEmailVerification(ctx context.Context, id string, update func(*model.User, *model.EmailVerification) error) error
	CreateAuthSession(ctx context.Context, authSession *model.AuthSession) error
	FindAuthSessionByHash(ctx context.Context, hash string) (*model.AuthSession, error)
	RevokeAuthSession(ctx context.Context, id int64, revokedAt time.Time) error
}

type PasswordHasher interface {
	Hash(password string) (string, error)
	Compare(password string, hash string) error
}

type TokenManager interface {
	CreateAccessToken(userID int64) (*jwt.AccessToken, error)

	CreateRefreshToken() (*jwt.RefreshToken, error)
	HashRefreshToken(token string) string
}

type AuthService struct {
	authRepository AuthRepository
	passwordHasher PasswordHasher
	tokenManager   TokenManager
	emailSender    EmailSender
	emailSecret    []byte
}

func NewAuthService(authRepository AuthRepository, passwordHasher PasswordHasher, tokenManager TokenManager, emailSender EmailSender, emailSecret []byte) *AuthService {
	return &AuthService{
		authRepository: authRepository,
		passwordHasher: passwordHasher,
		tokenManager:   tokenManager,
		emailSender:    emailSender,
		emailSecret:    emailSecret,
	}
}

func (s *AuthService) Register(ctx context.Context, request dto.RegisterRequest) (*dto.RegisterResponse, error) {
	if !s.emailVerificationEnabled() {
		return nil, ErrEmailVerificationUnavailable
	}
	passwordHash, err := s.passwordHasher.Hash(request.Password)
	if err != nil {
		return nil, fmt.Errorf("could not hash password: %w", err)
	}

	user := model.User{
		Username:                  request.Username,
		Login:                     request.Login,
		Email:                     request.Email,
		PasswordHash:              passwordHash,
		EmailVerificationRequired: true,
	}

	verification := model.EmailVerification{ID: newEmailVerificationID(), Email: user.Email}
	code, err := s.issueEmailCode(&verification, time.Now().UTC())
	if err != nil {
		return nil, err
	}
	if err := s.authRepository.CreateUserWithVerification(ctx, &user, &verification); err != nil {
		if errors.Is(err, repository.ErrLoginAlreadyExists) || errors.Is(err, repository.ErrEmailAlreadyExists) {
			return nil, ErrUserAlreadyExists
		}
		return nil, fmt.Errorf("create user with email verification: %w", err)
	}

	return &dto.RegisterResponse{
		VerificationID: verification.ID,
		EmailSent:      s.sendEmailCode(ctx, user.Email, code) == nil,
	}, nil
}

const (
	emailCodeTTL       = 10 * time.Minute
	emailCodeAttempts  = 5
	emailResendDelay   = time.Minute
	emailSendWindow    = 24 * time.Hour
	emailSendsInWindow = 5
)

var (
	ErrEmailVerificationUnavailable = errors.New("email verification unavailable")
	ErrInvalidEmailVerification     = errors.New("invalid email verification")
	ErrEmailVerificationRateLimited = errors.New("email resend limit reached")
	ErrVerificationEmailDelivery    = errors.New("verification email delivery failed")
)

type EmailSender interface {
	Send(ctx context.Context, recipient, subject, body string) error
}

type EmailNotVerifiedError struct {
	VerificationID string
}

func (*EmailNotVerifiedError) Error() string {
	return "email_not_verified"
}

func (s *AuthService) VerifyEmail(ctx context.Context, verificationID, code string) error {
	if !s.emailVerificationEnabled() {
		return ErrEmailVerificationUnavailable
	}

	var invalidCode bool
	err := s.authRepository.WithEmailVerification(ctx, verificationID, func(user *model.User, verification *model.EmailVerification) error {
		now := time.Now().UTC()
		if !isPendingEmailVerification(user, verification) || !now.Before(verification.ExpiresAt) || verification.Attempts >= emailCodeAttempts {
			return ErrInvalidEmailVerification
		}

		expected := s.hashEmailCode(verification, code)
		if !hmac.Equal(expected, verification.CodeHash) {
			verification.Attempts++
			invalidCode = true
			return nil
		}

		user.EmailVerifiedAt = &now
		verification.UsedAt = &now
		verification.CodeHash = nil
		return nil
	})
	if errors.Is(err, repository.ErrEmailVerificationNotFound) || (err == nil && invalidCode) {
		return ErrInvalidEmailVerification
	}
	return err
}

func (s *AuthService) ResendEmailVerification(ctx context.Context, verificationID string) error {
	if !s.emailVerificationEnabled() {
		return ErrEmailVerificationUnavailable
	}

	var email, code string
	err := s.authRepository.WithEmailVerification(ctx, verificationID, func(user *model.User, verification *model.EmailVerification) error {
		if !isPendingEmailVerification(user, verification) {
			return ErrInvalidEmailVerification
		}

		now := time.Now().UTC()
		if now.Before(verification.SentAt.Add(emailResendDelay)) ||
			(now.Before(verification.SendWindowStartedAt.Add(emailSendWindow)) && verification.SentCount >= emailSendsInWindow) {
			return ErrEmailVerificationRateLimited
		}

		var err error
		code, err = s.issueEmailCode(verification, now)
		email = verification.Email
		return err
	})
	if errors.Is(err, repository.ErrEmailVerificationNotFound) {
		return ErrInvalidEmailVerification
	}
	if err != nil {
		return err
	}
	return s.sendEmailCode(ctx, email, code)
}

func (s *AuthService) emailVerificationEnabled() bool {
	return s.emailSender != nil && len(s.emailSecret) >= 32
}

func newEmailVerificationID() string {
	var id [32]byte
	_, _ = rand.Read(id[:])
	return base64.RawURLEncoding.EncodeToString(id[:])
}

func isPendingEmailVerification(user *model.User, verification *model.EmailVerification) bool {
	return user.EmailVerificationRequired && user.EmailVerifiedAt == nil &&
		verification.UsedAt == nil && verification.Email == user.Email
}

func (s *AuthService) issueEmailCode(verification *model.EmailVerification, now time.Time) (string, error) {
	for {
		value, err := rand.Int(rand.Reader, big.NewInt(1_000_000))
		if err != nil {
			return "", fmt.Errorf("generate email verification code: %w", err)
		}
		code := fmt.Sprintf("%06d", value.Int64())
		hash := s.hashEmailCode(verification, code)
		if hmac.Equal(hash, verification.CodeHash) {
			continue
		}
		if !now.Before(verification.SendWindowStartedAt.Add(emailSendWindow)) {
			verification.SendWindowStartedAt = now
			verification.SentCount = 0
		}
		verification.SentCount++
		verification.SentAt = now
		verification.ExpiresAt = now.Add(emailCodeTTL)
		verification.Attempts = 0
		verification.CodeHash = hash
		return code, nil
	}
}

func (s *AuthService) hashEmailCode(verification *model.EmailVerification, code string) []byte {
	mac := hmac.New(sha256.New, s.emailSecret)
	_, _ = fmt.Fprintf(mac, "%s\x00%s\x00%s", verification.ID, verification.Email, code)
	return mac.Sum(nil)
}

func (s *AuthService) sendEmailCode(ctx context.Context, email, code string) error {
	subject := "Polka — код подтверждения почты"
	body := fmt.Sprintf("Код подтверждения для Polka: %s\n\nКод действует 10 минут. Если вы не регистрировались в Polka, проигнорируйте это письмо.", code)
	if err := s.emailSender.Send(ctx, email, subject, body); err != nil {
		return ErrVerificationEmailDelivery
	}
	return nil
}

func (s *AuthService) Login(ctx context.Context, request dto.LoginRequest) (*jwt.AccessToken, *jwt.RefreshToken, error) {
	user, err := s.authRepository.FindByLogin(ctx, request.Login)
	if err != nil {
		if errors.Is(err, repository.ErrUserNotFound) {
			return nil, nil, ErrInvalidCredentials
		}

		return nil, nil, fmt.Errorf("find user: %w", err)
	}

	if err := s.passwordHasher.Compare(request.Password, user.PasswordHash); err != nil {
		return nil, nil, ErrInvalidCredentials
	}

	if user.EmailVerificationRequired && user.EmailVerifiedAt == nil {
		verification, err := s.authRepository.GetEmailVerificationByUserID(ctx, user.ID)
		if err != nil {
			return nil, nil, fmt.Errorf("find pending email verification: %w", err)
		}
		return nil, nil, &EmailNotVerifiedError{VerificationID: verification.ID}
	}

	accessToken, err := s.tokenManager.CreateAccessToken(user.ID)
	if err != nil {
		return nil, nil, fmt.Errorf("create access token: %w", err)
	}

	refreshToken, err := s.tokenManager.CreateRefreshToken()
	if err != nil {
		return nil, nil, fmt.Errorf("create refresh token: %w", err)
	}

	authSession := &model.AuthSession{
		UserID:           user.ID,
		RefreshTokenHash: s.tokenManager.HashRefreshToken(refreshToken.Value),
		ExpiresAt:        refreshToken.ExpiresAt,
	}

	if err := s.authRepository.CreateAuthSession(ctx, authSession); err != nil {
		return nil, nil, fmt.Errorf("create auth session: %w", err)
	}

	return accessToken, refreshToken, nil
}

func (s *AuthService) Refresh(ctx context.Context, request dto.RefreshRequest) (*jwt.AccessToken, *jwt.RefreshToken, error) {
	hash := s.tokenManager.HashRefreshToken(request.RefreshToken)

	authSession, err := s.authRepository.FindAuthSessionByHash(ctx, hash)
	if err != nil {
		if errors.Is(err, repository.ErrAuthSessionNotFound) {
			return nil, nil, ErrInvalidRefreshToken
		}

		return nil, nil, fmt.Errorf("find auth session: %w", err)
	}

	if authSession.ExpiresAt.Before(time.Now()) {
		return nil, nil, ErrInvalidRefreshToken
	}

	if authSession.RevokedAt != nil {
		return nil, nil, ErrInvalidRefreshToken
	}

	user, err := s.authRepository.GetByID(ctx, authSession.UserID)
	if errors.Is(err, repository.ErrUserNotFound) {
		return nil, nil, ErrInvalidRefreshToken
	}
	if err != nil {
		return nil, nil, fmt.Errorf("find auth session user: %w", err)
	}
	if user.EmailVerificationRequired && user.EmailVerifiedAt == nil {
		return nil, nil, ErrInvalidRefreshToken
	}

	accessToken, err := s.tokenManager.CreateAccessToken(authSession.UserID)
	if err != nil {
		return nil, nil, fmt.Errorf("create access token: %w", err)
	}

	refreshToken, err := s.tokenManager.CreateRefreshToken()
	if err != nil {
		return nil, nil, fmt.Errorf("create refresh token: %w", err)
	}

	if err := s.authRepository.RevokeAuthSession(ctx, authSession.ID, time.Now()); err != nil {
		return nil, nil, fmt.Errorf("revoke auth session: %w", err)
	}

	if err := s.authRepository.CreateAuthSession(ctx, &model.AuthSession{
		UserID:           authSession.UserID,
		RefreshTokenHash: s.tokenManager.HashRefreshToken(refreshToken.Value),
		ExpiresAt:        refreshToken.ExpiresAt,
	}); err != nil {
		return nil, nil, fmt.Errorf("create auth session: %w", err)
	}

	return accessToken, refreshToken, nil
}

func (s *AuthService) Logout(ctx context.Context, request dto.LogoutRequest) error {
	hash := s.tokenManager.HashRefreshToken(request.RefreshToken)

	authSession, err := s.authRepository.FindAuthSessionByHash(ctx, hash)
	if err != nil {
		if errors.Is(err, repository.ErrAuthSessionNotFound) {
			return ErrInvalidRefreshToken
		}

		return fmt.Errorf("find auth session: %w", err)
	}

	if authSession.RevokedAt != nil {
		return ErrInvalidRefreshToken
	}

	if err := s.authRepository.RevokeAuthSession(ctx, authSession.ID, time.Now()); err != nil {
		return fmt.Errorf("update auth session: %w", err)
	}

	return nil
}
