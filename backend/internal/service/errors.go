package service

import "errors"

var (
	ErrUserAlreadyExists   = errors.New("user already exists")
	ErrInvalidCredentials  = errors.New("invalid credentials")
	ErrInvalidRefreshToken = errors.New("invalid refresh token")

	ErrCollectionItemAlreadyExists = errors.New("collection item already exists")
	ErrCollectionItemNotFound      = errors.New("collection item not found")
	ErrInvalidCollectionItem       = errors.New("invalid collection item")
	ErrGameNotFound                = errors.New("game not found")
	ErrInvalidGameLookup           = errors.New("invalid game identifiers")
	ErrInvalidGameFilter           = errors.New("invalid game filter")
	ErrUserNotFound                = errors.New("user not found")
)
