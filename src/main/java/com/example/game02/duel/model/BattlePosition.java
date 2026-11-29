package com.example.game02.duel.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/// 戦闘時の表示
@RequiredArgsConstructor
@Getter
public enum BattlePosition {
  ATTACK("攻撃表示"),
  DEFENSE("守備表示");

  private final String displayName;
}
