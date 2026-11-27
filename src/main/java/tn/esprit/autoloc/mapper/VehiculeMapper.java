package tn.esprit.autoloc.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.dto.EquipementDto;
import tn.esprit.autoloc.dto.VehiculeDto;
import tn.esprit.autoloc.dto.VehiculeRequest;

import java.util.List;

@Mapper(componentModel = "spring",
        uses = EquipementMapper.class,
        unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface VehiculeMapper {

    @Mapping(target = "idAgence", source = "agence.idAgence")
    @Mapping(target = "equipements", source = "equipements")
    VehiculeDto toDto(Vehicule vehicule);

    List<VehiculeDto> toDtoList(List<Vehicule> vehicules);

    List<EquipementDto> equipementsToDtoList(java.util.Set<tn.esprit.autoloc.domain.Equipement> equipements);

    @Mapping(target = "idVehicule", ignore = true)
    @Mapping(target = "agence", ignore = true)
    @Mapping(target = "equipements", ignore = true)
    Vehicule toEntity(VehiculeRequest request);

    @Mapping(target = "idVehicule", ignore = true)
    @Mapping(target = "agence", ignore = true)
    @Mapping(target = "equipements", ignore = true)
    void updateEntity(VehiculeRequest request, @MappingTarget Vehicule vehicule);
}
