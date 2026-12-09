package service

import (
	"context"
	"errors"
	"fmt"
	"log/slog"
	"math"

	"github.com/polka/backend/internal/api/dto"
	"github.com/polka/backend/internal/domain"
	"github.com/polka/backend/internal/repository"
)

type GameService struct {
	imageService   imageImporter
	gameRepository gameRepository
	bggClient      GameClient
}

type gameRepository interface {
	GetGameByFilter(c context.Context, gameFilter *domain.GameFilter) ([]domain.GameSearchInfo, error)
	FindGamesByBggID(ctx context.Context, ids []int64) ([]int64, error)
	CountGamesByFilter(ctx context.Context, filter *domain.GameFilter) (int64, error)
	CreateGame(ctx context.Context, game *domain.Game) (*domain.Game, error)
	GetGameByID(ctx context.Context, gameID int64) (*domain.Game, error)
	GetGameByBggID(ctx context.Context, bggID int64) (*domain.Game, error)
}

type imageImporter interface {
	ImportImage(ctx context.Context, gameID int64, imageURL string) (*domain.Image, error)
}

type GameClient interface {
	Search(ctx context.Context, name string) ([]domain.BggGameSearch, error)
	Thing(ctx context.Context, bggIDs []int64) ([]domain.BggGameThing, error)
}

func NewGameService(gameRepository gameRepository, bggClient GameClient, imageService imageImporter) *GameService {
	return &GameService{gameRepository: gameRepository, bggClient: bggClient, imageService: imageService}
}

func (s *GameService) SearchGames(ctx context.Context, request dto.SearchGameRequest) ([]domain.GameSearchInfo, int32, bool, error) {
	filter := searchGameRequestToGameFilter(request)

	normalizeFilter(filter)

	if err := validateFilter(filter); err != nil {
		return nil, 0, false, fmt.Errorf("%w: %w", ErrInvalidGameFilter, err)
	}

	games, err := s.gameRepository.GetGameByFilter(ctx, filter)
	if err != nil {
		return nil, 0, false, err
	}

	localCount, err := s.gameRepository.CountGamesByFilter(ctx, filter)
	if err != nil {
		return nil, 0, false, err
	}

	nextOffset := filter.Offset + int32(len(games))
	needCount := int(filter.Limit) - len(games)
	if needCount == 0 && localCount > int64(nextOffset) {
		return games, nextOffset, true, nil
	}

	bggOffset := int(max(int64(filter.Offset)-localCount, 0))

	bggGames, hasNext, err := s.searchGamesWithBgg(ctx, filter.Name, bggOffset, needCount)
	if err != nil {
		return nil, 0, false, fmt.Errorf("search bgg games: %w", err)
	}

	games = append(games, bggGames...)

	return games, nextOffset + int32(len(bggGames)), hasNext, nil
}

func (s *GameService) GetGame(ctx context.Context, serverID *int64, bggID *int64) (*domain.Game, error) {
	if serverID == nil && bggID == nil {
		return nil, fmt.Errorf("%w: server_id or bgg_id is required", ErrInvalidGameLookup)
	}

	if serverID != nil {
		game, err := s.gameRepository.GetGameByID(ctx, *serverID)
		if err == nil {
			if bggID != nil && (game.BggID == nil || *game.BggID != *bggID) {
				return nil, fmt.Errorf("%w: server_id and bgg_id refer to different games", ErrInvalidGameLookup)
			}
			return game, nil
		}
		if !errors.Is(err, repository.ErrGameNotFound) {
			return nil, fmt.Errorf("get game by server id: %w", err)
		}
	}
	if bggID == nil {
		return nil, ErrGameNotFound
	}

	game, err := s.gameRepository.GetGameByBggID(ctx, *bggID)
	if err == nil {
		return game, nil
	}
	if !errors.Is(err, repository.ErrGameNotFound) {
		return nil, fmt.Errorf("get game by bgg id: %w", err)
	}

	games, err := s.bggClient.Thing(ctx, []int64{*bggID})
	if err != nil {
		return nil, fmt.Errorf("get game from bgg: %w", err)
	}

	if len(games) == 0 {
		return nil, ErrGameNotFound
	}

	savedGame, err := s.gameRepository.CreateGame(ctx, bggGameToDomain(&games[0]))
	if errors.Is(err, repository.ErrGameAlreadyExists) {
		return s.gameRepository.GetGameByBggID(ctx, *bggID)
	}
	if err != nil {
		return nil, fmt.Errorf("save game: %w", err)
	}

	imageURL := games[0].Image
	if imageURL == "" {
		imageURL = games[0].Thumbnail
	}
	if imageURL != "" {
		if _, err := s.imageService.ImportImage(ctx, savedGame.ServerID, imageURL); err != nil {
			slog.WarnContext(ctx, "import BGG cover", slog.Int64("game_id", savedGame.ServerID), slog.Any("error", err))
		}
	}

	return savedGame, nil
}

func (s *GameService) CreateGame(ctx context.Context, name string) (*domain.Game, error) {
	game, err := s.gameRepository.CreateGame(ctx, &domain.Game{Name: name})
	if err != nil {
		return nil, fmt.Errorf("create game: %w", err)
	}

	return game, nil
}

