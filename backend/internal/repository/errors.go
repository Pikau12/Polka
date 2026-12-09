package repository

import "errors"

var (
	ErrLoginAlreadyExists  = errors.New("user already exists")
	ErrEmailAlreadyExists  = errors.New("user already exists")
	ErrUserNotFound        = errors.New("user not found")
	ErrAuthSessionNotFound = errors.New("auth session not found")

	ErrGameNotFound      = errors.New("game not found")
	ErrGameAlreadyExists = errors.New("game already exists")

	ErrCollectionItemAlreadyExists = errors.New("collection item already exists")
	ErrCollectionItemNotFound      = errors.New("collection item not found")
)
