package tn.esprit.autoloc.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.dto.ContratDto;
import tn.esprit.autoloc.dto.ContratRequest;

import java.util.List;

@Mapper(componentModel = "spring",
        uses = PaiementMapper.class,
        unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ContratMapper {

    @Mapping(target = "idReservation", source = "reservation.idReservation")
    @Mapping(target = "paiements", source = "paiements")
    ContratDto toDto(Contrat contrat);

    List<ContratDto> toDtoList(List<Contrat> contrats);

    @Mapping(target = "idContrat", ignore = true)
    @Mapping(target = "reservation", ignore = true)
    @Mapping(target = "paiements", ignore = true)
    Contrat toEntity(ContratRequest request);

    @Mapping(target = "idContrat", ignore = true)
    @Mapping(target = "reservation", ignore = true)
    @Mapping(target = "paiements", ignore = true)
    void updateEntity(ContratRequest request, @MappingTarget Contrat contrat);
}
