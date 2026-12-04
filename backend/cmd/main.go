package main

import (
	"context"
	"log/slog"
	"os"
	"os/signal"
	"syscall"
	"time"

	"github.com/polka/backend/internal/api"
	"github.com/polka/backend/internal/api/handler"
	"github.com/polka/backend/internal/auth/hasher"
	"github.com/polka/backend/internal/auth/jwt"
	"github.com/polka/backend/internal/bgg"
	"github.com/polka/backend/internal/config"
	"github.com/polka/backend/internal/logger"
	"github.com/polka/backend/internal/mailer"
	"github.com/polka/backend/internal/postgres"
	"github.com/polka/backend/internal/repository"
	"github.com/polka/backend/internal/service"
	"github.com/polka/backend/internal/storage"
)

func main() {
	ctx, cancel := context.WithTimeout(context.Background(), time.Second*10)
	defer cancel()

	log := logger.New()

	postgresConfig, err := config.NewPostgresConfig()
	if err != nil {
		log.ErrorContext(
			ctx,
			"could not create postgres config",
			slog.Any("error", postgresConfig),
		)

		os.Exit(1)
	}

	authConfig, err := config.NewAuthConfig()
	if err != nil {
		log.ErrorContext(
			ctx,
			"could not create auth config",
			slog.Any("error", err),
		)

		os.Exit(1)
	}

	verificationConfig, err := config.NewEmailVerificationConfig(authConfig.JWTSecret)
	if err != nil {
		log.ErrorContext(ctx, "could not configure email verification", slog.Any("error", err))
		os.Exit(1)
	}
	var emailSender service.EmailSender
	var verificationSecret []byte
	if verificationConfig != nil {
		sender, err := mailer.NewSMTPSender(verificationConfig.SMTP)
		if err != nil {
			log.ErrorContext(ctx, "could not configure SMTP sender", slog.Any("error", err))
			os.Exit(1)
		}
		emailSender = sender
		verificationSecret = verificationConfig.Secret
	}

	bggConfig, err := config.NewBggConfig()
	if err != nil {
		log.ErrorContext(
			ctx,
			"could not create BGG config",
			slog.Any("error", err),
		)

		os.Exit(1)
	}

	garageConfig, err := config.NewGarageConfig()
	if err != nil {
		log.ErrorContext(
			ctx,
			"could not create garage config",
			slog.Any("error", err),
		)

		os.Exit(1)
	}

	db, err := postgres.New(ctx, *postgresConfig)
	if err != nil {
		log.ErrorContext(
			ctx,
			"unable to connect to database",
			slog.Any("error", err),
		)

		os.Exit(1)
	}

	garage, err := storage.NewGarage(ctx, *garageConfig)
	if err != nil {
		log.ErrorContext(
			ctx,
			"unable to connect to garage",
			slog.Any("error", err),
		)

		os.Exit(1)
	}

	userRepo := repository.NewUserRepository(db)
	gameRepo := repository.NewGameRepository(db)
	collectionRepo := repository.NewCollectionRepository(db)
	sessionRepo := repository.NewSessionRepository(db)
	imageRepo := repository.NewImageRepository(db)

	appCtx, stop := signal.NotifyContext(context.Background(), os.Interrupt, syscall.SIGTERM)
	defer stop()

	tokenManager := jwt.NewTokenManager(authConfig)
	bggClient := bgg.NewClient(bggConfig)
	cachedClient := bgg.NewCachedClient(bggClient, bggConfig.GameCacheTTL)
	cachedClient.Start(appCtx)

	authService := service.NewAuthService(userRepo, hasher.NewBcryptHasher(), tokenManager, emailSender, verificationSecret)
	gameService := service.NewGameService(gameRepo, cachedClient)
	collectionService := service.NewCollectionService(collectionRepo, userRepo, gameRepo)
	sessionService := service.NewSessionService(sessionRepo, gameRepo)
	imageService := service.NewImageService(imageRepo, userRepo, gameRepo, garage)

	authHandler := handler.NewAuthHandler(authService, log)
	gameHandler := handler.NewGameHandler(gameService, imageService, log)
	collectionHandler := handler.NewCollectionHandler(collectionService, log)
	sessionHandler := handler.NewSessionHandler(sessionService, log)
	userHandler := handler.NewUserHandler(imageService, log)

	r := api.New(api.Dependencies{
		AuthHandler:       authHandler,
		GameHandler:       gameHandler,
		CollectionHandler: collectionHandler,
		SessionHandler:    sessionHandler,
		UserHandler:       userHandler,
		TokenParser:       tokenManager,
		Log:               log,
	})

	if err := r.Run(":8080"); err != nil {
		log.ErrorContext(
			ctx,
			"unable to start server",
			slog.Any("error", err),
		)

		os.Exit(1)
	}
}
