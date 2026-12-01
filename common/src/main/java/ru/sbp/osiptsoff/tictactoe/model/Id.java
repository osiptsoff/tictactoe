package ru.sbp.osiptsoff.tictactoe.model;

import lombok.EqualsAndHashCode;
import lombok.RequiredArgsConstructor;

/**
 * Id. Guaranteed to be HashMap-compatible.
 */
@RequiredArgsConstructor
@EqualsAndHashCode
public class Id {
    private final String id;
}
