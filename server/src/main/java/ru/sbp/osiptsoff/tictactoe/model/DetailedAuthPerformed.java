package ru.sbp.osiptsoff.tictactoe.model;

import lombok.Getter;
import ru.sbp.osiptsoff.tictactoe.message.event.AuthPerformed;

/**
 * Auth performed event with additional info to send through pipe.
 */
@Getter
public class DetailedAuthPerformed extends AuthPerformed {
    private final ClientDescription clientDescription;

    public DetailedAuthPerformed(ClientDescription clientDescription, Id clientId) {
        super(clientId);
        this.clientDescription = clientDescription;
    }
}
