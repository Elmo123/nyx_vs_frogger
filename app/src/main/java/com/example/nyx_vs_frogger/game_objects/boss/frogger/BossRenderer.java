package com.example.nyx_vs_frogger.game_objects.boss.frogger;

import android.graphics.Canvas;

import com.example.nyx_vs_frogger.game_objects.boss.frogger.BossFrogger;

public class BossRenderer {

    private final BossFrogger boss;

    public BossRenderer(BossFrogger boss) {
        this.boss = boss;
    }

    public void draw(Canvas canvas, int cameraX, int cameraY) {

        if (boss.sprite == null) return;

        float drawX = boss.x - cameraX - boss.hitboxOffsetX;
        float drawY = boss.y - cameraY - boss.hitboxOffsetY;

        canvas.drawBitmap(boss.sprite, drawX, drawY, null);
    }
}
