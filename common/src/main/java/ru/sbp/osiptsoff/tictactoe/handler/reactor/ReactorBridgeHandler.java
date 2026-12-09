package ru.sbp.osiptsoff.tictactoe.handler.reactor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import lombok.RequiredArgsConstructor;
import reactor.core.Disposable;
import ru.sbp.osiptsoff.tictactoe.message.Message;
import ru.sbp.osiptsoff.tictactoe.message.event.AuthPerformed;
import ru.sbp.osiptsoff.tictactoe.message.event.error.ConnectionClosed;
import ru.sbp.osiptsoff.tictactoe.model.Id;
import ru.sbp.osiptsoff.tictactoe.reactor.DuplexRegistry;
import ru.sbp.osiptsoff.tictactoe.reactor.Pipe;

/**
 * Emits inbound messages to sink, accepts messages
 * from sink and writes them on wire, building a bridge
 * between netty and reactor.
 */
@RequiredArgsConstructor
public class ReactorBridgeHandler extends ChannelInboundHandlerAdapter {
    private static final Logger LOG = LoggerFactory.getLogger(ReactorBridgeHandler.class);

    private final DuplexRegistry duplexRegistry;

    private Id clientId;
    private Pipe pipe;
    private Disposable subscription;

    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) {
        if (!Message.class.isAssignableFrom(msg.getClass())) {
            ctx.fireChannelRead(msg);
            LOG.warn("unauthorized message broke through auth handler");
            return;
        }
        if (pipe == null) {
            return;
        }

        Message message = (Message) msg;
        pipe.outbound().write(message);
    }

    @Override
    public void channelInactive(ChannelHandlerContext ctx) {
        if (pipe != null) {
            pipe
                .outbound().write(new ConnectionClosed())
                .subscribe(_ -> deregisterDuplex());
        }
        ctx.fireChannelInactive();
    }

    @Override
    public void userEventTriggered(ChannelHandlerContext ctx, Object evt) {
        // is not our message at all
        if (!Message.class.isAssignableFrom(evt.getClass())) {
            ctx.fireUserEventTriggered(evt);
            LOG.warn("unauthorized message broke through auth handler");
        // is our auth message
        } else if (AuthPerformed.class.isAssignableFrom(evt.getClass())) {
            AuthPerformed authPerformed = (AuthPerformed) evt;
            registerDuplex(ctx, authPerformed);
            ctx.fireUserEventTriggered(evt);
        // is our non-auth message and we have where to send it
        } else if (pipe != null) {
            pipe.outbound().write((Message) evt);
        } else {
            LOG.warn("unauthorized app event broke through auth handler");
        }
    }

    private void registerDuplex(ChannelHandlerContext ctx, AuthPerformed authPerformed) {
        clientId = authPerformed.getClientId();
        pipe = duplexRegistry.registerClient(authPerformed);
        subscription = pipe.inbound()
            .ofType(Message.class)
            .subscribe(
                evt -> ctx.channel().writeAndFlush(evt),
                // logic-side errors, they will not be sent here, and 
                // netty should not know about them
                err -> {}
            );
    }

    private void deregisterDuplex() {
        subscription.dispose();
        duplexRegistry.deregisterClient(clientId);
    }
}
