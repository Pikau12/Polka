package service

import (
	"context"
	"errors"
	"fmt"
	"unicode/utf8"

	"github.com/polka/backend/internal/domain"
	"github.com/polka/backend/internal/model"
	"github.com/polka/backend/internal/repository"
)

type CollectionService struct {
	collectionRepository collectionRepository
	userRepository       userRepository
	gameRepository       gameRepository
}

type CreateCollectionItemResult struct {
}

type collectionRepository interface {
	CreateCollectionItem(ctx context.Context, item *domain.CollectionItem) error
	DeleteCollectionItem(ctx context.Context, gameID int64, userID int64) error
	GetCollection(ctx context.Context, userID int64) ([]model.Game, error)
	UpdateCollectionItem(ctx context.Context, item *domain.CollectionItem) error
}

type userRepository interface {
	GetByID(ctx context.Context, id int64) (*model.User, error)
}

type gameRepository interface {
	GetGameByID(ctx context.Context, gameID int64) (*model.Game, error)
}

type AddGameToCollectionResult struct {
}

func NewCollectionService(collectionRepository collectionRepository, userRepo userRepository, gameRepository gameRepository) *CollectionService {
	return &CollectionService{collectionRepository: collectionRepository, userRepository: userRepo, gameRepository: gameRepository}
}

func (s *CollectionService) AddGameToCollection(ctx context.Context, gameID int64, userID int64) error {
	if err := s.checkCollectionOwner(ctx, userID); err != nil {
		return err
	}

	if _, err := s.gameRepository.GetGameByID(ctx, gameID); err != nil {
		if errors.Is(err, repository.ErrGameNotFound) {
			return ErrGameNotFound
		}
		return fmt.Errorf("get game by id: %w", err)
	}

	err := s.collectionRepository.CreateCollectionItem(ctx, &domain.CollectionItem{
		GameID:  gameID,
		OwnerID: userID,
	})

	if err != nil {
		if errors.Is(err, repository.ErrCollectionItemAlreadyExists) {
			return ErrCollectionItemAlreadyExists
		}

		return fmt.Errorf("create collection item %w", err)
	}

	return nil
}

func (s *CollectionService) DeleteGameFromCollection(ctx context.Context, gameID int64, userID int64) error {
	if err := s.checkCollectionOwner(ctx, userID); err != nil {
		return err
	}

	if err := s.collectionRepository.DeleteCollectionItem(ctx, gameID, userID); err != nil {
		return fmt.Errorf("delete game from collection %w", err)
	}

	return nil
}

func (s *CollectionService) GetCollection(ctx context.Context, userID int64) ([]model.Game, error) {
	if err := s.checkCollectionOwner(ctx, userID); err != nil {
		return nil, err
	}

	games, err := s.collectionRepository.GetCollection(ctx, userID)
	if err != nil {
		return nil, fmt.Errorf("get collection %w", err)
	}

	return games, nil
}

func (s *CollectionService) UpdateCollectionItem(ctx context.Context, gameID int64, userID int64, item *domain.CollectionItem) error {
	if err := s.checkCollectionOwner(ctx, userID); err != nil {
		return err
	}

	if err := validateCollectionItem(item); err != nil {
		return fmt.Errorf("%w: %w", ErrInvalidCollectionItem, err)
	}

	item.OwnerID = userID
	item.GameID = gameID

	if err := s.collectionRepository.UpdateCollectionItem(ctx, item); err != nil {
		if errors.Is(err, repository.ErrCollectionItemNotFound) {
			return ErrCollectionItemNotFound
		}
		return fmt.Errorf("update collection item: %w", err)
	}

	return nil
}

func (s *CollectionService) checkCollectionOwner(ctx context.Context, userID int64) error {
	_, err := s.userRepository.GetByID(ctx, userID)
	if errors.Is(err, repository.ErrUserNotFound) {
		return ErrUserNotFound
	}
	if err != nil {
		return fmt.Errorf("get collection owner: %w", err)
	}
	return nil
}

func validateCollectionItem(item *domain.CollectionItem) error {
	if item == nil {
		return errors.New("item is required")
	}
	if item.Note.Set && item.Note.Value != nil && utf8.RuneCountInString(*item.Note.Value) > 1024 {
		return errors.New("note must be at most 1024 characters")
	}

	if err := item.ValidateStatus(); err != nil {
		return err
	}

	if item.Rating.Set && item.Rating.Value != nil && (*item.Rating.Value < 1 || *item.Rating.Value > 10) {
		return errors.New("rating must be between 1 and 10")
	}

	return nil
}
