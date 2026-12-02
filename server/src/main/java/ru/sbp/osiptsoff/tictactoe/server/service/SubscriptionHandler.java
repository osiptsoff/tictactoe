package ru.sbp.osiptsoff.tictactoe.server.service;

import reactor.core.Disposable;
import reactor.core.scheduler.Scheduler;
import ru.sbp.osiptsoff.tictactoe.message.Message;
import ru.sbp.osiptsoff.tictactoe.reactor.DuplexRegistry;
import ru.sbp.osiptsoff.tictactoe.server.handler.auth.AuthRegistry;

/**
 * Pipe organizer. Processes client's registration and deregistration events,
 * passes required data to event processors, disposes subscriptions.
 */
public final class SubscriptionHandler implements Disposable {
    private final AuthRegistry authRegistry;
    private final Disposable registerEventsSubscription;

    public SubscriptionHandler(Scheduler scheduler, AuthRegistry authRegistry, DuplexRegistry duplexRegistry) {
        this.authRegistry = authRegistry;

        registerEventsSubscription = duplexRegistry.getRegisterEvents()
            .subscribeOn(scheduler)
            .subscribe(e -> onClientRegistered(scheduler, e));
    }

    @Override
    public void dispose() {
        registerEventsSubscription.dispose();
    }

    private void onClientRegistered(Scheduler scheduler, DuplexRegistry.IdAndPipe e) {
        e.getPipe().inbound()
            .ofType(Message.class)
            .subscribeOn(scheduler)
            .subscribe(new ClientSubscription(
                authRegistry.get(e.getId()),
                e.getId(),
                e.getPipe().outbound())
            );
    }
}
