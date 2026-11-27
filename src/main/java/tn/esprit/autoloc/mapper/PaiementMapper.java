package tn.esprit.autoloc.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;
import tn.esprit.autoloc.domain.Paiement;
import tn.esprit.autoloc.dto.PaiementDto;
import tn.esprit.autoloc.dto.PaiementRequest;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface PaiementMapper {

    @Mapping(target = "idContrat", source = "contrat.idContrat")
    PaiementDto toDto(Paiement paiement);

    List<PaiementDto> toDtoList(List<Paiement> paiements);

    @Mapping(target = "idPaiement", ignore = true)
    @Mapping(target = "contrat", ignore = true)
    Paiement toEntity(PaiementRequest request);

    @Mapping(target = "idPaiement", ignore = true)
    @Mapping(target = "contrat", ignore = true)
    void updateEntity(PaiementRequest request, @MappingTarget Paiement paiement);
}
