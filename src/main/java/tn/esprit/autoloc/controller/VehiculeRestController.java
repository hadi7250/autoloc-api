package tn.esprit.autoloc.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.dto.TarificationDto;
import tn.esprit.autoloc.dto.VehiculeDto;
import tn.esprit.autoloc.dto.VehiculeRequest;
import tn.esprit.autoloc.mapper.VehiculeMapper;
import tn.esprit.autoloc.service.IVehiculeService;
import tn.esprit.autoloc.service.tarification.TarificationService;

import java.util.List;
import java.util.Locale;

@Tag(name = "Autoloc - CRUD des vehicules", description = "API CRUD pour les véhicules")
@RestController
@RequiredArgsConstructor // Better than @AllArgsConstructor for final fields (DIP)
@RequestMapping("/vehicule")
public class VehiculeRestController {

    // DIP: Depends on the abstraction (Interface), not the implementation
    private final IVehiculeService vehiculeService;
    private final TarificationService tarificationService;
    // DTO boundary: entities never leave the service layer
    private final VehiculeMapper vehiculeMapper;

    @Operation(summary = "Récupérer tous les véhicules de la base")
    @GetMapping("/retrieve-all-vehicules")
    public ResponseEntity<List<VehiculeDto>> getAllVehicules() {
        return ResponseEntity.ok(vehiculeMapper.toDtoList(vehiculeService.retrieveAllVehicules()));
    }

    @Operation(summary = "Récupérer un véhicule par son identifiant")
    @GetMapping("/retrieve-vehicule/{id}")
    public ResponseEntity<VehiculeDto> retrieveVehicule(@PathVariable("id") Long id) {
        // The GlobalExceptionHandler will catch the exception if ID doesn't exist
        return ResponseEntity.ok(vehiculeMapper.toDto(vehiculeService.retrieveVehicule(id)));
    }

    @Operation(summary = "Ajouter un nouveau véhicule")
    @PostMapping("/add-vehicule")
    public ResponseEntity<VehiculeDto> addVehicule(@Valid @RequestBody VehiculeRequest request) {
        // SRP: Controller handles HTTP concerns, mapping is delegated to MapStruct
        Vehicule created = vehiculeService.addVehicule(vehiculeMapper.toEntity(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(vehiculeMapper.toDto(created));
    }

    @Operation(summary = "Modifier un véhicule existant")
    @PutMapping("/modify-vehicule")
    public ResponseEntity<VehiculeDto> modifyVehicule(@RequestParam("id") Long id,
                                                      @Valid @RequestBody VehiculeRequest request) {
        Vehicule vehicule = vehiculeMapper.toEntity(request);
        vehicule.setIdVehicule(id);
        return ResponseEntity.ok(vehiculeMapper.toDto(vehiculeService.modifyVehicule(vehicule)));
    }

    @Operation(summary = "Supprimer un véhicule par son identifiant")
    @DeleteMapping("/remove-vehicule/{id}")
    public ResponseEntity<Void> removeVehicule(@PathVariable("id") Long id) {
        vehiculeService.removeVehicule(id);
        // SRP: Return 204 No Content for a successful delete
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Calculer le prix d'une location selon la politique tarifaire choisie")
    @GetMapping("/{id}/prix")
    public ResponseEntity<TarificationDto> calculerPrix(@PathVariable("id") Long id,
                                                        @RequestParam("type") String type,
                                                        @RequestParam("jours") int jours) {
        Vehicule vehicule = vehiculeService.retrieveVehicule(id);
        double prix = tarificationService.calculer(type, vehicule.getTarifJournalier().doubleValue(), jours);

        TarificationDto reponse = new TarificationDto(
                vehicule.getImmatriculation(),
                vehicule.getTarifJournalier(),
                type.toUpperCase(Locale.ROOT),
                jours,
                prix);
        return ResponseEntity.ok(reponse);
    }
}
