package ru.sbp.osiptsoff.tictactoe.server.service;

import java.util.concurrent.Executor;

import reactor.core.Disposable;
import reactor.core.publisher.SignalType;
import reactor.core.scheduler.Scheduler;
import reactor.core.scheduler.Schedulers;
import ru.sbp.osiptsoff.tictactoe.message.Message;
import ru.sbp.osiptsoff.tictactoe.reactor.DuplexRegistry;
import ru.sbp.osiptsoff.tictactoe.server.Server;
import ru.sbp.osiptsoff.tictactoe.server.handler.auth.AuthRegistry;

/**
 * Pipe organizer. Processes client's registration and deregistration events,
 * passes required data to event processors, disposes subscriptions.
 */
public final class SubscriptionHandler implements Disposable {
    private final AuthRegistry authRegistry;
    private final Disposable registerEventsSubscription;
    private final Scheduler scheduler;

    public SubscriptionHandler(Server server, Executor executor) {
        this.authRegistry = server.getAuthRegistry();
        this.scheduler = Schedulers.fromExecutor(executor);

        registerEventsSubscription = server.getDuplexRegistry().getRegisterEvents()
            .publishOn(scheduler)
            .subscribe(this::onClientRegistered);
    }

    @Override
    public void dispose() {
        registerEventsSubscription.dispose();
        scheduler.disposeGracefully();
    }

    private void onClientRegistered(DuplexRegistry.IdAndPipe e) {
        Scheduler subscriptionScheduler = Schedulers.single(scheduler);
        ClientSubscription subscription = new ClientSubscription(
            authRegistry.get(e.getId()), e.getId(), e.getPipe().outbound()) {
                @Override
                public void hookFinally(SignalType type) {
                    super.hookFinally(type);
                    subscriptionScheduler.dispose();
                }
            };

        e.getPipe().inbound()
            .ofType(Message.class)
            .publishOn(subscriptionScheduler)
            .subscribe(subscription);
    }
}
