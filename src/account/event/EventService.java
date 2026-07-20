package account.event;

import account.event.dto.EventResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.Instant;
import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EventService {

    private final EventRepository repository;

    private final EventMapper mapper;

    public void log(Event.Action action, String subject, String object) {
        String path = ((ServletRequestAttributes) RequestContextHolder
                .currentRequestAttributes()).getRequest().getRequestURI();
        log(action, subject, object, path);
    }

    public void log(Event.Action action, String subject, String object, String path) {
        Event event = new Event();
        event.setDate(Date.from(Instant.now()));
        event.setAction(action);
        event.setSubject(subject);
        event.setObject(object);
        event.setPath(path);
        repository.save(event);
    }

    public List<EventResponse> findAll() {
        return repository.findAll(Sort.by("id")).stream().map(mapper::toResponse).toList();
    }
}
