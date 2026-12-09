package domain

type GameFilter struct {
	Name string

	MinPlayTimeMinutes *int32
	MaxPlayTimeMinutes *int32

	MinAge *int32

	AvailableCountPlayers []int32

	MinWeight *float64
	MaxWeight *float64

	MinPolkaRating *float64
	MinBggRating   *float64

	Mechanics  []string
	Categories []string
	Publishers []string
	Designers  []string

	Offset int32
	Limit  int32
}

type GameSearchInfo struct {
	ID            int64  `json:"id"`
	BggID         int64  `json:"bgg_id"`
	Name          string `json:"name"`
	YearPublished *int32 `json:"year_published,omitempty"`
}

type Game struct {
	ServerID              int64
	BggID                 *int64
	Name                  string
	Description           *string
	YearPublished         int32
	BggRating             *float64
	PolkaRating           *float64
	BestCountPlayers      []int32
	AvailableCountPlayers []int32
	MinPlayTimeMinutes    *int32
	MaxPlayTimeMinutes    *int32
	MinAge                *int32
	Weight                *float64
}

type BggGameThing struct {
	BggID int64

	Thumbnail string
	Image     string

	Name string

	Description string

	YearPublished int32

	MinPlayers int32
	MaxPlayers int32

	PlayingTime int32

	MinPlayTime int32
	MaxPlayTime int32

	MinAge int32
}

type BggGameSearch struct {
	BggID         int64
	Name          string
	YearPublished int32
}
