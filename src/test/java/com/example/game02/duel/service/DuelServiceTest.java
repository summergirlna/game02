package com.example.game02.duel.service;

import com.example.game02.card.repository.CardRepository;
import com.example.game02.duel.model.DuelState;
import com.example.game02.duel.model.Phase;
import com.example.game02.duel.model.PlayerSide;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

class DuelServiceTest {

    private final CardRepository cardRepository = new CardRepository();
    private final DuelService duelService = new DuelService(cardRepository);

    @Test
    void startDuel_createsInitialDuelState() {
        DuelState duelState = duelService.startDuel();

        assertThat(duelState.getPlayer()).isNotNull();
        assertThat(duelState.getCpu()).isNotNull();
        assertThat(duelState.getTurnPlayer()).isEqualTo(PlayerSide.PLAYER);
        assertThat(duelState.getPhase()).isEqualTo(Phase.MAIN);
        assertThat(duelState.getWinner()).isNull();

    }

    @Test
    void startDuel_drawsInitialHands() {
        DuelState duelState = duelService.startDuel();

        assertThat(duelState.getPlayer().getHand().size()).isEqualTo(5);
        assertThat(duelState.getCpu().getHand().size()).isEqualTo(5);
    }

    @Test
    void startDuel_reducesDeckSizeByInitialHandSize() {
        DuelState duelState = duelService.startDuel();

        assertThat(duelState.getPlayer().getDeck().size()).isEqualTo(35);
        assertThat(duelState.getCpu().getDeck().size()).isEqualTo(35);
    }

    @Test
    void startDuel_addsLogs() {
        DuelState duelState = duelService.startDuel();

        assertThat(duelState.getLogs()).isNotEmpty();
    }
}