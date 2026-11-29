package com.example.game02.duel.rule;

import com.example.game02.duel.exception.InvalidDuelActionException;
import com.example.game02.duel.model.*;
import org.springframework.stereotype.Component;

@Component
public class BattleRule {

    public void attackDirectly(DuelState state, PlayerSide side, int attackerZoneIndex) {
        validateCanAttackDirectly(state, side, attackerZoneIndex);

        DuelPlayer attackerPlayer = state.getPlayer(side);
        DuelPlayer defenderPlayer = state.getOpponent(side);
        FieldMonster attacker = attackerPlayer.getMonsterZone().get(attackerZoneIndex);

        int damage = attacker.getCard().getAttack().value();

        defenderPlayer.damage(damage);
        attacker.setAttackedThisTurn(true);

        state.addLog(
                side.getDisplayName()
                        + "の"
                        + attacker.getCard().getName()
                        + "が直接攻撃し、"
                        + side.opponent().getDisplayName()
                        + "に"
                        + damage
                        + "ダメージを与えた");

        if (defenderPlayer.isDefeated()) {
            state.setWinner(side);
            state.addLog(side.getDisplayName() + "の勝利");
        }
    }

    private void validateCanAttackDirectly(DuelState state, PlayerSide side, int attackerZoneIndex) {
        if (state.isFinished()) {
            throw new InvalidDuelActionException("デュエルは終了しています");
        }

        if (state.getTurnPlayer() != side) {
            throw new InvalidDuelActionException(side.getDisplayName() + "のターンではありません");
        }

        if (state.getPhase() != Phase.BATTLE) {
            throw new InvalidDuelActionException("バトルフェイズではありません");
        }

        FieldMonster attacker = state.getPlayer().getMonsterZone().get(attackerZoneIndex);

        if (attacker == null) {
            throw new InvalidDuelActionException("攻撃するモンスターが存在しません");
        }

        if (attacker.getPosition() != BattlePosition.ATTACK) {
            throw new InvalidDuelActionException("攻撃表示のモンスターしか攻撃できません");
        }

        if (attacker.isAttackedThisTurn()) {
            throw new InvalidDuelActionException("このモンスターはすでに攻撃しています");
        }

        if (!state.getOpponent(side).getMonsterZone().isEmpty()) {
            throw new InvalidDuelActionException("相手フィールドにモンスターがいるため直接攻撃できません");
        }
    }

}
