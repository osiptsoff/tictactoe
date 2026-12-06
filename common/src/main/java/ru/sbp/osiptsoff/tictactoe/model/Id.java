package ru.sbp.osiptsoff.tictactoe.model;

import lombok.EqualsAndHashCode;
import lombok.RequiredArgsConstructor;
import lombok.ToString;

/**
 * Id. Guaranteed to be HashMap-compatible.
 */
@RequiredArgsConstructor
@EqualsAndHashCode
@ToString
public class Id {
    private final String id;
}
