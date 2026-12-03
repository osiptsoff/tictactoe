package ru.sbp.osiptsoff.tictactoe.server.service;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.BaseSubscriber;
import ru.sbp.osiptsoff.tictactoe.message.Message;
import ru.sbp.osiptsoff.tictactoe.model.ClientDescription;
import ru.sbp.osiptsoff.tictactoe.model.Id;
import ru.sbp.osiptsoff.tictactoe.reactor.Writer;

/**
 * Client message handler. Processes message from associated client.
 */
@RequiredArgsConstructor
public class ClientSubscription extends BaseSubscriber<Message> {
    private final ClientDescription clientDescription;
    private final Id clientId;
    private final Writer writer;

    @Override
    public void hookOnNext(Message t) {
        // todo
    }

    @Override
    public void hookOnError(Throwable t) {
        // todo
    }

    @Override
    public void hookOnComplete() {
        // todo
    }
    
}
