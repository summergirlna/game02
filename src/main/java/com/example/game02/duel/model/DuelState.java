package com.example.game02.duel.model;

import com.example.game02.card.model.Card;
import com.example.game02.card.model.MonsterCard;
import com.example.game02.duel.exception.InvalidDuelActionException;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

/// デュエルの状態定義
@Getter
@Setter
public class DuelState {

  private final DuelPlayer player;
  private final DuelPlayer cpu;
  private PlayerSide turnPlayer;
  private Phase phase;
  private PlayerSide winner;
  private final List<String> logs;

  public DuelState(DuelPlayer player, DuelPlayer cpu) {
    this.player = player;
    this.cpu = cpu;
    this.turnPlayer = PlayerSide.PLAYER;
    this.phase = Phase.DRAW;
    this.winner = null;
    this.logs = new ArrayList<>();
  }

  public DuelPlayer getPlayer(PlayerSide side) {
    return side == PlayerSide.PLAYER ? player : cpu;
  }

  public DuelPlayer getOpponent(PlayerSide side) {
    return getPlayer(side.opponent());
  }

  public void start(PlayerSide firstTurnPlayer) {
    this.turnPlayer = firstTurnPlayer;
    this.phase = Phase.DRAW;
    this.winner = null;
    addLog("デュエル開始");
  }

  public void draw(PlayerSide side) {
    DuelPlayer duelPlayer = getPlayer(side);

    if (!duelPlayer.canDraw()) {
      PlayerSide winnerSide = side.opponent();
      this.winner = winnerSide;
      addLog(side.getDisplayName() + "はデッキからカードを引けない");
      addLog(winnerSide.getDisplayName() + "の勝利");
      return;
    }

    Card drawnCard = duelPlayer.draw();

    if (side == PlayerSide.PLAYER) {
      addLog(side.getDisplayName() + "はカードを1枚ドローした: " + drawnCard.getName());
    } else {
      addLog(side.getDisplayName() + "はカードを1枚ドローした");
    }
  }

  public void startMainPhase() {
    this.phase = Phase.MAIN;
    addLog(turnPlayer.getDisplayName() + "のターン");
  }

  /// ゲーム終了かどうか
  ///
  /// @return 終了していればtrue
  public boolean isFinished() {
    return winner != null;
  }

  /// 今のプレイヤーターンは誰か
  public DuelPlayer getCurrentPlayer() {
    return turnPlayer == PlayerSide.PLAYER ? player : cpu;
  }

  /// 今のプレイヤーターンの相手は誰か
  public DuelPlayer getOpponentPlayer() {
    return turnPlayer == PlayerSide.PLAYER ? cpu : player;
  }

  /// ログを追加する
  public void addLog(String message) {
    logs.add(message);
  }

  public void summon(
      PlayerSide side, int handIndex, int monsterZoneIndex, BattlePosition position) {
    validateCanAct(side);
    validateMainPhase();

    DuelPlayer duelPlayer = getPlayer(side);

    if (duelPlayer.isNormalSummonedThisTurn()) {
      throw new InvalidDuelActionException(side.getDisplayName() + "はこのターンすでに通常召喚しています。");
    }

    MonsterCard monsterCard = duelPlayer.summonFromHand(handIndex, monsterZoneIndex, position);

    addLog(
        side.getDisplayName()
            + "は"
            + monsterCard.getName()
            + "を"
            + position.getDisplayName()
            + "で召喚した");
  }

  public void endTurn(PlayerSide side) {
    validateCanAct(side);

    DuelPlayer currentPlayer = getPlayer(side);
    currentPlayer.resetTurnFlags();

    PlayerSide nextTurnPlayer = side.opponent();
    this.turnPlayer = nextTurnPlayer;
    this.phase = Phase.DRAW;

    DuelPlayer nextPlayer = getPlayer(nextTurnPlayer);
    nextPlayer.resetTurnFlags();

    addLog(side.getDisplayName() + "はターンを終了した");
    addLog(nextTurnPlayer.getDisplayName() + "のターン");

    draw(nextTurnPlayer);

    if (!isFinished()) {
      this.phase = Phase.MAIN;
    }
  }

  private void validateCanAct(PlayerSide side) {
    if (isFinished()) {
      throw new InvalidDuelActionException("デュエルは終了しています");
    }

    if (turnPlayer != side) {
      throw new InvalidDuelActionException(side.getDisplayName() + "のターンではありません");
    }
  }

  private void validateMainPhase() {
    if (phase != Phase.MAIN) {
      throw new InvalidDuelActionException("メインフェイズではありません。");
    }
  }
}
