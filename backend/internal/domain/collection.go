package domain

import (
	"encoding/json"
	"fmt"
)

const (
	CollectionItemStatusOwn                CollectionItemStatus = "OWN"
	CollectionItemStatusPreviouslyOwned    CollectionItemStatus = "PREVIOUSLY_OWNED"
	CollectionItemStatusForTrade           CollectionItemStatus = "FOR_TRADE"
	CollectionItemStatusWantInTrade        CollectionItemStatus = "WANT_IN_TRADE"
	CollectionItemStatusWantToPlay         CollectionItemStatus = "WANT_TO_PLAY"
	CollectionItemStatusWantToBuy          CollectionItemStatus = "WANT_TO_BUY"
	CollectionItemStatusPreordered         CollectionItemStatus = "PREORDERED"
	CollectionItemStatusWishlistMustHave   CollectionItemStatus = "WISHLIST_MUST_HAVE"
	CollectionItemStatusWishlistLoveToHave CollectionItemStatus = "WISHLIST_LOVE_TO_HAVE"
	CollectionItemStatusWishlistLikeToHave CollectionItemStatus = "WISHLIST_LIKE_TO_HAVE"
	CollectionItemStatusWishlistThinking   CollectionItemStatus = "WISHLIST_THINKING"
	CollectionItemStatusWishlistDoNotBuy   CollectionItemStatus = "WISHLIST_DO_NOT_BUY"
)

type CollectionItemStatus string

type CollectionItem struct {
	OwnerID int64
	GameID  int64
	Note    UpdateField[string]
	Rating  UpdateField[int32]
	Status  UpdateField[[]CollectionItemStatus]
}

func (item *CollectionItem) ValidateStatus() error {
	if !item.Status.Set {
		return nil
	}

	if item.Status.Value == nil {
		return fmt.Errorf("status cannot be null")
	}

	for _, status := range *item.Status.Value {
		switch status {
		case CollectionItemStatusOwn, CollectionItemStatusPreviouslyOwned, CollectionItemStatusForTrade, CollectionItemStatusWantInTrade, CollectionItemStatusWantToPlay, CollectionItemStatusWantToBuy, CollectionItemStatusPreordered, CollectionItemStatusWishlistMustHave, CollectionItemStatusWishlistLoveToHave, CollectionItemStatusWishlistLikeToHave, CollectionItemStatusWishlistThinking, CollectionItemStatusWishlistDoNotBuy:
			continue
		default:
			return fmt.Errorf("invalid status: %s", status)
		}
	}

	return nil
}

type UpdateField[T any] struct {
	Set   bool
	Value *T
}

func (f *UpdateField[T]) UnmarshalJSON(data []byte) error {
	f.Set = true
	return json.Unmarshal(data, &f.Value)
}
