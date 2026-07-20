package account.event.dto;

import java.util.Date;

public record EventResponse(Date date, Action action, String subject, String object, String path) {

    public enum Action {
        CREATE_USER,
        CHANGE_PASSWORD,
        ACCESS_DENIED,
        LOGIN_FAILED,
        GRANT_ROLE,
        REMOVE_ROLE,
        LOCK_USER,
        UNLOCK_USER,
        DELETE_USER,
        BRUTE_FORCE
    }
}
