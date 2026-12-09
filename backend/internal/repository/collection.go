package repository

import (
	"context"
	"errors"
	"fmt"

	"github.com/polka/backend/internal/domain"
	"github.com/polka/backend/internal/model"
	"gorm.io/gorm"
)

type CollectionRepository struct {
	db *gorm.DB
}

func NewCollectionRepository(db *gorm.DB) *CollectionRepository {
	return &CollectionRepository{db: db}
}

func (r *CollectionRepository) CreateCollectionItem(ctx context.Context, item *domain.CollectionItem) error {
	dbItem := &model.CollectionItem{
		GameID:  item.GameID,
		OwnerID: item.OwnerID,
		Status:  model.CollectionItemStatuses{},
	}

	if err := r.db.
		WithContext(ctx).
		Table("collection_items").
		Create(dbItem).
		Error; err != nil {
		if errors.Is(err, gorm.ErrDuplicatedKey) {
			return ErrCollectionItemAlreadyExists
		}

		return fmt.Errorf("add game to collection %w", err)
	}

	return nil
}

func (r *CollectionRepository) DeleteCollectionItem(ctx context.Context, gameID int64, userID int64) error {
	tx := r.db.
		WithContext(ctx).
		Table("collection_items").
		Where("game_id = ? AND owner_id = ?", gameID, userID).
		Delete(&model.CollectionItem{})

	if tx.Error != nil {
		return fmt.Errorf("remove game from collection %w", tx.Error)
	}

	return nil
}

func (r *CollectionRepository) GetCollection(ctx context.Context, userID int64) ([]model.Game, error) {
	games := make([]model.Game, 0)

	if err := r.db.
		WithContext(ctx).
		Table("collection_items").
		Joins("JOIN games ON games.id = collection_items.game_id").
		Select("games.*").
		Omit("created_at", "updated_at").
		Where("owner_id = ?", userID).
		Find(&games).
		Error; err != nil {
		return nil, fmt.Errorf("get collection %w", err)
	}

	return games, nil
}

func (r *CollectionRepository) UpdateCollectionItem(ctx context.Context, item *domain.CollectionItem) error {
	updates := make(map[string]any, 3)

	if item.Note.Set {
		updates["note"] = item.Note.Value
	}

	if item.Status.Set {
		values := make(model.CollectionItemStatuses, len(*item.Status.Value))
		for i, v := range *item.Status.Value {
			values[i] = model.CollectionItemStatus(v)
		}

		updates["status"] = values
	}

	if item.Rating.Set {
		updates["rating"] = item.Rating.Value
	}

	if len(updates) == 0 {
		return nil
	}

	res := r.db.
		WithContext(ctx).
		Model(&model.CollectionItem{}).
		Where("owner_id = ? AND game_id = ?", item.OwnerID, item.GameID).
		Updates(updates)

	if res.Error != nil {
		return fmt.Errorf("update collection item %w", res.Error)
	}

	if res.RowsAffected == 0 {
		return ErrCollectionItemNotFound
	}

	return nil
}