func (s *GameService) searchGamesWithBgg(ctx context.Context, name string, bggOffset int, needCount int) ([]domain.GameSearchInfo, bool, error) {
	games := make([]domain.GameSearchInfo, 0, needCount)

	bggGames, err := s.bggClient.Search(ctx, name)
	if err != nil {
		return nil, false, fmt.Errorf("search game: %w", err)
	}

	gamesBggIDs := make([]int64, 0, len(bggGames))

	for _, item := range bggGames {
		gamesBggIDs = append(gamesBggIDs, item.BggID)
	}

	usedBggIDs, err := s.gameRepository.FindGamesByBggID(ctx, gamesBggIDs)
	if err != nil {
		return nil, false, fmt.Errorf("find bgg: %w", err)
	}

	usedSet := make(map[int64]bool, len(usedBggIDs))
	for _, id := range usedBggIDs {
		usedSet[id] = true
	}

	skip := bggOffset

	for _, game := range bggGames {
		if usedSet[game.BggID] {
			continue
		}

		if skip > 0 {
			skip--
			continue
		}

		if len(games) == needCount {
			return games, true, nil
		}

		games = append(games, domain.GameSearchInfo{
			BggID:         game.BggID,
			Name:          game.Name,
			YearPublished: &game.YearPublished,
		})
	}

	return games, false, nil
}

func searchGameRequestToGameFilter(request dto.SearchGameRequest) *domain.GameFilter {
	return &domain.GameFilter{
		Name: request.Name,

		MinPlayTimeMinutes: request.MinPlayTimeMinutes,
		MaxPlayTimeMinutes: request.MaxPlayTimeMinutes,

		MinAge: request.MinAge,

		AvailableCountPlayers: request.AvailableCountPlayers,

		MinWeight: request.MinWeight,
		MaxWeight: request.MaxWeight,

		MinPolkaRating: request.MinPolkaRating,
		MinBggRating:   request.MinBggRating,

		Mechanics:  request.Mechanics,
		Categories: request.Categories,
		Publishers: request.Publishers,
		Designers:  request.Designers,

		Offset: request.Offset,
		Limit:  request.Limit,
	}
}

func validateFilter(filter *domain.GameFilter) error {
	if filter.MinPlayTimeMinutes != nil && *filter.MinPlayTimeMinutes < 0 {
		return fmt.Errorf("min_play_time_minutes must be greater than or equal to 0")
	}

	if filter.MaxPlayTimeMinutes != nil && *filter.MaxPlayTimeMinutes < 0 {
		return fmt.Errorf("max_play_time_minutes must be greater than or equal to 0")
	}

	if filter.MinAge != nil && *filter.MinAge < 0 {
		return fmt.Errorf("min_age must be greater than or equal to 0")
	}

	for _, count := range filter.AvailableCountPlayers {
		if count <= 0 {
			return fmt.Errorf("available_count_players must be greater than 0")
		}
	}

	if filter.MinWeight != nil && *filter.MinWeight < 0 {
		return fmt.Errorf("min_weight must be greater than or equal to 0")
	}

	if filter.MaxWeight != nil && *filter.MaxWeight < 0 {
		return fmt.Errorf("max_weight must be greater than or equal to 0")
	}

	if filter.MinPolkaRating != nil && *filter.MinPolkaRating < 0 {
		return fmt.Errorf("min_polka_rating must be greater than or equal to 0")
	}

	if filter.MinBggRating != nil && *filter.MinBggRating < 0 {
		return fmt.Errorf("min_bgg_rating must be greater than or equal to 0")
	}

	if filter.Offset < 0 {
		return fmt.Errorf("invalid offset")
	}

	if filter.Limit < 1 || filter.Limit > 100 {
		return fmt.Errorf("limit must be between 1 and 100")
	}

	if int64(filter.Offset)+int64(filter.Limit) > math.MaxInt32 {
		return fmt.Errorf("offset plus limit must not exceed %d", math.MaxInt32)
	}

	return nil
}

func normalizeFilter(filter *domain.GameFilter) *domain.GameFilter {
	if len(filter.Mechanics) > 0 {
		filter.Mechanics = deleteDuplicates(filter.Mechanics)
	}

	if len(filter.Categories) > 0 {
		filter.Categories = deleteDuplicates(filter.Categories)
	}

	if len(filter.Designers) > 0 {
		filter.Designers = deleteDuplicates(filter.Designers)
	}

	if len(filter.Publishers) > 0 {
		filter.Publishers = deleteDuplicates(filter.Publishers)
	}

	return filter
}

func deleteDuplicates(slice []string) []string {
	set := make(map[string]bool, len(slice))
	res := make([]string, 0, len(slice))

	for _, v := range slice {
		if set[v] {
			continue
		}

		set[v] = true
		res = append(res, v)
	}

	return res
}

func bggGameToDomain(game *domain.BggGameThing) *domain.Game {
	availableCountPlayers := make([]int32, 0)

	if game.MinPlayers > 0 {
		for i := game.MinPlayers; i <= game.MaxPlayers; i++ {
			availableCountPlayers = append(availableCountPlayers, i)
		}
	}

	return &domain.Game{
		BggID:                 &game.BggID,
		Name:                  game.Name,
		YearPublished:         game.YearPublished,
		Description:           &game.Description,
		MinPlayTimeMinutes:    &game.MinPlayTime,
		MaxPlayTimeMinutes:    &game.MaxPlayTime,
		MinAge:                &game.MinAge,
		AvailableCountPlayers: availableCountPlayers,
	}
}
