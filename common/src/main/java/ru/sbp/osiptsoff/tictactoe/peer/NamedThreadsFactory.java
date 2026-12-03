package ru.sbp.osiptsoff.tictactoe.peer;

import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicInteger;

import lombok.RequiredArgsConstructor;

/**
 * Creates threads with distinguishable names (may be sufficient for testing).
 */
@RequiredArgsConstructor
public class NamedThreadsFactory implements ThreadFactory {
    private final AtomicInteger threadCounter = new AtomicInteger(0);
    private final String threadsPrefix;

    @Override
    public Thread newThread(Runnable r) {
        return new Thread(r, newName());
    }

    private String newName() {
        return String.format("pool-'%s'_thread-'%d'",
            threadsPrefix, threadCounter.getAndIncrement());
    }
    
}
