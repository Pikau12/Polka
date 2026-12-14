package repository

import (
	"context"
	"errors"
	"fmt"

	"github.com/polka/backend/internal/domain"
	"github.com/polka/backend/internal/model"
	"gorm.io/gorm"
	"gorm.io/gorm/clause"
)

type GameRepository struct {
	db *gorm.DB
}

func NewGameRepository(db *gorm.DB) *GameRepository {
	return &GameRepository{db: db}
}

func (r *GameRepository) GetGameByFilter(ctx context.Context, filter *domain.GameFilter) ([]domain.GameSearchInfo, error) {
	if filter == nil {
		return nil, fmt.Errorf("game filter is nil")
	}

	games := make([]domain.GameSearchInfo, 0, filter.Limit)
	if err := r.filteredGames(ctx, filter).
		Select("games.id, games.bgg_id, games.name, games.year_published").
		Order("games.id ASC").
		Limit(int(filter.Limit)).
		Offset(int(filter.Offset)).
		Scan(&games).Error; err != nil {
		return nil, fmt.Errorf("search game by filter: %w", err)
	}

	return games, nil
}

func (r *GameRepository) filteredGames(ctx context.Context, filter *domain.GameFilter) *gorm.DB {
	query := r.db.
		WithContext(ctx).
		Table("games").
		Where("games.bgg_id IS NOT NULL")

	if filter.Name != "" {
		query = query.Where("games.name ILIKE ?", "%"+filter.Name+"%")
	}

	if filter.MinPlayTimeMinutes != nil {
		query = query.Where("games.min_play_time_minutes >= ?", *filter.MinPlayTimeMinutes)
	}

	if filter.MaxPlayTimeMinutes != nil {
		query = query.Where("games.max_play_time_minutes <= ?", *filter.MaxPlayTimeMinutes)
	}

	if filter.MinAge != nil {
		query = query.Where("games.min_age >= ?", *filter.MinAge)
	}

	if len(filter.AvailableCountPlayers) > 0 {
		playersQuery := r.db.Where("? = ANY(games.available_count_players)", filter.AvailableCountPlayers[0])

		for _, count := range filter.AvailableCountPlayers[1:] {
			playersQuery = playersQuery.Or("? = ANY(games.available_count_players)", count)
		}

		query = query.Where(playersQuery)
	}

	if filter.MinWeight != nil {
		query = query.Where("games.weight >= ?", *filter.MinWeight)
	}

	if filter.MaxWeight != nil {
		query = query.Where("games.weight <= ?", *filter.MaxWeight)
	}

	if filter.MinBggRating != nil {
		query = query.Where("games.bgg_rating >= ?", *filter.MinBggRating)
	}

	if filter.MinPolkaRating != nil {
		query = query.Where("games.polka_rating >= ?", *filter.MinPolkaRating)
	}

	if len(filter.Mechanics) > 0 {
		mechanicsQuery := r.db.
			WithContext(ctx).
			Table("game_mechanics").
			Select("game_mechanics.game_id").
			Joins("JOIN mechanics ON mechanics.id = game_mechanics.mechanic_id").
			Where("mechanics.name IN ?", filter.Mechanics).
			Group("game_mechanics.game_id").
			Having("COUNT(DISTINCT mechanics.id) = ?", len(filter.Mechanics))

		query = query.Where("games.id IN (?)", mechanicsQuery)
	}

	if len(filter.Designers) > 0 {
		designersQuery := r.db.
			WithContext(ctx).
			Table("game_designers").
			Select("game_designers.game_id").
			Joins("JOIN designers ON designers.id = game_designers.designer_id").
			Where("designers.name IN ?", filter.Designers).
			Group("game_designers.game_id").
			Having("COUNT(DISTINCT designers.id) = ?", len(filter.Designers))

		query = query.Where("games.id IN (?)", designersQuery)
	}

	if len(filter.Categories) > 0 {
		categoriesQuery := r.db.
			WithContext(ctx).
			Table("game_categories").
			Select("game_categories.game_id").
			Joins("JOIN categories ON categories.id = game_categories.category_id").
			Where("categories.name IN ?", filter.Categories).
			Group("game_categories.game_id").
			Having("COUNT(DISTINCT categories.id) = ?", len(filter.Categories))

		query = query.Where("games.id IN (?)", categoriesQuery)
	}

	if len(filter.Publishers) > 0 {
		publishersQuery := r.db.
			WithContext(ctx).
			Table("game_publishers").
			Select("game_publishers.game_id").
			Joins("JOIN publishers ON publishers.id = game_publishers.publisher_id").
			Where("publishers.name IN ?", filter.Publishers).
			Group("game_publishers.game_id").
			Having("COUNT(DISTINCT publishers.id) = ?", len(filter.Publishers))

		query = query.Where("games.id IN (?)", publishersQuery)
	}

	return query
}

