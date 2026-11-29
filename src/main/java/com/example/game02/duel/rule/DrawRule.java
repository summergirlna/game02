package com.example.game02.duel.rule;

import com.example.game02.card.model.Card;
import com.example.game02.duel.model.DuelPlayer;
import com.example.game02.duel.model.DuelRules;
import com.example.game02.duel.model.DuelState;
import com.example.game02.duel.model.PlayerSide;
import org.springframework.stereotype.Component;

@Component
public class DrawRule {

  public void draw(DuelState state, PlayerSide side) {
    DuelPlayer duelPlayer = state.getPlayer(side);

    if (!duelPlayer.canDraw()) {
      PlayerSide winner = side.opponent();
      state.setWinner(winner);
      state.addLog(side.getDisplayName() + "はデッキからカードを引けない");
      state.addLog(winner.getDisplayName() + "の勝利");
      return;
    }

    Card card = duelPlayer.draw();

    if (side == PlayerSide.PLAYER) {
      state.addLog(side.getDisplayName() + "はカードを1枚ドローした: " + card.getName());
    } else {
      state.addLog(side.getDisplayName() + "はカードを1枚ドローした");
    }
  }

  public void drawInitialHand(DuelState state, PlayerSide side) {
    for (int i = 0; i < DuelRules.INITIAL_HAND_SIZE; i++) {
      draw(state, side);
    }

    state.addLog(side.getDisplayName() + "は初期手札を" + DuelRules.INITIAL_HAND_SIZE + "枚引いた");
  }
}
