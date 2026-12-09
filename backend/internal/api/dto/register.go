package dto

type RegisterRequest struct {
	Login    string `json:"login" binding:"required"`
	Password string `json:"password" binding:"required"`
	Email    string `json:"email" binding:"required,email"`
	Username string `json:"username" binding:"required"`
}

type RegisterResponse struct {
	VerificationID string `json:"verification_id"`
	EmailSent      bool   `json:"email_sent"`
}

type VerifyEmailRequest struct {
	VerificationID string `json:"verification_id"`
	Code           string `json:"code"`
}

type ResendVerificationEmailRequest struct {
	VerificationID string `json:"verification_id"`
}
