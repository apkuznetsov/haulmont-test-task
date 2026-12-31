package com.haulmont.testtask.pharmacydb.dto;

/**
 * Prescription priority as shown to the user.
 *
 * <p>The database stores the priority as a {@code TINYINT} restricted by a check constraint to
 * 1..3; it does not record which number means what. The assignment lists the three priorities in
 * increasing urgency (normal, cito — urgent, statim — immediate), so this enum fixes that order
 * as the canonical mapping between the stored number and the label shown in the UI.
 */
public enum PrescriptionPriority {

    NORMAL((byte) 1, "Normal"),
    CITO((byte) 2, "Cito"),
    STATIM((byte) 3, "Statim");

    private final byte value;
    private final String label;

    PrescriptionPriority(byte value, String label) {
        this.value = value;
        this.label = label;
    }

    public byte getValue() {
        return value;
    }

    public String getLabel() {
        return label;
    }

    /** Returns the priority stored under the given number, or {@code null} for anything else. */
    public static PrescriptionPriority of(byte value) {
        for (PrescriptionPriority priority : values()) {
            if (priority.value == value) {
                return priority;
            }
        }
        return null;
    }

    /** Human-readable name for any stored number; unknown numbers are shown as-is. */
    public static String labelOf(byte value) {
        PrescriptionPriority priority = of(value);
        return priority == null ? String.valueOf(value) : priority.getLabel();
    }
}
