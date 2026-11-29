package com.example.game02.duel.rule;

import com.example.game02.card.model.MonsterCard;
import com.example.game02.duel.exception.InvalidDuelActionException;
import com.example.game02.duel.model.BattlePosition;
import com.example.game02.duel.model.DuelPlayer;
import com.example.game02.duel.model.DuelState;
import com.example.game02.duel.model.Phase;
import com.example.game02.duel.model.PlayerSide;
import org.springframework.stereotype.Component;

@Component
public class SummonRule {

  public void summon(
      DuelState state,
      PlayerSide side,
      int handIndex,
      int monsterZoneIndex,
      BattlePosition position) {
    validateCanSummon(state, side);

    DuelPlayer player = state.getPlayer(side);
    MonsterCard monsterCard = player.summonFromHand(handIndex, monsterZoneIndex, position);

    state.addLog(
        side.getDisplayName()
            + "は"
            + monsterCard.getName()
            + "を"
            + position.getDisplayName()
            + "で召喚した");
  }

  private void validateCanSummon(DuelState state, PlayerSide side) {
    if (state.isFinished()) {
      throw new InvalidDuelActionException("デュエルは終了しています");
    }

    if (state.getTurnPlayer() != side) {
      throw new InvalidDuelActionException(side.getDisplayName() + "のターンではありません");
    }

    if (state.getPhase() != Phase.MAIN) {
      throw new InvalidDuelActionException("メインフェイズではありません");
    }

    if (state.getPlayer(side).isNormalSummonedThisTurn()) {
      throw new InvalidDuelActionException(side.getDisplayName() + "はこのターンすでに通常召喚しています");
    }
  }
}
