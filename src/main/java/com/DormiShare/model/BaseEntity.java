package com.DormiShare.model;

import java.util.UUID;

/**
 * Common parent of every entity that is stored and shown in the app
 * (Location, Room, Tenant, BillRecord).
 * Holds the unique id and forces each subclass to say how it should be displayed.
 */
public abstract class BaseEntity {
    private String id = UUID.randomUUID().toString();

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    /** The text shown for this entity in lists, combo boxes and dialogs. */
    public abstract String getDisplayName();

    /** JavaFX controls call toString(), so every entity shows its display name. */
    @Override
    public String toString() { return getDisplayName(); }
}