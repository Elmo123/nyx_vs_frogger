package com.example.nyx_vs_frogger.game_objects.player;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;

import com.example.nyx_vs_frogger.GameObjectType;
import com.example.nyx_vs_frogger.game_engine.objects.GameObject;
import com.example.nyx_vs_frogger.game_engine.objects.ObjectAction;
import com.example.nyx_vs_frogger.game_engine.objects.ObjectAnimation;
import com.example.nyx_vs_frogger.game_engine.utility.Helpers;
import com.example.nyx_vs_frogger.game_engine.utility.Joystick;
import com.example.nyx_vs_frogger.game_engine.world.TileSet;
import com.example.nyx_vs_frogger.game_engine.world.WorldMap;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class Player extends GameObject {

    private Bitmap sprite;

    private Map<ObjectAction, ObjectAnimation> animations = new HashMap<>();
    private ObjectAction currentAction = ObjectAction.IDLE;

    private WorldMap world;
    private TileSet tileSet;
    private int tileSize;
    private Joystick joystick;

    private static final float CORNER_ALLOWANCE = 6f;

    float speedX, speedY;
    Helpers helpers = new Helpers();
    private boolean isGrounded = false;
    private boolean isActionLocked = false;
    private ObjectAction lockedAction = null;
    private ObjectAction bufferedAction = null;

    public Player(Context ctx, float x, float y,
                  int spriteWidth, int spriteHeight,
                  int hitboxWidth, int hitboxHeight,
                  WorldMap world, TileSet tileSet,
                  int tileSize, Joystick joystick) {

        super(x, y);
        type = GameObjectType.PLAYER;

        this.spriteWidth = spriteWidth;
        this.spriteHeight = spriteHeight;

        this.hitboxWidth = hitboxWidth;
        this.hitboxHeight = hitboxHeight;

        this.hitboxOffsetX = spriteWidth / 2f - hitboxWidth / 2f;
        this.hitboxOffsetY = spriteHeight / 2f - hitboxHeight / 2f;

        loadAnimations(ctx);

        this.world = world;
        this.tileSet = tileSet;
        this.tileSize = tileSize;
        this.joystick = joystick;
    }

    private void loadAnimations(Context ctx) {
        animations.put(ObjectAction.IDLE,
                new ObjectAnimation(loadFrames(ctx, "ln_idle.png", 7), 7, 4));

        animations.put(ObjectAction.RUN,
                new ObjectAnimation(loadFrames(ctx, "ln_run.png", 8), 8, 4));

        animations.put(ObjectAction.ATTACK,
                new ObjectAnimation(loadFrames(ctx, "ln_attack2.png", 15), 8, 4));

        animations.put(ObjectAction.ATTACK2,
                new ObjectAnimation(loadFrames(ctx, "ln_attack2.png", 15), 7, 4, 8));


        animations.put(ObjectAction.FALL,
                new ObjectAnimation(loadFrames(ctx, "ln_fall.png", 4), 4, 4));

        animations.put(ObjectAction.DASH,
                new ObjectAnimation(loadFrames(ctx, "ln_dash.png", 12), 12, 4));

        sprite = animations.get(ObjectAction.IDLE).GetFrame();
    }

    private Bitmap[] loadFrames(Context ctx, String file, int frameCount) {
        try (InputStream is = ctx.getAssets().open(file)) {
            Bitmap sheet = BitmapFactory.decodeStream(is);

            int frameWidth = sheet.getWidth() / frameCount;
            int frameHeight = sheet.getHeight();

            Bitmap[] frames = new Bitmap[frameCount];

            for (int i = 0; i < frameCount; i++) {
                Bitmap frame = Bitmap.createBitmap(sheet, i * frameWidth, 0, frameWidth, frameHeight);
                frames[i] = Bitmap.createScaledBitmap(frame, spriteWidth, spriteHeight, true);
            }

            return frames;

        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    public void triggerAttack() {

        // If locked, buffer the next attack
        if (isActionLocked) {

            // If current locked action is ATTACK, buffer ATTACK2
            if (lockedAction == ObjectAction.ATTACK) {
                bufferedAction = ObjectAction.ATTACK2;
            } else {
                // Otherwise buffer normal ATTACK
                bufferedAction = ObjectAction.ATTACK;
            }
            return;
        }

        // If free, start ATTACK immediately
        lockedAction = ObjectAction.ATTACK;
        isActionLocked = true;
        animations.get(ObjectAction.ATTACK).reset();
    }
    public void triggerDash() {
        if (isActionLocked) {
            bufferedAction = ObjectAction.DASH;
            return;
        }

        lockedAction = ObjectAction.DASH;
        isActionLocked = true;
        animations.get(ObjectAction.DASH).reset();
    }

    @Override
    public void update() {

        // Lock moving during action
        if (!isActionLocked) {
            speedX = joystick.dx * 5f;

            if (hasGravity) {
                if (!isGrounded) {
                    if (speedY + gravityPerFrame >= gravity) {
                        speedY = gravity;
                    } else {
                        speedY += gravityPerFrame;
                    }
                }
            } else {
                speedY = joystick.dy * 5f;
            }
        } else {
            speedX = 0;
            speedY = 0;
        }

        updateAction();
        move(world, tileSet, tileSize);
        updateAnimation();
    }

    private void updateAction() {

        // If locked, stay in locked action
        if (isActionLocked) {
            currentAction = lockedAction;

            // When animation finishes
            if (animations.get(lockedAction).isFinished) {
                isActionLocked = false;

                if (bufferedAction != null) {
                    // Immediately start buffered action
                    lockedAction = bufferedAction;
                    bufferedAction = null;
                    isActionLocked = true;
                    animations.get(lockedAction).reset();
                } else {
                    lockedAction = null;
                }
            }
            return;
        }

        // Normal movement-based actions
        if (!isGrounded && speedY > 0) {
            currentAction = ObjectAction.FALL;
        }/* else if (!isGrounded && speedY < 0) {
            currentAction = ObjectAction.JUMP;
        } */else if (Math.abs(speedX) > 0.1f) {
            currentAction = ObjectAction.RUN;
        } else {
            currentAction = ObjectAction.IDLE;
        }
    }
    private void updateAnimation() {
        ObjectAnimation anim = animations.get(currentAction);

        if (anim == null) {
            throw new RuntimeException("Missing animation for action: " + currentAction);
        }

        sprite = anim.GetFrame();
    }

    @Override
    public void draw(Canvas canvas, int cameraX, int cameraY) {
        if (sprite == null) return;

        float drawX = x - cameraX;
        float drawY = y - cameraY;

        float drawSpriteX = drawX - hitboxOffsetX;
        float drawSpriteY = drawY - hitboxOffsetY;

        canvas.drawBitmap(sprite, drawSpriteX, drawSpriteY, null);
    }

    @Override
    public void onCollision(GameObject other) {
        System.out.println("Player collided with " + other);
    }

    public void move(WorldMap world, TileSet tileSet, int tileSize) {
        float left = getHitboxX();
        float right = left + getHitboxWidth();
        float top = getHitboxY();
        float bottom = top + getHitboxHeight();

        if (speedX > 0) {
            boolean hit =
                    helpers.isTileSolid(world, tileSet, right + speedX, top + CORNER_ALLOWANCE, tileSize) ||
                            helpers.isTileSolid(world, tileSet, right + speedX, bottom - CORNER_ALLOWANCE, tileSize);

            if (!hit) x += speedX;

        } else if (speedX < 0) {
            boolean hit =
                    helpers.isTileSolid(world, tileSet, left + speedX, top + CORNER_ALLOWANCE, tileSize) ||
                            helpers.isTileSolid(world, tileSet, left + speedX, bottom - CORNER_ALLOWANCE, tileSize);

            if (!hit) x += speedX;
        }

        if (speedY > 0) {
            boolean hit =
                    helpers.isTileSolid(world, tileSet, left + CORNER_ALLOWANCE, bottom + speedY, tileSize) ||
                            helpers.isTileSolid(world, tileSet, right - CORNER_ALLOWANCE, bottom + speedY, tileSize);

            if (hit) {
                // If landed
                speedY = 0;
                isGrounded = true;
            } else {
                y += speedY;
                isGrounded = false;
            }


        } else if (speedY < 0) {
            boolean hit =
                    helpers.isTileSolid(world, tileSet, left + CORNER_ALLOWANCE, top + speedY, tileSize) ||
                            helpers.isTileSolid(world, tileSet, right - CORNER_ALLOWANCE, top + speedY, tileSize);

            if (hit) {
                // Hit roof
                speedY = 0;
            }
            y += speedY;
            isGrounded = false;
        }
    }
}