package com.example.airportManager.dto.flight;

import java.util.UUID;

/**
 * A passenger's entry in a flight's manifest, as seen by staff. The travel document
 * number is masked ({@link #maskDocNumber(String)}) rather than shown in full, since a
 * manifest listing many passengers at once does not need it in the clear; a reduced
 * exposure surface here is the point, not an incidental detail.
 */
public record PassengerInfoDTO(
        UUID userId,
        String email,
        String docType,
        String maskedDocNumber,
        String nationality,
        String pnr,
        String bookingStatus
) {
    /**
     * Masks a travel document number for display in a listing, keeping only the last
     * four characters visible.
     *
     * @param docNumber the real document number; may be {@code null}
     * @return a masked string of the same length, or {@code "****"} if the input is
     *         {@code null} or too short to mask meaningfully
     */
    public static String maskDocNumber(String docNumber) {
        if (docNumber == null || docNumber.length() <= 4) {
            return "****";
        }
        return "*".repeat(docNumber.length() - 4) + docNumber.substring(docNumber.length() - 4);
    }
}
