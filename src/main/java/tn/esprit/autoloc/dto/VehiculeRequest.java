package tn.esprit.autoloc.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.StatutVehicule;

import java.math.BigDecimal;

/**
 * Cree ou modifie un vehicule. L'agence et les equipements ne sont volontairement
 * pas exposes ici : ils s'affectent via les operations dediees du service.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class VehiculeRequest {

    @NotBlank
    @Size(max = 20)
    private String immatriculation;

    @NotBlank
    @Size(max = 50)
    private String marque;

    @NotBlank
    @Size(max = 50)
    private String modele;

    @NotNull
    private CategorieVehicule categorie;

    @NotNull
    @DecimalMin(value = "0.01", message = "Le tarif journalier doit etre strictement positif.")
    private BigDecimal tarifJournalier;

    @NotNull
    private StatutVehicule statut;
}
