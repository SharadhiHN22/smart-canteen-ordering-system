package com.canteen.entity;

public enum ComplaintStatus {
    PENDING,
    IN_PROGRESS,
    RESOLVED;

    public boolean canTransitionTo(ComplaintStatus nextStatus) {
        if (nextStatus == null) {
            return false;
        }
        if (this == nextStatus) {
            return true;
        }
        return switch (this) {
            case PENDING -> nextStatus == IN_PROGRESS || nextStatus == RESOLVED;
            case IN_PROGRESS -> nextStatus == RESOLVED;
            case RESOLVED -> false;
        };
    }
}
