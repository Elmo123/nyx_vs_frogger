package com.example.nyx_vs_frogger.game_objects.player;

import com.example.nyx_vs_frogger.game_engine.objects.ObjectAction;
import com.example.nyx_vs_frogger.game_engine.objects.ObjectAnimation;

import java.util.Map;

public class PlayerAnimation {

    private final Player player;
    private final PlayerState state;
    private final PlayerMovement movement;

    private final Map<ObjectAction, ObjectAnimation> animRight;
    private final Map<ObjectAction, ObjectAnimation> animLeft;

    public PlayerAnimation(Player player,
                           PlayerState state,
                           PlayerMovement movement,
                           Map<ObjectAction, ObjectAnimation> animRight,
                           Map<ObjectAction, ObjectAnimation> animLeft) {

        this.player = player;
        this.state = state;
        this.movement = movement;
        this.animRight = animRight;
        this.animLeft = animLeft;
    }

    public void updateAction() {

        // Check for DASH cancel
        ObjectAnimation anim = state.facingRight
                ? animRight.get(state.lockedAction)
                : animLeft.get(state.lockedAction);

        if (state.lockedAction == ObjectAction.ATTACK2 &&
                state.bufferedAction == ObjectAction.DASH &&
                canCancel(state.lockedAction, anim.currentFrame)) {

            // Apply buffered direction immediately on cancel
            if (state.bufferedFacingRight != null) {
                state.facingRight = state.bufferedFacingRight;
                state.bufferedFacingRight = null;
            }

            // Perform cancel
            state.lockedAction = ObjectAction.DASH;
            state.bufferedAction = null;

            animRight.get(ObjectAction.DASH).reset();
            animLeft.get(ObjectAction.DASH).reset();

            return;
        }

        if (state.isActionLocked) {

            state.currentAction = state.lockedAction;

            if (anim.isFinished) {

                state.isActionLocked = false;

                // Apply buffered direction
                if (state.bufferedFacingRight != null) {
                    state.facingRight = state.bufferedFacingRight;
                    state.bufferedFacingRight = null;
                }

                if (state.bufferedAction != null) {
                    state.lockedAction = state.bufferedAction;
                    state.bufferedAction = null;
                    state.isActionLocked = true;

                    animRight.get(state.lockedAction).reset();
                    animLeft.get(state.lockedAction).reset();
                } else {
                    state.lockedAction = null;
                }
            }

            return;
        }

        if (!state.isGrounded && movement.speedY > 0)
            state.currentAction = ObjectAction.FALL;
        else if (Math.abs(movement.speedX) > 0.1f)
            state.currentAction = ObjectAction.RUN;
        else
            state.currentAction = ObjectAction.IDLE;
    }

    public void updateAnimation() {

        ObjectAnimation anim = state.facingRight
                ? animRight.get(state.currentAction)
                : animLeft.get(state.currentAction);

        int frame = anim.currentFrame;
        float move = 10f;

        if (state.currentAction == ObjectAction.ATTACK) {
            if (frame == 1)
                player.x += state.facingRight ? move : -move;
        }

        if (state.currentAction == ObjectAction.ATTACK2) {
            if (frame == 2 || frame == 3 || frame == 4)
                player.x += state.facingRight ? move * 2 : -move * 2;
        }

        if (state.currentAction == ObjectAction.DASH) {
            player.x += state.facingRight ? move : -move;
        }

        player.sprite = anim.GetFrame();
    }

    private boolean canCancel(ObjectAction action, int frame) {

        // ATTACK2 cancel window: frames 4, 5, 6
        if (action == ObjectAction.ATTACK2) {
            return frame >= 4 && frame <= 6;
        }

        return false;
    }
}