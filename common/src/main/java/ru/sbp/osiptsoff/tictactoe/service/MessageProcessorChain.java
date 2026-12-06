package ru.sbp.osiptsoff.tictactoe.service;

import java.util.HashMap;
import java.util.Map;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import ru.sbp.osiptsoff.tictactoe.message.Message;

/**
 * Chain of responsibility adapted to store and apply logic-side
 * message handlers.
 */
public final class MessageProcessorChain {
    private final Map<Class<?>, Link<?>> links = new HashMap<>();

    public MessageProcessorChain(Link<?>... links) {
        for (Link<?> link : links) {
            this.links.put(link.getClazz(), link);
        }
    }

    public <T extends Message> void process(T message) {
        Link<?> link = links.get(message.getClass());
        if (link != null) {
            link.process(message);
        } else {
            throw new UnsupportedOperationException("Incompatible message type");
        }
    }

    @RequiredArgsConstructor
    public static class Link<T extends Message> {
        @Getter
        private final Class<T> clazz;
        private final LinkAction<T> action;

        public final boolean process(Message message) {
            // intentional exact match
            if (getClazz() == message.getClass()) {
                action.doProcess(getClazz().cast(message));
                return true;
            }
            return false;
        }

    }

    @FunctionalInterface
    public interface LinkAction<T extends Message> {
        void doProcess(T message);
    }
}
