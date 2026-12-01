package ru.sbp.osiptsoff.tictactoe.message.event;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import ru.sbp.osiptsoff.tictactoe.handler.codec.frame.identifier.Transportable;
import ru.sbp.osiptsoff.tictactoe.model.Id;

/**
 * Server registered client.
 */
@Transportable 
@RequiredArgsConstructor
@Getter
public class AuthPerformed implements Event {
    private final Id clientId;
}
