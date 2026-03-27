package ru.kiverak.candidateservice.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import ru.kiverak.candidateservice.dto.CandidateDto;
import ru.kiverak.candidateservice.model.Candidate;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface CandidateMapper {

    CandidateDto toDto(Candidate entity);
    Candidate toEntity(CandidateDto dto);
    List<CandidateDto> toDtoList(List<Candidate> entities);

}
