package ru.sbp.osiptsoff.tictactoe.server.service;

import java.util.concurrent.Executor;

import reactor.core.Disposable;
import reactor.core.publisher.SignalType;
import reactor.core.scheduler.Scheduler;
import reactor.core.scheduler.Schedulers;
import ru.sbp.osiptsoff.tictactoe.message.Message;
import ru.sbp.osiptsoff.tictactoe.model.ClientDescription;
import ru.sbp.osiptsoff.tictactoe.model.DetailedAuthPerformed;
import ru.sbp.osiptsoff.tictactoe.reactor.DuplexRegistry;
import ru.sbp.osiptsoff.tictactoe.server.Server;

/**
 * Pipe organizer. Processes client's registration and deregistration events,
 * passes required data to event processors, disposes subscriptions.
 */
public final class SubscriptionHandler implements Disposable {
    private final Disposable registerEventsSubscription;
    private final Scheduler scheduler;

    public SubscriptionHandler(Server server, Executor executor) {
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

    private void onClientRegistered(DuplexRegistry.EventAndPipe e) {
        Scheduler subscriptionScheduler = Schedulers.single(scheduler);

        ClientDescription clientDescription = null;
        if (e.getAuthPerformed() instanceof DetailedAuthPerformed ap) {
            clientDescription = ap.getClientDescription();
        }
        
        ClientSubscription subscription = new ClientSubscription(
            clientDescription, e.getAuthPerformed().getClientId(), e.getPipe().outbound()) {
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
