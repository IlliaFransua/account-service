package account.event;

import account.event.dto.EventResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class EventController {

    private final EventService service;

    @GetMapping("/api/security/events/")
    public List<EventResponse> findAll() {
        return service.findAll();
    }
}
