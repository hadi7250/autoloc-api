package tn.esprit.autoloc.dto;

import java.math.BigDecimal;

/**
 * Réponse typée de l'endpoint de tarification (remplace une Map non typée).
 */
public record TarificationDto(
        String immatriculation,
        BigDecimal tarifJournalier,
        String type,
        int jours,
        double prix) {
}
