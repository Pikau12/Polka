package model

import (
	"time"

	"github.com/lib/pq"
)

type CollectionItem struct {
	OwnerID int64 `gorm:"primaryKey;autoIncrement:false"`
	GameID  int64 `gorm:"primaryKey;autoIncrement:false"`

	Note   *string
	Rating *int32
	Status pq.StringArray `gorm:"type:text[]"`

	CreatedAt time.Time
	UpdatedAt time.Time

	Owner User
	Game  Game
}
