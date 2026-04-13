package me.allync.multilobby.model;

public record MoveResult(Type type, HubDefinition hub, boolean overflow) {

    public enum Type {
        SUCCESS,
        ALREADY_ASSIGNED,
        HUB_FULL,
        INVALID_HUB,
        NO_VALID_HUBS
    }
}
