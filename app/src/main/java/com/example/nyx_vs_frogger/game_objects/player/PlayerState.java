package com.example.nyx_vs_frogger.game_objects.player;

import com.example.nyx_vs_frogger.game_engine.objects.ObjectAction;

public class PlayerState {
    public boolean isGrounded = false;
    public boolean isActionLocked = false;
    public ObjectAction lockedAction = null;
    public ObjectAction bufferedAction = null;
    public boolean facingRight = true;
    public ObjectAction currentAction = ObjectAction.IDLE;
    public Boolean bufferedFacingRight = null;
    public long attackCooldownEnd = 0;
    public long dashCooldownEnd = 0;
}