func (r *GameRepository) FindGamesByBggID(ctx context.Context, ids []int64) ([]int64, error) {
	if len(ids) == 0 {
		return []int64{}, nil
	}

	matched := make([]int64, 0)

	if err := r.db.
		WithContext(ctx).
		Table("games").
		Where("games.bgg_id IN (?)", ids).
		Pluck("games.bgg_id", &matched).
		Error; err != nil {
		return nil, fmt.Errorf("find games by bgg_id: %w", err)
	}

	return matched, nil
}

func (r *GameRepository) CountGamesByFilter(ctx context.Context, filter *domain.GameFilter) (int64, error) {
	if filter == nil {
		return 0, fmt.Errorf("game filter is nil")
	}

	var count int64
	if err := r.filteredGames(ctx, filter).Count(&count).Error; err != nil {
		return 0, fmt.Errorf("count games by filter: %w", err)
	}

	return count, nil
}

func (r *GameRepository) CreateGame(ctx context.Context, game *domain.Game) (*domain.Game, error) {
	dbGame := domainToModel(game)

	if err := r.db.
		WithContext(ctx).
		Table("games").
		Create(dbGame).
		Error; err != nil {
		if errors.Is(err, gorm.ErrDuplicatedKey) {
			return nil, ErrGameAlreadyExists
		}
		return nil, fmt.Errorf("create game: %w", err)
	}

	res := modelToDomain(dbGame)

	return res, nil
}

func (r *GameRepository) GetGameByID(ctx context.Context, gameID int64) (*domain.Game, error) {
	return r.getGame(ctx, clause.Eq{Column: "id", Value: gameID})
}

func (r *GameRepository) GetGameByBggID(ctx context.Context, bggID int64) (*domain.Game, error) {
	return r.getGame(ctx, clause.Eq{Column: "bgg_id", Value: bggID})
}

func (r *GameRepository) getGame(ctx context.Context, filter clause.Eq) (*domain.Game, error) {
	game := &model.Game{}

	if err := r.db.
		WithContext(ctx).
		Table("games").
		Where(filter).
		Take(game).
		Error; err != nil {
		if errors.Is(err, gorm.ErrRecordNotFound) {
			return nil, ErrGameNotFound
		}
		return nil, fmt.Errorf("get game: %w", err)
	}

	return modelToDomain(game), nil
}

func domainToModel(game *domain.Game) *model.Game {
	var yearPublished *int32
	if game.YearPublished != 0 {
		yearPublished = &game.YearPublished
	}

	return &model.Game{
		ID:                    game.ServerID,
		BggID:                 game.BggID,
		Name:                  game.Name,
		Description:           game.Description,
		YearPublished:         yearPublished,
		BggRating:             game.BggRating,
		PolkaRating:           game.PolkaRating,
		BestCountPlayers:      game.BestCountPlayers,
		AvailableCountPlayers: game.AvailableCountPlayers,
		MinPlayTimeMinutes:    game.MinPlayTimeMinutes,
		MaxPlayTimeMinutes:    game.MaxPlayTimeMinutes,
		MinAge:                game.MinAge,
		Weight:                game.Weight,
	}
}

func modelToDomain(game *model.Game) *domain.Game {
	var yearPublished int32
	if game.YearPublished != nil {
		yearPublished = *game.YearPublished
	}

	return &domain.Game{
		ServerID:              game.ID,
		BggID:                 game.BggID,
		Name:                  game.Name,
		Description:           game.Description,
		YearPublished:         yearPublished,
		BggRating:             game.BggRating,
		PolkaRating:           game.PolkaRating,
		BestCountPlayers:      game.BestCountPlayers,
		AvailableCountPlayers: game.AvailableCountPlayers,
		MinPlayTimeMinutes:    game.MinPlayTimeMinutes,
		MaxPlayTimeMinutes:    game.MaxPlayTimeMinutes,
		MinAge:                game.MinAge,
		Weight:                game.Weight,
	}
}
