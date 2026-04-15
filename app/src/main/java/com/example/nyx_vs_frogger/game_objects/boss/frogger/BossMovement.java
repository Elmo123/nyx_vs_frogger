package com.example.nyx_vs_frogger.game_objects.boss.frogger;

import com.example.nyx_vs_frogger.game_engine.utility.Helpers;
import com.example.nyx_vs_frogger.game_engine.world.TileSet;
import com.example.nyx_vs_frogger.game_engine.world.WorldMap;

public class BossMovement {

    private final BossFrogger boss;
    private BossState state;

    public float speedX = 0;
    public float speedY = 0;

    private final Helpers helpers = new Helpers();

    public BossMovement(BossFrogger boss, BossState state) {
        this.boss = boss;
        this.state = state;
    }

    public void update() {
        if (!state.isActionLocked) {
            speedY = Math.min(speedY + boss.gravityPerFrame, boss.gravity);
        }
    }

    public void move(WorldMap world, TileSet tileSet, int tileSize) {


        float left = boss.getHitboxX();
        float right = left + boss.getHitboxWidth();
        float top = boss.getHitboxY();
        float bottom = top + boss.getHitboxHeight();

        // Horizontal
        if (speedX > 0) {
            boolean hit =
                    helpers.isTileSolid(world, tileSet, right + speedX, top, tileSize) ||
                            helpers.isTileSolid(world, tileSet, right + speedX, bottom, tileSize);

            if (!hit) boss.x += speedX;

        } else if (speedX < 0) {
            boolean hit =
                    helpers.isTileSolid(world, tileSet, left + speedX, top, tileSize) ||
                            helpers.isTileSolid(world, tileSet, left + speedX, bottom, tileSize);

            if (!hit) boss.x += speedX;
        }

        // Vertical
        if (speedY > 0) {
            boolean hit =
                    helpers.isTileSolid(world, tileSet, left, bottom + speedY, tileSize) ||
                            helpers.isTileSolid(world, tileSet, right, bottom + speedY, tileSize);

            if (hit) {
                speedY = 0;
                state.isGrounded = true;
            } else {
                boss.y += speedY;
                state.isGrounded = false;
            }

        } else if (speedY < 0) {
            boolean hit =
                    helpers.isTileSolid(world, tileSet, left, top + speedY, tileSize) ||
                            helpers.isTileSolid(world, tileSet, right, top + speedY, tileSize);

            if (hit) speedY = 0;

            boss.y += speedY;
            state.isGrounded = false;
        }
    }
}
