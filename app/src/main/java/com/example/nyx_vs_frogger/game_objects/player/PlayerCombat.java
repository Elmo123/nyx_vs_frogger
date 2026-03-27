package com.example.nyx_vs_frogger.game_objects.player;

import com.example.nyx_vs_frogger.game_engine.objects.ObjectAction;
import com.example.nyx_vs_frogger.game_engine.objects.ObjectAnimation;

import java.util.Map;

public class PlayerCombat {

    private final PlayerState state;
    private final Map<ObjectAction, ObjectAnimation> animRight;
    private final Map<ObjectAction, ObjectAnimation> animLeft;
    private static final long ATTACK_COOLDOWN = 1000; // ms
    private static final long DASH_COOLDOWN = 2000;   // ms

    public PlayerCombat(PlayerState state,
                        Map<ObjectAction, ObjectAnimation> animRight,
                        Map<ObjectAction, ObjectAnimation> animLeft) {

        this.state = state;
        this.animRight = animRight;
        this.animLeft = animLeft;
    }

    public void triggerAttack() {

        long now = System.currentTimeMillis();

        if (state.isActionLocked) {

            if (state.bufferedAction == null) {
                if (state.lockedAction == ObjectAction.ATTACK)
                    state.bufferedAction = ObjectAction.ATTACK2;
                else if (now >= state.attackCooldownEnd){
                    state.bufferedAction = ObjectAction.ATTACK;
                }
            }

            return;
        }

        // Cooldown check
        if (now < state.attackCooldownEnd)
            return;

        // Start attack
        state.lockedAction = ObjectAction.ATTACK;
        state.isActionLocked = true;

        // Set cooldown
        state.attackCooldownEnd = now + ATTACK_COOLDOWN;

        animRight.get(ObjectAction.ATTACK).reset();
        animLeft.get(ObjectAction.ATTACK).reset();
    }

    public void triggerDash() {

        long now = System.currentTimeMillis();

        if (now < state.dashCooldownEnd)
            return;

        if (state.isActionLocked) {
            if (state.bufferedAction == null)
                state.bufferedAction = ObjectAction.DASH;
            return;
        }

        state.lockedAction = ObjectAction.DASH;
        state.isActionLocked = true;

        state.dashCooldownEnd = now + DASH_COOLDOWN;

        animRight.get(ObjectAction.DASH).reset();
        animLeft.get(ObjectAction.DASH).reset();
    }
}