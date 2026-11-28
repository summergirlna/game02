package com.example.game02.duel.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/// プレイヤー
@RequiredArgsConstructor
@Getter
public enum PlayerSide {
  PLAYER("プレイヤー"),
  CPU("CPU");

  private final String displayName;

  public PlayerSide opponent() {
    return this == PLAYER ? CPU : PLAYER;
  }
}
