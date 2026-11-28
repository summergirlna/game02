package com.example.game02.duel.service;

import com.example.game02.card.model.Card;
import com.example.game02.card.repository.CardRepository;
import com.example.game02.duel.model.DuelPlayer;
import com.example.game02.duel.model.DuelState;
import com.example.game02.duel.model.Phase;
import com.example.game02.duel.model.PlayerSide;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DuelService {

    private static final int INITIAL_HAND_SIZE = 5;

    private final CardRepository cardRepository;

    public DuelState startDuel() {
        List<Card> playerDeckCards = cardRepository.createStarterDeck();
        List<Card> cpuDeckCards = cardRepository.createStarterDeck();

        DuelPlayer player = new DuelPlayer(playerDeckCards);
        DuelPlayer cpu = new DuelPlayer(cpuDeckCards);

        player.getDeck().shuffle();
        cpu.getDeck().shuffle();

        DuelState duelState = new DuelState(player, cpu);
        duelState.setTurnPlayer(PlayerSide.PLAYER);
        duelState.setPhase(Phase.DRAW);
        duelState.addLog("デュエル開始");

        drawInitialHand(duelState, PlayerSide.PLAYER);
        drawInitialHand(duelState, PlayerSide.CPU);

        duelState.setPhase(Phase.MAIN);
        duelState.addLog("プレイヤーのターン");

        return duelState;
    }

    private void drawInitialHand(DuelState duelState, PlayerSide side) {
        DuelPlayer player = getPlayer(duelState, side);

        for (int i = 0; i < INITIAL_HAND_SIZE; i++) {
            draw(duelState, side);
        }

        duelState.addLog(displayName(side) + "は初期手札を" + INITIAL_HAND_SIZE + "枚引いた");
    }

    public void draw(DuelState duelState, PlayerSide side) {
        DuelPlayer player = getPlayer(duelState, side);

        if (!player.canDraw()) {
            PlayerSide winner = opponentOf(side);
            duelState.setWinner(winner);
            duelState.addLog(displayName(side) + "はデッキからカードを引くことができない");
            duelState.addLog(displayName(winner) + "の勝利");
            return;
        }

        Card drawnCard = player.draw();
        duelState.addLog(displayName(side) + "はカードを1枚ドローした: " + drawnCard.getName());
    }

    private DuelPlayer getPlayer(DuelState duelState, PlayerSide side) {
        return side == PlayerSide.PLAYER ? duelState.getPlayer() : duelState.getCpu();
    }

    private PlayerSide opponentOf(PlayerSide side) {
        return side == PlayerSide.PLAYER ? PlayerSide.CPU : PlayerSide.PLAYER;
    }

    private String displayName(PlayerSide side) {
        return side == PlayerSide.PLAYER ? "プレイヤー" : "CPU";
    }
}
