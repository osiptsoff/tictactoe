package ru.sbp.osiptsoff.tictactoe.reactor;

import reactor.core.publisher.Mono;
import reactor.core.publisher.Sinks.EmitResult;
import ru.sbp.osiptsoff.tictactoe.message.Message;

/**
 * Used to write message to outbound side of pipe.
 */
@FunctionalInterface
public interface Writer {
    Mono<EmitResult> write(Message message);
}
