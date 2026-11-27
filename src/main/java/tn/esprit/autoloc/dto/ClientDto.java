package tn.esprit.autoloc.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ClientDto {

    private Long idClient;
    private String nom;
    private String prenom;
    private String email;
    private String numPermis;
    private String telephone;
    private LocalDate dateInscription;
}
