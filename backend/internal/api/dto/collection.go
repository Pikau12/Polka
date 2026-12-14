package dto

import (
	"github.com/polka/backend/internal/domain"
	"github.com/polka/backend/internal/model"
)

type CreateCollectionItemRequest struct {
	GameID int64 `json:"game_id" binding:"gt=0"`
}

type DeleteFromCollectionRequest struct {
	GameID int64 `json:"game_id" binding:"gt=0"`
}

type GetCollectionResponse struct {
	Games []model.Game `json:"games"`
}

type UpdateCollectionItemRequest struct {
	Note   domain.UpdateField[string]                        `json:"note"`
	Rating domain.UpdateField[int32]                         `json:"rating"`
	Status domain.UpdateField[[]domain.CollectionItemStatus] `json:"status"`
}
