package com.example.game02.duel.rule;

import com.example.game02.card.model.Card;
import com.example.game02.duel.model.*;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DuelSetupRule {

  private final DrawRule drawRule;

  public DuelState setup(List<Card> playerDeckCards, List<Card> cpuDeckCards) {
    DuelPlayer player = new DuelPlayer(playerDeckCards);
    DuelPlayer cpu = new DuelPlayer(cpuDeckCards);

    player.shuffleDeck();
    cpu.shuffleDeck();

    DuelState state = new DuelState(player, cpu);
    state.setTurnPlayer(DuelRules.FIRST_TURN_PLAYER);
    state.setPhase(Phase.DRAW);
    state.setWinner(null);
    state.addLog("デュエル開始");

    drawRule.drawInitialHand(state, PlayerSide.PLAYER);
    drawRule.drawInitialHand(state, PlayerSide.CPU);

    state.setPhase(Phase.MAIN);
    state.addLog(state.getTurnPlayer().getDisplayName() + "のターン");

    return state;
  }
}
