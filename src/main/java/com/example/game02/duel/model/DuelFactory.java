package com.example.game02.duel.model;

import com.example.game02.card.model.Card;

import java.util.List;

public final class DuelFactory {
    private DuelFactory() {}

    public static DuelState start(List<Card> playerDeckCards, List<Card> cpuDeckCards) {
        DuelPlayer player = new DuelPlayer(playerDeckCards);
        DuelPlayer cpu = new DuelPlayer(cpuDeckCards);

        player.shuffleDeck();
        cpu.shuffleDeck();

        DuelState duelState = new DuelState(player, cpu);
        duelState.start(DuelRules.FIRST_TURN_PLAYER);

        drawInitialHand(duelState, PlayerSide.PLAYER);
        drawInitialHand(duelState, PlayerSide.CPU);

        duelState.startMainPhase();

        return duelState;
    }

    private static void drawInitialHand(DuelState duelState, PlayerSide side) {
        for (int i = 0; i < DuelRules.INITIAL_HAND_SIZE; i++) {
            duelState.draw(side);
        }

        duelState.addLog(
                side.getDisplayName() + "は初期手札を" + DuelRules.INITIAL_HAND_SIZE + "枚引いた");
    }
}
