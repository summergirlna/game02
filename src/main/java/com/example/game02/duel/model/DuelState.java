package com.example.game02.duel.model;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

/// デュエルの状態定義
@Getter
public class DuelState {

  private final DuelPlayer player;
  private final DuelPlayer cpu;

  @Setter private PlayerSide turnPlayer;

  @Setter private Phase phase;

  @Setter private PlayerSide winner;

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

  /// ゲーム終了かどうか
  ///
  /// @return 終了していればtrue
  public boolean isFinished() {
    return winner != null;
  }

  /// ログを追加する
  public void addLog(String message) {
    logs.add(message);
  }
}
