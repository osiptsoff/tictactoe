package ru.sbp.osiptsoff.tictactoe.server.exception;

import lombok.experimental.StandardException;

/**
 * Indicates that no nore players are allowed to register in game
 */
@StandardException
public class RegistrationCancelledException extends RuntimeException {
    
}
