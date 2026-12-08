package ru.sbp.osiptsoff.tictactoe.server.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.BaseSubscriber;
import ru.sbp.osiptsoff.tictactoe.message.Message;
import ru.sbp.osiptsoff.tictactoe.message.event.error.ConnectionClosed;
import ru.sbp.osiptsoff.tictactoe.model.ClientDescription;
import ru.sbp.osiptsoff.tictactoe.model.Id;
import ru.sbp.osiptsoff.tictactoe.reactor.Writer;
import ru.sbp.osiptsoff.tictactoe.service.MessageProcessorChain;

/**
 * Client message handler. Processes message from associated client.
 */
@RequiredArgsConstructor
public class ClientSubscription extends BaseSubscriber<Message> {
    private static final Logger LOG = LoggerFactory.getLogger(ClientSubscription.class);

    private final MessageProcessorChain processorChain = newChain();

    private final ClientDescription clientDescription;
    private final Id clientId;
    private final Writer writer;

    @Override
    public void hookOnNext(Message t) {
        processorChain.process(t);
    }

    @Override
    public void hookOnError(Throwable t) {
        LOG.error("Error on client logic side", t);
    }

    private void onConnectionClosed(ConnectionClosed connectionClosed) {
        LOG.debug("Client '{}': connection closed", clientId);
        dispose();
    }

    private MessageProcessorChain newChain() {
        return new MessageProcessorChain(
            new MessageProcessorChain.Link<>(ConnectionClosed.class, this::onConnectionClosed)
        );
    }    
}
