package com.example.nyx_vs_frogger.game_objects.player;

import com.example.nyx_vs_frogger.game_engine.objects.ObjectAction;
import com.example.nyx_vs_frogger.game_engine.objects.ObjectAnimation;

import java.util.Map;

public class PlayerCombat {

    private final PlayerState state;
    private final Map<ObjectAction, ObjectAnimation> animRight;
    private final Map<ObjectAction, ObjectAnimation> animLeft;

    public PlayerCombat(PlayerState state,
                        Map<ObjectAction, ObjectAnimation> animRight,
                        Map<ObjectAction, ObjectAnimation> animLeft) {

        this.state = state;
        this.animRight = animRight;
        this.animLeft = animLeft;
    }

    public void triggerAttack() {

        if (state.isActionLocked) {

            if (state.bufferedAction == null) {
                if (state.lockedAction == ObjectAction.ATTACK)
                    state.bufferedAction = ObjectAction.ATTACK2;
                else
                    state.bufferedAction = ObjectAction.ATTACK;
            }

            return;
        }

        state.lockedAction = ObjectAction.ATTACK;
        state.isActionLocked = true;

        animRight.get(ObjectAction.ATTACK).reset();
        animLeft.get(ObjectAction.ATTACK).reset();
    }

    public void triggerDash() {

        if (state.isActionLocked) {
            if (state.bufferedAction == null)
                state.bufferedAction = ObjectAction.DASH;
            return;
        }

        state.lockedAction = ObjectAction.DASH;
        state.isActionLocked = true;

        animRight.get(ObjectAction.DASH).reset();
        animLeft.get(ObjectAction.DASH).reset();
    }
}