package ru.sbp.osiptsoff.tictactoe.server;

import io.netty.bootstrap.Bootstrap;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelOption;
import io.netty.channel.socket.nio.NioDatagramChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import ru.sbp.osiptsoff.tictactoe.config.ServerConfig;
import ru.sbp.osiptsoff.tictactoe.peer.AbstractPeer;
import ru.sbp.osiptsoff.tictactoe.server.handler.DataChannelInitializer;
import ru.sbp.osiptsoff.tictactoe.server.handler.EventChannelInitializer;
import ru.sbp.osiptsoff.tictactoe.server.handler.auth.AuthRegistry;
import ru.sbp.osiptsoff.tictactoe.server.handler.auth.id.LongIdGenerator;
import ru.sbp.osiptsoff.tictactoe.server.service.SubscriptionHandler;

@RequiredArgsConstructor
public class Server extends AbstractPeer {
    @Getter(onMethod = @__(@Override))
    private final ServerConfig config;

    @Getter
    private final AuthRegistry authRegistry = new AuthRegistry(new LongIdGenerator());

    /**
     * No actual use needed - this object listens events from pipes
     */
    private SubscriptionHandler subscriptionHandler;

    @Override
    public synchronized void start() {
        if (!isRunning()) {
            super.start();
            subscriptionHandler = new SubscriptionHandler(
                    getThreads().getProcessorGroup(), getAuthRegistry(), getDuplexRegistry());
        }
    }

    @Override 
    public synchronized void stop() {
        if (isRunning()) {
            subscriptionHandler.dispose();
            super.stop();
        }
    }

    @Override
    protected ChannelFuture setupEventChannel() {
        ServerBootstrap bootstrap = new ServerBootstrap();

        bootstrap
            .group(getThreads().getBossGroup(), getThreads().getWorkerGroup())
            .channel(NioServerSocketChannel.class)
            .childHandler(new EventChannelInitializer(this))
            .option(ChannelOption.SO_BACKLOG, 128)
            .childOption(ChannelOption.SO_KEEPALIVE, true);

        return bootstrap.bind(getConfig().getPort().getEvent());
    }

    @Override
    protected ChannelFuture setupDataChannel() {
        Bootstrap bootstrap = new Bootstrap();

        bootstrap
            .group(getThreads().getWorkerGroup())
            .channel(NioDatagramChannel.class)
            .handler(new DataChannelInitializer(this));
        
        return bootstrap.bind(getConfig().getPort().getData());
    }
}
