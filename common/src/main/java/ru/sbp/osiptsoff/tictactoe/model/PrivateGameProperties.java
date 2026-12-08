package ru.sbp.osiptsoff.tictactoe.model;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Properties by which private game is identified
 */
@Getter
@EqualsAndHashCode
@RequiredArgsConstructor
public final class PrivateGameProperties {
    private final String name;
}
