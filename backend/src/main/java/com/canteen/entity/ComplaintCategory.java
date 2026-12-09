package com.canteen.entity;

public enum ComplaintCategory {
    FOOD_QUALITY("Food Quality"),
    FOOD_QUANTITY("Food Quantity"),
    HYGIENE("Hygiene"),
    LATE_SERVICE("Late Service"),
    WRONG_ORDER("Wrong Order"),
    STAFF_BEHAVIOUR("Staff Behaviour"),
    OTHER("Other");

    private final String label;

    ComplaintCategory(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
