package com.canteen.entity;

public enum OrderStatus {
    PLACED,
    ACCEPTED,
    PREPARING,
    READY,
    COMPLETED,
    CANCELLED;

    public boolean canTransitionTo(OrderStatus nextStatus) {
        if (this == nextStatus) {
            return true;
        }
        return switch (this) {
            case PLACED -> nextStatus == ACCEPTED || nextStatus == CANCELLED;
            case ACCEPTED -> nextStatus == PREPARING || nextStatus == CANCELLED;
            case PREPARING -> nextStatus == READY;
            case READY -> nextStatus == COMPLETED;
            case COMPLETED, CANCELLED -> false;
        };
    }

    public boolean isCancellableByStudent() {
        return this == PLACED || this == ACCEPTED;
    }
}
