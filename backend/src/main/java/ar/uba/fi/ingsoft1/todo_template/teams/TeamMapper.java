package ar.uba.fi.ingsoft1.todo_template.teams;

import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.springframework.web.multipart.MultipartFile;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface TeamMapper {
	@Mapping(target = "captain", ignore = true)
	@Mapping(target = "matchesAsTeam1", ignore = true)
	@Mapping(target = "matchesAsTeam2", ignore = true)
	@Mapping(target = "members", ignore = true)
	@Mapping(target = "name", ignore = true)
	Team toTeam(TeamUpdateDTO teamUpdateDTO, @MappingTarget Team team);
	
	default byte[] map(MultipartFile value) {
		try {
			return value != null ? value.getBytes() : null;
		} catch (Exception e) {
			return null;
		}
	}
}
