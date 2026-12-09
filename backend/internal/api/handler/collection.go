package handler

import (
	"context"
	"errors"
	"fmt"
	"log/slog"
	"net/http"
	"strconv"

	"github.com/gin-gonic/gin"
	"github.com/polka/backend/internal/api/dto"
	"github.com/polka/backend/internal/domain"
	"github.com/polka/backend/internal/model"
	"github.com/polka/backend/internal/service"
)

type CollectionService interface {
	AddGameToCollection(ctx context.Context, gameID int64, userID int64) error
	DeleteGameFromCollection(ctx context.Context, gameID int64, userID int64) error
	GetCollection(ctx context.Context, userID int64) ([]model.Game, error)
	UpdateCollectionItem(ctx context.Context, gameID int64, userID int64, item *domain.CollectionItem) error
}
type CollectionHandler struct {
	collectionService CollectionService
	log               *slog.Logger
}

func NewCollectionHandler(s CollectionService, log *slog.Logger) *CollectionHandler {
	return &CollectionHandler{
		collectionService: s,
		log:               log,
	}
}

func (h *CollectionHandler) AddGameToCollection(c *gin.Context) {
	request := dto.CreateCollectionItemRequest{}

	if err := c.ShouldBindJSON(&request); err != nil {
		c.AbortWithStatusJSON(http.StatusBadRequest, gin.H{"error": err.Error()})
		return
	}

	id, err := getUserIDFromContext(c)
	if err != nil {
		c.JSON(http.StatusUnauthorized, gin.H{"error": err.Error()})
		return
	}

	if err := h.collectionService.AddGameToCollection(c.Request.Context(), request.GameID, id); err != nil {
		h.respondCollectionError(c, err)
		return
	}

	c.JSON(http.StatusOK, gin.H{"message": "success"})
}

func (h *CollectionHandler) DeleteGameFromCollection(c *gin.Context) {
	request := dto.DeleteFromCollectionRequest{}

	if err := c.ShouldBindJSON(&request); err != nil {
		c.AbortWithStatusJSON(http.StatusBadRequest, gin.H{"error": err.Error()})
		return
	}

	id, err := getUserIDFromContext(c)
	if err != nil {
		c.JSON(http.StatusUnauthorized, gin.H{"error": err.Error()})
		return
	}

	if err := h.collectionService.DeleteGameFromCollection(c.Request.Context(), request.GameID, id); err != nil {
		h.respondCollectionError(c, err)
		return
	}

	c.Status(http.StatusNoContent)
}

func (h *CollectionHandler) GetCollection(c *gin.Context) {
	id, err := getUserIDFromContext(c)
	if err != nil {
		c.JSON(http.StatusUnauthorized, gin.H{"error": err.Error()})
		return
	}

	games, err := h.collectionService.GetCollection(c.Request.Context(), id)
	if err != nil {
		h.respondCollectionError(c, err)
		return
	}

	response := dto.GetCollectionResponse{
		Games: games,
	}

	c.JSON(http.StatusOK, response)
}

func (h *CollectionHandler) UpdateCollectionItem(c *gin.Context) {
	request := dto.UpdateCollectionItemRequest{}
	if err := c.ShouldBindJSON(&request); err != nil {
		c.AbortWithStatusJSON(http.StatusBadRequest, gin.H{"error": err.Error()})
		return
	}

	id, err := getUserIDFromContext(c)
	if err != nil {
		c.JSON(http.StatusUnauthorized, gin.H{"error": err.Error()})
		return
	}

	gameID, err := getGameIDFromPath(c)
	if err != nil {
		c.JSON(http.StatusBadRequest, gin.H{"error": err.Error()})
		return
	}

	item := domain.CollectionItem{OwnerID: id, GameID: gameID, Note: request.Note, Rating: request.Rating, Status: request.Status}

	if err := h.collectionService.UpdateCollectionItem(c.Request.Context(), gameID, id, &item); err != nil {
		h.respondCollectionError(c, err)
		return
	}

	c.Status(http.StatusNoContent)
}

func (h *CollectionHandler) respondCollectionError(c *gin.Context, err error) {
	switch {
	case errors.Is(err, service.ErrInvalidCollectionItem):
		c.JSON(http.StatusBadRequest, gin.H{"error": err.Error()})
	case errors.Is(err, service.ErrUserNotFound):
		c.JSON(http.StatusUnauthorized, gin.H{"error": "unauthorized"})
	case errors.Is(err, service.ErrGameNotFound), errors.Is(err, service.ErrCollectionItemNotFound):
		c.JSON(http.StatusNotFound, gin.H{"error": err.Error()})
	case errors.Is(err, service.ErrCollectionItemAlreadyExists):
		c.JSON(http.StatusConflict, gin.H{"error": err.Error()})
	default:
		h.log.ErrorContext(c.Request.Context(), "collection request failed", slog.Any("error", err))
		c.JSON(http.StatusInternalServerError, gin.H{"error": "internal server error"})
	}
}

func getGameIDFromPath(c *gin.Context) (int64, error) {
	value := c.Param("game_id")

	id, err := strconv.ParseInt(value, 10, 64)
	if err != nil || id <= 0 {
		return 0, errors.New("game_id must be a positive integer")
	}

	return id, nil
}

func getUserIDFromContext(c *gin.Context) (int64, error) {
	value, exists := c.Get("user_id")
	if !exists {
		return 0, fmt.Errorf("unauthorized")
	}

	id, ok := value.(int64)
	if !ok {
		return 0, fmt.Errorf("invalid type user id")
	}

	return id, nil
}
