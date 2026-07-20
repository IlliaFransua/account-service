package account.event;

import account.event.dto.EventResponse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface EventMapper {

    EventResponse toResponse(Event event);
}
