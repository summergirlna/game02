package com.example.game02.duel.service;

import com.example.game02.card.repository.CardRepository;
import com.example.game02.duel.model.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DuelService {

  private final CardRepository cardRepository;

  public DuelState startDuel() {
    return DuelFactory.start(
        cardRepository.createStarterDeck(), cardRepository.createStarterDeck());
  }

  public void summon(
      DuelState duelState,
      PlayerSide side,
      int handIndex,
      int monsterZoneIndex,
      BattlePosition position) {
    duelState.summon(side, handIndex, monsterZoneIndex, position);
  }

  public void endTurn(DuelState duelState, PlayerSide side) {
    duelState.endTurn(side);
  }
}
