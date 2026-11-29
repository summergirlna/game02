package com.example.game02.duel.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.game02.card.repository.CardRepository;
import com.example.game02.duel.exception.InvalidDuelActionException;
import com.example.game02.duel.model.BattlePosition;
import com.example.game02.duel.model.DuelState;
import com.example.game02.duel.model.Phase;
import com.example.game02.duel.model.PlayerSide;
import com.example.game02.duel.rule.*;
import org.junit.jupiter.api.Test;

class DuelServiceTest {

  private final CardRepository cardRepository = new CardRepository();
  private final DrawRule drawRule = new DrawRule();
  private final DuelSetupRule duelSetupRule = new DuelSetupRule(drawRule);
  private final SummonRule summonRule = new SummonRule();
  private final TurnRule turnRule = new TurnRule(drawRule);
  private final BattleRule battleRule = new BattleRule();
  private final DuelService duelService =
      new DuelService(cardRepository, duelSetupRule, summonRule, turnRule, battleRule);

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

  @Test
  void summon_summonsMonsterFromHand() {
    DuelState duelState = duelService.startDuel();

    int beforeHandSize = duelState.getPlayer().getHand().size();

    duelService.summon(duelState, PlayerSide.PLAYER, 0, 0, BattlePosition.ATTACK);

    assertThat(duelState.getPlayer().getHand().size()).isEqualTo(beforeHandSize - 1);
    assertThat(duelState.getPlayer().getMonsterZone().get(0)).isNotNull();
    assertThat(duelState.getPlayer().isNormalSummonedThisTurn()).isTrue();
  }

  @Test
  void summon_cannotSummonTwiceInSameTurn() {
    DuelState duelState = duelService.startDuel();

    duelService.summon(duelState, PlayerSide.PLAYER, 0, 0, BattlePosition.ATTACK);

    assertThatThrownBy(
            () -> duelService.summon(duelState, PlayerSide.PLAYER, 0, 1, BattlePosition.ATTACK))
        .isInstanceOf(InvalidDuelActionException.class);
  }

  @Test
  void summon_cpuCannotSummonInPlayerTurn() {
    DuelState duelState = duelService.startDuel();

    assertThatThrownBy(
            () -> duelService.summon(duelState, PlayerSide.CPU, 0, 0, BattlePosition.ATTACK))
        .isInstanceOf(InvalidDuelActionException.class);
  }

  @Test
  void endTurn_switchesTurnPlayer() {
    DuelState duelState = duelService.startDuel();

    duelService.endTurn(duelState, PlayerSide.PLAYER);

    assertThat(duelState.getTurnPlayer()).isEqualTo(PlayerSide.CPU);
    assertThat(duelState.getPhase()).isEqualTo(Phase.MAIN);
  }

  @Test
  void endTurn_nextPlayerDrawsOneCard() {
    DuelState duelState = duelService.startDuel();

    int cpuHandSize = duelState.getCpu().getHand().size();
    int cpuDeckSize = duelState.getCpu().getDeck().size();

    duelService.endTurn(duelState, PlayerSide.PLAYER);

    assertThat(duelState.getCpu().getHand().size()).isEqualTo(cpuHandSize + 1);
    assertThat(duelState.getCpu().getDeck().size()).isEqualTo(cpuDeckSize - 1);
  }

  @Test
  void endTurn_resetsTurnFlags() {
    DuelState duelState = duelService.startDuel();

    duelService.summon(duelState, PlayerSide.PLAYER, 0, 0, BattlePosition.ATTACK);
    assertThat(duelState.getPlayer().isNormalSummonedThisTurn()).isTrue();

    duelService.endTurn(duelState, PlayerSide.PLAYER);

    assertThat(duelState.getPlayer().isNormalSummonedThisTurn()).isFalse();
  }

  @Test
  void endTurn_notTurnPlayerCannotEndTurn() {
    DuelState duelState = duelService.startDuel();

    assertThatThrownBy(() -> duelService.endTurn(duelState, PlayerSide.CPU))
        .isInstanceOf(InvalidDuelActionException.class);
  }

  @Test
  void attackDirectly_damagesOpponentLifePoint() {
    DuelState duelState = duelService.startDuel();

    duelService.summon(duelState, PlayerSide.PLAYER, 0, 0, BattlePosition.ATTACK);
    duelState.setPhase(Phase.BATTLE);

    int beforeLifePoint = duelState.getCpu().getLifePoint().value();
    int attack = duelState.getPlayer().getMonsterZone().get(0).getCard().getAttack().value();

    duelService.attackDirectly(duelState, PlayerSide.PLAYER, 0);

    assertThat(duelState.getCpu().getLifePoint().value()).isEqualTo(beforeLifePoint - attack);
  }

  @Test
  void attackDirectly_marksMonsterAsAttacked() {
    DuelState duelState = duelService.startDuel();

    duelService.summon(duelState, PlayerSide.PLAYER, 0, 0, BattlePosition.ATTACK);
    duelState.setPhase(Phase.BATTLE);

    duelService.attackDirectly(duelState, PlayerSide.PLAYER, 0);

    assertThat(duelState.getPlayer().getMonsterZone().get(0).isAttackedThisTurn()).isTrue();
  }

  @Test
  void attackDirectly_cannotAttackTwiceWithSameMonster() {
    DuelState duelState = duelService.startDuel();

    duelService.summon(duelState, PlayerSide.PLAYER, 0, 0, BattlePosition.ATTACK);
    duelState.setPhase(Phase.BATTLE);

    duelService.attackDirectly(duelState, PlayerSide.PLAYER, 0);

    assertThatThrownBy(() -> duelService.attackDirectly(duelState, PlayerSide.PLAYER, 0))
            .isInstanceOf(InvalidDuelActionException.class);
  }

  @Test
  void attackDirectly_defensePositionMonsterCannotAttack() {
    DuelState duelState = duelService.startDuel();

    duelService.summon(duelState, PlayerSide.PLAYER, 0, 0, BattlePosition.DEFENSE);
    duelState.setPhase(Phase.BATTLE);

    assertThatThrownBy(() -> duelService.attackDirectly(duelState, PlayerSide.PLAYER, 0))
            .isInstanceOf(InvalidDuelActionException.class);
  }

  @Test
  void attackDirectly_cannotAttackOutsideBattlePhase() {
    DuelState duelState = duelService.startDuel();

    duelService.summon(duelState, PlayerSide.PLAYER, 0, 0, BattlePosition.ATTACK);

    assertThatThrownBy(() -> duelService.attackDirectly(duelState, PlayerSide.PLAYER, 0))
            .isInstanceOf(InvalidDuelActionException.class);
  }

  @Test
  void attackDirectly_cannotDirectAttackWhenOpponentHasMonster() {
    DuelState duelState = duelService.startDuel();

    duelService.summon(duelState, PlayerSide.PLAYER, 0, 0, BattlePosition.ATTACK);
    duelService.endTurn(duelState, PlayerSide.PLAYER);
    duelService.summon(duelState, PlayerSide.CPU, 0, 0, BattlePosition.ATTACK);
    duelService.endTurn(duelState, PlayerSide.CPU);

    duelState.setPhase(Phase.BATTLE);

    assertThatThrownBy(() -> duelService.attackDirectly(duelState, PlayerSide.PLAYER, 0))
            .isInstanceOf(InvalidDuelActionException.class);
  }
}
