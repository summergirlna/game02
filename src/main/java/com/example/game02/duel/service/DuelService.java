package com.example.game02.duel.service;

import com.example.game02.card.repository.CardRepository;
import com.example.game02.duel.model.*;
import com.example.game02.duel.rule.BattleRule;
import com.example.game02.duel.rule.DuelSetupRule;
import com.example.game02.duel.rule.SummonRule;
import com.example.game02.duel.rule.TurnRule;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DuelService {

  private final CardRepository cardRepository;
  private final DuelSetupRule duelSetupRule;
  private final SummonRule summonRule;
  private final TurnRule turnRule;
  private final BattleRule battleRule;

  public DuelState startDuel() {
    return duelSetupRule.setup(
        cardRepository.createStarterDeck(), cardRepository.createStarterDeck());
  }

  public void summon(
      DuelState duelState,
      PlayerSide side,
      int handIndex,
      int monsterZoneIndex,
      BattlePosition position) {
    summonRule.summon(duelState, side, handIndex, monsterZoneIndex, position);
  }

  public void endTurn(DuelState duelState, PlayerSide side) {
    turnRule.endTurn(duelState, side);
  }

  public void attackDirectly(DuelState duelState, PlayerSide side, int attackerZoneIndex) {
    battleRule.attackDirectly(duelState, side, attackerZoneIndex);
  }
}
