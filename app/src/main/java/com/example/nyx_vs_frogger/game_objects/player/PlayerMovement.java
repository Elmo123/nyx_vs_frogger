package com.example.nyx_vs_frogger.game_objects.player;

import com.example.nyx_vs_frogger.game_engine.utility.Helpers;
import com.example.nyx_vs_frogger.game_engine.utility.Joystick;
import com.example.nyx_vs_frogger.game_engine.world.TileSet;
import com.example.nyx_vs_frogger.game_engine.world.WorldMap;

public class PlayerMovement {

    private final Player player;
    private final PlayerState state;
    private final Joystick joystick;

    private final Helpers helpers = new Helpers();
    private final float CORNER_ALLOWANCE = 6f;

    public float speedX = 0;
    public float speedY = 0;

    public PlayerMovement(Player player, PlayerState state, Joystick joystick) {
        this.player = player;
        this.state = state;
        this.joystick = joystick;
    }

    public void update() {

        speedX = state.isActionLocked ? 0 : joystick.dx * 5f;

        // Direction input is ALWAYS read
        if (joystick.dx > 0.1f) {
            if (!state.isActionLocked)
                state.facingRight = true;
            else
                state.bufferedFacingRight = true;

        } else if (joystick.dx < -0.1f) {
            if (!state.isActionLocked)
                state.facingRight = false;
            else
                state.bufferedFacingRight = false;
        }

        if (!state.isActionLocked) {

            if (player.hasGravity) {
                if (!state.isGrounded) {
                    speedY = Math.min(speedY + player.gravityPerFrame, player.gravity);
                }
            } else {
                speedY = joystick.dy * 5f;
            }

        } else {
            speedX = 0;
            speedY = 0;
        }
    }

    public void move(WorldMap world, TileSet tileSet, int tileSize) {

        float left = player.getHitboxX();
        float right = left + player.getHitboxWidth();
        float top = player.getHitboxY();
        float bottom = top + player.getHitboxHeight();

        // Horizontal
        if (speedX > 0) {
            boolean hit =
                    helpers.isTileSolid(world, tileSet, right + speedX, top + CORNER_ALLOWANCE, tileSize) ||
                            helpers.isTileSolid(world, tileSet, right + speedX, bottom - CORNER_ALLOWANCE, tileSize);

            if (!hit) player.x += speedX;

        } else if (speedX < 0) {
            boolean hit =
                    helpers.isTileSolid(world, tileSet, left + speedX, top + CORNER_ALLOWANCE, tileSize) ||
                            helpers.isTileSolid(world, tileSet, left + speedX, bottom - CORNER_ALLOWANCE, tileSize);

            if (!hit) player.x += speedX;
        }

        // Vertical
        if (speedY > 0) {
            boolean hit =
                    helpers.isTileSolid(world, tileSet, left + CORNER_ALLOWANCE, bottom + speedY, tileSize) ||
                            helpers.isTileSolid(world, tileSet, right - CORNER_ALLOWANCE, bottom + speedY, tileSize);

            if (hit) {
                speedY = 0;
                state.isGrounded = true;
            } else {
                player.y += speedY;
                state.isGrounded = false;
            }

        } else if (speedY < 0) {
            boolean hit =
                    helpers.isTileSolid(world, tileSet, left + CORNER_ALLOWANCE, top + speedY, tileSize) ||
                            helpers.isTileSolid(world, tileSet, right - CORNER_ALLOWANCE, top + speedY, tileSize);

            if (hit) speedY = 0;

            player.y += speedY;
            state.isGrounded = false;
        }
    }
}