package de.tabit.test.alexandria.engine.impl;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class PlayerTest {

    @Test
    void startsOffTheBoard() {
        Player player = new Player(1);

        assertThat(player.position()).isEqualTo(GameConfig.START_POSITION);
        assertThat(player.describePosition()).isEqualTo("the start");
    }

    @Test
    void movesForward() {
        Player player = new Player(1);

        player.moveForwardBy(4);
        player.moveForwardBy(2);

        assertThat(player.position()).isEqualTo(6);
        assertThat(player.describePosition()).isEqualTo("field 6");
    }

    @Test
    void backwardMovementClampsAtTheStart() {
        Player player = new Player(1);
        player.moveForwardBy(1);

        player.moveBackwardBy(2);

        assertThat(player.position()).isEqualTo(GameConfig.START_POSITION);
    }

    @Test
    void holdsAtMostOneJoker() {
        Player player = new Player(1);

        assertThat(player.grantJoker()).isTrue();
        assertThat(player.grantJoker()).isFalse();
        assertThat(player.holdsJoker()).isTrue();
    }

    @Test
    void jokerIsConsumedOnUse() {
        Player player = new Player(1);
        player.grantJoker();

        assertThat(player.useJoker()).isTrue();
        assertThat(player.holdsJoker()).isFalse();
        assertThat(player.useJoker()).isFalse();
    }

    @Test
    void skipMarkIsConsumedExactlyOnce() {
        Player player = new Player(1);
        player.markSkipNextRound();

        assertThat(player.skipsNextRound()).isTrue();
        assertThat(player.consumeSkipIfMarked()).isTrue();
        assertThat(player.skipsNextRound()).isFalse();
        assertThat(player.consumeSkipIfMarked()).isFalse();
    }

    @Test
    void isNamedAfterItsNumber() {
        assertThat(new Player(3).name()).isEqualTo("Player 3");
    }
}
