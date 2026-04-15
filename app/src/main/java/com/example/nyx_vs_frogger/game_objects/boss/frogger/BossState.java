package com.example.nyx_vs_frogger.game_objects.boss.frogger;

import com.example.nyx_vs_frogger.game_engine.objects.ObjectAction;

public class BossState {
    public boolean facingRight = false;

    public boolean isGrounded = false;

    public ObjectAction currentAction = ObjectAction.IDLE;
    public boolean isActionLocked = false;

    public long jumpCooldownEnd = 0;
    public long tongueCooldownEnd = 0;

    public int hp = 100;
}