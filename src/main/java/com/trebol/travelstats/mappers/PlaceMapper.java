package com.trebol.travelstats.mappers;

import com.trebol.travelstats.datatransferobjects.PlaceDTO;
import com.trebol.travelstats.domainobjects.Place;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import static org.mapstruct.InjectionStrategy.CONSTRUCTOR;
import static org.mapstruct.MappingConstants.ComponentModel.SPRING;

@Mapper(componentModel = SPRING, injectionStrategy = CONSTRUCTOR)
public interface PlaceMapper {

    // The id and the owner are never taken from the client
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    Place map(PlaceDTO placeDTO);

    PlaceDTO map(Place place);
}
