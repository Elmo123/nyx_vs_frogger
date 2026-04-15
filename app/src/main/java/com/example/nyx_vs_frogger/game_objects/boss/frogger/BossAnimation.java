package com.example.nyx_vs_frogger.game_objects.boss.frogger;

import com.example.nyx_vs_frogger.game_engine.objects.ObjectAction;
import com.example.nyx_vs_frogger.game_engine.objects.ObjectAnimation;

import java.util.Map;

public class BossAnimation {

    private final BossFrogger boss;
    private final BossState state;
    private final BossMovement movement;

    private final Map<ObjectAction, ObjectAnimation> animRight;
    private final Map<ObjectAction, ObjectAnimation> animLeft;

    public BossAnimation(BossFrogger boss,
                         BossState state,
                         BossMovement movement,
                         Map<ObjectAction, ObjectAnimation> animRight,
                         Map<ObjectAction, ObjectAnimation> animLeft) {

        this.boss = boss;
        this.state = state;
        this.movement = movement;
        this.animRight = animRight;
        this.animLeft = animLeft;
    }

    public void updateAction() {
        if (state.isActionLocked) {

            ObjectAnimation anim = state.facingRight
                    ? animRight.get(state.currentAction)
                    : animLeft.get(state.currentAction);

            if (anim.isFinished) {
                state.isActionLocked = false;
                state.currentAction = ObjectAction.IDLE;
            }
        }
    }

    public void updateAnimation() {

        ObjectAnimation anim = state.facingRight
                ? animRight.get(state.currentAction)
                : animLeft.get(state.currentAction);

        boss.sprite = anim.GetFrame();
    }
}
