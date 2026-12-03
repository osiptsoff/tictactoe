package ru.sbp.osiptsoff.tictactoe.reactor;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;
import ru.sbp.osiptsoff.tictactoe.model.Id;

/**
 * Peer's registry of all connected peers.
 */
@RequiredArgsConstructor
public class DuplexRegistry {
    private final Map<Id, Duplex> registry = new ConcurrentHashMap<>();

    private final Sinks.Many<IdAndPipe> registerEvents = Sinks.many().unicast().onBackpressureBuffer();
    private final Sinks.Many<IdAndPipe> deregisterEvents = Sinks.many().unicast().onBackpressureBuffer();

    /**
     * Create reactor's duplex for channel and memorize it.
     * 
     * @param clientId client's id
     */
    public Pipe registerClient(Id clientId) {
        Duplex duplex = registry.get(clientId);
        if (duplex == null) {
            duplex = new Duplex();
            registry.put(clientId, duplex);
        }

        registerEvents.tryEmitNext(new IdAndPipe(clientId, duplex.getLogicSide()));
        return duplex.getHandlerSide();
    }

    /**
     * Close reactor's duplex for channel and forget it.
     * 
     * @param clientId client's id
     */
    public void deregisterClient(Id clientId) {
        Duplex duplex = registry.get(clientId);
        if (duplex == null) {
            return;
        }

        duplex.close();

        registry.remove(clientId);
        deregisterEvents.tryEmitNext(new IdAndPipe(clientId, duplex.getLogicSide()));
    }

    /**
     * @return flux of register events
     */
    public Flux<IdAndPipe> getRegisterEvents() {
        return registerEvents.asFlux();
    }

    /**
     * @return flux of deregister events
     */
    public Flux<IdAndPipe> getDeregisterEvents() {
        return deregisterEvents.asFlux();
    }

    @Getter
    @AllArgsConstructor
    public class IdAndPipe {
        private final Id id;
        private final Pipe pipe;
    }
}
