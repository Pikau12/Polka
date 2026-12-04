package config

import (
	"fmt"
	"os"
	"strconv"
)

type SMTPConfig struct {
	Host     string
	Port     string
	Username string
	Password string
	From     string
}

type EmailVerificationConfig struct {
	SMTP   SMTPConfig
	Secret []byte
}

func NewEmailVerificationConfig(jwtSecret []byte) (*EmailVerificationConfig, error) {
	cfg := smtpConfigFromEnv()
	secret := []byte(os.Getenv("EMAIL_VERIFICATION_SECRET"))
	if cfg.Username == "" && cfg.Password == "" && cfg.From == "" && len(secret) == 0 {
		return nil, nil
	}

	if err := cfg.validate(); err != nil {
		return nil, err
	}
	if len(secret) < 32 {
		return nil, fmt.Errorf("EMAIL_VERIFICATION_SECRET must be at least 32 bytes")
	}

	return &EmailVerificationConfig{SMTP: cfg, Secret: secret}, nil
}

func smtpConfigFromEnv() SMTPConfig {
	cfg := SMTPConfig{
		Host:     os.Getenv("SMTP_HOST"),
		Port:     os.Getenv("SMTP_PORT"),
		Username: os.Getenv("SMTP_USERNAME"),
		Password: os.Getenv("SMTP_PASSWORD"),
		From:     os.Getenv("SMTP_FROM"),
	}
	if cfg.Host == "" {
		cfg.Host = "smtp.gmail.com"
	}
	if cfg.Port == "" {
		cfg.Port = "587"
	}

	return cfg
}

func (cfg SMTPConfig) validate() error {
	port, err := strconv.Atoi(cfg.Port)
	if err != nil || port < 1 || port > 65535 {
		return fmt.Errorf("SMTP_PORT must be a valid TCP port")
	}
	if cfg.Username == "" || cfg.Password == "" || cfg.From == "" {
		return fmt.Errorf("SMTP_USERNAME, SMTP_PASSWORD and SMTP_FROM are required")
	}

	return nil
}
