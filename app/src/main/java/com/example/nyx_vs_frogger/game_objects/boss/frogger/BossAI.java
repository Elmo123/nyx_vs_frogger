package com.example.nyx_vs_frogger.game_objects.boss.frogger;

import com.example.nyx_vs_frogger.game_objects.player.Player;

public class BossAI {

    private final BossFrogger boss;
    private final BossState state;
    private final BossMovement movement;

    public BossAI(BossFrogger boss, BossState state, BossMovement movement) {
        this.boss = boss;
        this.state = state;
        this.movement = movement;
    }

    public void update(Player player) {
/*
        long now = System.currentTimeMillis();

        // Face the player
        state.facingRight = player.x > boss.x;

        if (state.isActionLocked)
            return;

        // Tongue attack if player is close
        if (Math.abs(player.x - boss.x) < 200 &&
                now > state.tongueCooldownEnd) {

            boss.triggerTongueAttack();
            return;
        }

        // Jump if player is far
        if (Math.abs(player.x - boss.x) > 300 &&
                now > state.jumpCooldownEnd) {

            boss.triggerJump();
            return;
        }

        // Otherwise idle
        state.currentAction = ObjectAction.IDLE;
    */
    }
}
