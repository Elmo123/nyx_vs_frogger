package com.example.nyx_vs_frogger.game_objects.player;

import android.graphics.Canvas;

public class PlayerRenderer {

    private final Player player;

    public PlayerRenderer(Player player) {
        this.player = player;
    }

    public void draw(Canvas canvas, int cameraX, int cameraY) {

        if (player.sprite == null) return;

        float drawX = player.x - cameraX - player.hitboxOffsetX;
        float drawY = player.y - cameraY - player.hitboxOffsetY;

        canvas.drawBitmap(player.sprite, drawX, drawY, null);
    }
}