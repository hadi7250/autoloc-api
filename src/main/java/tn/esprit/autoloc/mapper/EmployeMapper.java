package tn.esprit.autoloc.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.dto.EmployeDto;
import tn.esprit.autoloc.dto.EmployeRequest;

import java.util.List;

/**
 * Mapping Employe <-> DTOs. L'association vers Agence est exposee comme un simple id,
 * ce qui evite les cycles de serialisation et les chargements paresseux.
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface EmployeMapper {

    @Mapping(target = "idAgence", source = "agence.idAgence")
    EmployeDto toDto(Employe employe);

    List<EmployeDto> toDtoList(List<Employe> employes);

    @Mapping(target = "idEmploye", ignore = true)
    @Mapping(target = "agence", ignore = true)
    Employe toEntity(EmployeRequest request);

    @Mapping(target = "idEmploye", ignore = true)
    @Mapping(target = "agence", ignore = true)
    void updateEntity(EmployeRequest request, @MappingTarget Employe employe);
}
