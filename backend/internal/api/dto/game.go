package dto

import (
	"github.com/polka/backend/internal/domain"
)

type SearchGameRequest struct {
	Name string `form:"name" binding:"required"`

	Offset int32 `form:"offset" binding:"gte=0"`
	Limit  int32 `form:"limit" binding:"required,gte=1,lte=100"`

	MinPlayTimeMinutes *int32 `form:"min_play_time_minutes"`
	MaxPlayTimeMinutes *int32 `form:"max_play_time_minutes"`

	MinAge *int32 `form:"min_age"`

	AvailableCountPlayers []int32 `form:"available_count_players"`

	MinWeight *float64 `form:"min_weight"`
	MaxWeight *float64 `form:"max_weight"`

	MinPolkaRating *float64 `form:"min_polka_rating"`
	MinBggRating   *float64 `form:"min_bgg_rating"`

	Mechanics  []string `form:"mechanics"`
	Categories []string `form:"categories"`
	Publishers []string `form:"publishers"`
	Designers  []string `form:"designers"`
}

type SearchGameResponse struct {
	Games []domain.GameSearchInfo `json:"games"`

	NextOffset int32 `json:"next_offset"`

	HasNext bool `json:"has_next"`
}

type CreateGameRequest struct {
	Name string `json:"name" binding:"required"`
}

type CreateGameResponse struct {
	GameID int64  `json:"game_id"`
	Name   string `json:"name"`
}

type GameIDs struct {
	ServerID int64 `json:"server_id"`
	BggID    int64 `json:"bgg_id"`
}
type GetGamesRequest struct {
	IDs []GameIDs `json:"game_ids" binding:"required"`
}

type GetGamesResponse struct {
	Games []GetGameResponse `json:"games"`
}

type GetGameResponse struct {
	ServerID              int64    `json:"server_id"`
	BggID                 *int64   `json:"bgg_id"`
	Name                  string   `json:"name"`
	Description           *string  `json:"description"`
	YearPublished         int32    `json:"year_published"`
	BggRating             *float64 `json:"bgg_rating"`
	PolkaRating           *float64 `json:"polka_rating"`
	BestCountPlayers      []int32  `json:"best_count_players"`
	AvailableCountPlayers []int32  `json:"available_count_players"`
	MinPlayTimeMinutes    *int32   `json:"min_play_time_minutes"`
	MaxPlayTimeMinutes    *int32   `json:"max_play_time_minutes"`
	MinAge                *int32   `json:"min_age"`
	Weight                *float64 `json:"weight"`
}
