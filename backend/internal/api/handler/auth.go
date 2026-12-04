package handler

import (
	"encoding/base64"
	"errors"
	"log/slog"
	"net/http"

	"github.com/gin-gonic/gin"
	"github.com/polka/backend/internal/api/dto"
	"github.com/polka/backend/internal/service"
)

type AuthHandler struct {
	service       *service.AuthService
	log           *slog.Logger
	registrations registrationLimiter
}

func NewAuthHandler(authService *service.AuthService, log *slog.Logger) *AuthHandler {
	return &AuthHandler{service: authService, log: log}
}

func (h *AuthHandler) Register(c *gin.Context) {
	c.Request.Body = http.MaxBytesReader(c.Writer, c.Request.Body, 16<<10)
	request := dto.RegisterRequest{}

	if err := c.ShouldBindJSON(&request); err != nil {
		c.JSON(http.StatusBadRequest, gin.H{"error": "bad request"})
		return
	}

<<<<<<< HEAD
	if !h.registrations.allow(c.RemoteIP()) {
		c.JSON(http.StatusTooManyRequests, gin.H{"error": "registration_rate_limited"})
=======
	if err := h.service.Register(c.Request.Context(), request); err != nil {
		if errors.Is(err, service.ErrUserAlreadyExists) {
			c.JSON(http.StatusConflict, gin.H{"error": "user already exists"})
			return
		}

		h.log.ErrorContext(
			c.Request.Context(),
			"failed to register user",
			slog.Any("error", err),
		)
		c.JSON(http.StatusInternalServerError, gin.H{"error": "internal server error"})
>>>>>>> origin/feature/POLKA-94-sessions
		return
	}

	response, err := h.service.Register(c.Request.Context(), request)
	if err != nil {
		switch {
		case errors.Is(err, service.ErrUserAlreadyExists):
			c.JSON(http.StatusConflict, gin.H{"error": "user already exists"})
		case errors.Is(err, service.ErrEmailVerificationUnavailable):
			c.JSON(http.StatusServiceUnavailable, gin.H{"error": "email_verification_unavailable"})
		default:
			h.log.ErrorContext(c.Request.Context(), "failed to register user")
			c.JSON(http.StatusInternalServerError, gin.H{"error": "internal server error"})
		}
		return
	}

	if !response.EmailSent {
		h.log.WarnContext(c.Request.Context(), "registration verification email was not sent")
	}
	c.JSON(http.StatusCreated, response)
}

func (h *AuthHandler) VerifyEmail(c *gin.Context) {
	c.Request.Body = http.MaxBytesReader(c.Writer, c.Request.Body, 1024)
	var request dto.VerifyEmailRequest
	if err := c.ShouldBindJSON(&request); err != nil {
		c.JSON(http.StatusBadRequest, gin.H{"error": "bad request"})
		return
	}
	if !validVerificationID(request.VerificationID) || !validVerificationCode(request.Code) {
		h.respondEmailVerificationError(c, service.ErrInvalidEmailVerification)
		return
	}
	if err := h.service.VerifyEmail(c.Request.Context(), request.VerificationID, request.Code); err != nil {
		h.respondEmailVerificationError(c, err)
		return
	}

	c.Status(http.StatusNoContent)
}

func (h *AuthHandler) ResendEmail(c *gin.Context) {
	c.Request.Body = http.MaxBytesReader(c.Writer, c.Request.Body, 1024)
	var request dto.ResendVerificationEmailRequest
	if err := c.ShouldBindJSON(&request); err != nil {
		c.JSON(http.StatusBadRequest, gin.H{"error": "bad request"})
		return
	}
	if !validVerificationID(request.VerificationID) {
		h.respondEmailVerificationError(c, service.ErrInvalidEmailVerification)
		return
	}
	if err := h.service.ResendEmailVerification(c.Request.Context(), request.VerificationID); err != nil {
		h.respondEmailVerificationError(c, err)
		return
	}

	c.Status(http.StatusNoContent)
}

func (h *AuthHandler) respondEmailVerificationError(c *gin.Context, err error) {
	switch {
	case errors.Is(err, service.ErrInvalidEmailVerification):
		c.JSON(http.StatusBadRequest, gin.H{"error": "invalid_email_verification"})
	case errors.Is(err, service.ErrEmailVerificationRateLimited):
		c.JSON(http.StatusTooManyRequests, gin.H{"error": "email_verification_rate_limited"})
	case errors.Is(err, service.ErrEmailVerificationUnavailable):
		c.JSON(http.StatusServiceUnavailable, gin.H{"error": "email_verification_unavailable"})
	case errors.Is(err, service.ErrVerificationEmailDelivery):
		h.log.WarnContext(c.Request.Context(), "verification email delivery failed")
		c.JSON(http.StatusBadGateway, gin.H{"error": "email_delivery_failed"})
	default:
		h.log.ErrorContext(c.Request.Context(), "email verification request failed")
		c.JSON(http.StatusInternalServerError, gin.H{"error": "internal server error"})
	}
}

func validVerificationID(id string) bool {
	if len(id) != 43 {
		return false
	}
	decoded, err := base64.RawURLEncoding.Strict().DecodeString(id)
	return err == nil && len(decoded) == 32
}

func validVerificationCode(code string) bool {
	if len(code) != 6 {
		return false
	}
	for _, digit := range code {
		if digit < '0' || digit > '9' {
			return false
		}
	}
	return true
}

func (h *AuthHandler) Login(c *gin.Context) {
	request := dto.LoginRequest{}

	if err := c.ShouldBindJSON(&request); err != nil {
		c.JSON(http.StatusBadRequest, gin.H{"error": "bad request"})
		return
	}

	accessToken, refreshToken, err := h.service.Login(c.Request.Context(), request)

	if err != nil {
		var pending *service.EmailNotVerifiedError
		if errors.As(err, &pending) {
			c.JSON(http.StatusForbidden, gin.H{
				"error":           "email_not_verified",
				"verification_id": pending.VerificationID,
			})
			return
		}
		if errors.Is(err, service.ErrInvalidCredentials) {
			c.JSON(http.StatusUnauthorized, gin.H{"error": "invalid credentials"})
			return
		}

		h.log.ErrorContext(
			c.Request.Context(),
			"failed to login",
			slog.Any("error", err),
		)
		c.JSON(http.StatusInternalServerError, gin.H{"error": "internal server error"})

		return
	}

	response := dto.LoginResponse{
		AccessToken:      accessToken.Value,
		TokenType:        "Bearer",
		RefreshToken:     refreshToken.Value,
		AccessExpiresAt:  accessToken.ExpiresAt.Unix(),
		RefreshExpiresAt: refreshToken.ExpiresAt.Unix(),
	}

	c.JSON(http.StatusOK, response)
}

func (h *AuthHandler) Refresh(c *gin.Context) {
	request := dto.RefreshRequest{}

	if err := c.ShouldBindJSON(&request); err != nil {
		h.log.ErrorContext(
			c.Request.Context(),
			"failed to bind refresh request",
			slog.Any("error", err),
		)

		c.JSON(http.StatusBadRequest, gin.H{"error": "bad request"})
		return
	}

	accessToken, refreshToken, err := h.service.Refresh(c.Request.Context(), request)
	if err != nil {
		if errors.Is(err, service.ErrInvalidRefreshToken) {
			c.JSON(http.StatusUnauthorized, gin.H{"error": "unauthorized"})
			return
		}

		h.log.ErrorContext(
			c.Request.Context(),
			"failed to refresh access token",
			slog.Any("error", err),
		)
		c.JSON(http.StatusInternalServerError, gin.H{"error": "internal server error"})

		return
	}

	response := dto.RefreshResponse{
		AccessToken:  accessToken.Value,
		RefreshToken: refreshToken.Value,
		TokenType:    "Bearer",
		ExpiresAt:    accessToken.ExpiresAt.Unix(),
	}

	c.JSON(http.StatusOK, response)
}

func (h *AuthHandler) Logout(c *gin.Context) {
	request := dto.LogoutRequest{}

	if err := c.ShouldBindJSON(&request); err != nil {
		c.JSON(http.StatusBadRequest, gin.H{"error": "bad request"})
		return
	}

	if err := h.service.Logout(c.Request.Context(), request); err != nil {
		if errors.Is(err, service.ErrInvalidRefreshToken) {
			c.JSON(http.StatusUnauthorized, gin.H{"error": "unauthorized"})
			return
		}

		h.log.ErrorContext(c.Request.Context(), "failed to logout",
			slog.Any("error", err),
		)

		c.JSON(http.StatusInternalServerError, gin.H{"error": "internal server error"})
		return
	}

	c.JSON(http.StatusOK, gin.H{"message": "logged out successfully"})
}
