package com.example.game02.duel.rule;

import com.example.game02.duel.exception.InvalidDuelActionException;
import com.example.game02.duel.model.DuelPlayer;
import com.example.game02.duel.model.DuelState;
import com.example.game02.duel.model.Phase;
import com.example.game02.duel.model.PlayerSide;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TurnRule {

  private final DrawRule drawRule;

  public void endTurn(DuelState state, PlayerSide side) {
    validateCanEndTurn(state, side);

    DuelPlayer currentPlayer = state.getPlayer(side);
    currentPlayer.resetTurnFlags();

    PlayerSide nextSide = side.opponent();
    DuelPlayer nextPlayer = state.getPlayer(nextSide);
    nextPlayer.resetTurnFlags();

    state.setTurnPlayer(nextSide);
    state.setPhase(Phase.DRAW);

    state.addLog(side.getDisplayName() + "はターンを終了した");
    state.addLog(nextSide.getDisplayName() + "のターン");

    drawRule.draw(state, nextSide);

    if (!state.isFinished()) {
      state.setPhase(Phase.MAIN);
    }
  }

  private void validateCanEndTurn(DuelState state, PlayerSide side) {
    if (state.isFinished()) {
      throw new InvalidDuelActionException("デュエルは終了しています");
    }

    if (state.getTurnPlayer() != side) {
      throw new InvalidDuelActionException(side.getDisplayName() + "のターンではありません");
    }
  }
}
