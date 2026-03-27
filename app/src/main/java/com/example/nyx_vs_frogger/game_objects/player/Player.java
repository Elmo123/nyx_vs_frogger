package com.example.nyx_vs_frogger.game_objects.player;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Matrix;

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

public class Player extends GameObject {

    private Bitmap sprite;

    private Map<ObjectAction, ObjectAnimation> animationsRight = new HashMap<>();
    private Map<ObjectAction, ObjectAnimation> animationsLeft = new HashMap<>();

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

    private boolean facingRight = true;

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

    // ---------------------------------------------------------
    // LOAD ANIMATIONS (RIGHT + LEFT) WITH FRAME SLICING
    // ---------------------------------------------------------
    private void loadAnimations(Context ctx) {

        // IDLE (7 frames)
        addAnimation(ctx, ObjectAction.IDLE, "ln_idle.png", 7, 0, 7, 4);

        // RUN (8 frames)
        addAnimation(ctx, ObjectAction.RUN, "ln_run.png", 8, 0, 8, 4);

        // ATTACK (first 8 frames of 15)
        addAnimation(ctx, ObjectAction.ATTACK, "ln_attack2.png", 15, 8, 7, 4);

        // ATTACK2 (frames 8–14 → 7 frames)
        addAnimation(ctx, ObjectAction.ATTACK2, "ln_attack2.png", 15, 0, 8, 4);

        // FALL (4 frames)
        addAnimation(ctx, ObjectAction.FALL, "ln_fall.png", 4, 0, 4, 4);

        // DASH (12 frames)
        addAnimation(ctx, ObjectAction.DASH, "ln_dash.png", 12, 0, 12, 1);

        sprite = animationsRight.get(ObjectAction.IDLE).GetFrame();
    }

    private void addAnimation(Context ctx, ObjectAction action,
                              String file, int totalFrames,
                              int startFrame, int usedFrames,
                              int framesPerAnim) {

        Bitmap[] fullFrames = loadFrames(ctx, file, totalFrames);

        Bitmap[] slicedRight = sliceFrames(fullFrames, startFrame, usedFrames);
        Bitmap[] slicedLeft = flipFrames(slicedRight);

        animationsRight.put(action,
                new ObjectAnimation(slicedRight, usedFrames, framesPerAnim));

        animationsLeft.put(action,
                new ObjectAnimation(slicedLeft, usedFrames, framesPerAnim));
    }

    // ---------------------------------------------------------
    // LOAD FRAMES FROM SPRITE SHEET
    // ---------------------------------------------------------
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

    // ---------------------------------------------------------
    // SLICE ONLY THE FRAMES NEEDED
    // ---------------------------------------------------------
    private Bitmap[] sliceFrames(Bitmap[] src, int start, int count) {
        Bitmap[] out = new Bitmap[count];
        for (int i = 0; i < count; i++) {
            out[i] = src[start + i];
        }
        return out;
    }

    // ---------------------------------------------------------
    // PRE-FLIP FRAMES FOR LEFT SIDE
    // ---------------------------------------------------------
    private Bitmap[] flipFrames(Bitmap[] src) {
        Bitmap[] flipped = new Bitmap[src.length];

        Matrix m = new Matrix();
        m.preScale(-1, 1);

        for (int i = 0; i < src.length; i++) {
            flipped[i] = Bitmap.createBitmap(src[i], 0, 0,
                    src[i].getWidth(), src[i].getHeight(), m, true);
        }

        return flipped;
    }

    // ---------------------------------------------------------
    // ACTION TRIGGERS
    // ---------------------------------------------------------
    public void triggerAttack() {

        // If action is locked, allow buffering ONLY if buffer is empty
        if (isActionLocked) {

            if (bufferedAction == null) {
                if (lockedAction == ObjectAction.ATTACK) {
                    bufferedAction = ObjectAction.ATTACK2;
                } else {
                    bufferedAction = ObjectAction.ATTACK;
                }
            }

            return;
        }

        // If free, start ATTACK immediately
        lockedAction = ObjectAction.ATTACK;
        isActionLocked = true;

        animationsRight.get(ObjectAction.ATTACK).reset();
        animationsLeft.get(ObjectAction.ATTACK).reset();
    }
    public void triggerDash() {
        if (isActionLocked) {
            bufferedAction = ObjectAction.DASH;
            return;
        }

        lockedAction = ObjectAction.DASH;
        isActionLocked = true;

        animationsRight.get(ObjectAction.DASH).reset();
        animationsLeft.get(ObjectAction.DASH).reset();
    }

    // ---------------------------------------------------------
    // UPDATE LOOP
    // ---------------------------------------------------------
    @Override
    public void update() {

        if (!isActionLocked) {
            speedX = joystick.dx * 5f;

            if (speedX > 0.1f) facingRight = true;
            else if (speedX < -0.1f) facingRight = false;

            if (hasGravity) {
                if (!isGrounded) {
                    speedY = Math.min(speedY + gravityPerFrame, gravity);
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

        if (isActionLocked) {
            currentAction = lockedAction;

            // Use the same animation instance that is being advanced in updateAnimation()
            ObjectAnimation anim = facingRight
                    ? animationsRight.get(lockedAction)
                    : animationsLeft.get(lockedAction);

            if (anim.isFinished) {
                isActionLocked = false;

                if (bufferedAction != null) {
                    lockedAction = bufferedAction;
                    bufferedAction = null;
                    isActionLocked = true;

                    animationsRight.get(lockedAction).reset();
                    animationsLeft.get(lockedAction).reset();
                } else {
                    lockedAction = null;
                }
            }
            return;
        }

        if (!isGrounded && speedY > 0) {
            currentAction = ObjectAction.FALL;
        } else if (Math.abs(speedX) > 0.1f) {
            currentAction = ObjectAction.RUN;
        } else {
            currentAction = ObjectAction.IDLE;
        }
    }
    private void updateAnimation() {
        ObjectAnimation anim = facingRight
                ? animationsRight.get(currentAction)
                : animationsLeft.get(currentAction);

        int frame = anim.currentFrame;
        float attackMoveDistance = 10f;

        if (currentAction == ObjectAction.ATTACK) {
            if (frame == 1) {
                x += facingRight ? attackMoveDistance : -attackMoveDistance;
            }
        }

        if (currentAction == ObjectAction.ATTACK2) {
            if (frame == 2 || frame == 3 || frame == 4) {
                x += facingRight ? 2*attackMoveDistance : 2*-attackMoveDistance;
            }
        }

        if (currentAction == ObjectAction.DASH) {
            x += facingRight ? attackMoveDistance : -attackMoveDistance;
        }

        sprite = anim.GetFrame();
    }

    // ---------------------------------------------------------
    // DRAW
    // ---------------------------------------------------------
    @Override
    public void draw(Canvas canvas, int cameraX, int cameraY) {
        if (sprite == null) return;

        float drawX = x - cameraX - hitboxOffsetX;
        float drawY = y - cameraY - hitboxOffsetY;

        canvas.drawBitmap(sprite, drawX, drawY, null);
    }

    @Override
    public void onCollision(GameObject other) {
        System.out.println("Player collided with " + other);
    }

    // ---------------------------------------------------------
    // MOVEMENT + COLLISION
    // ---------------------------------------------------------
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
                speedY = 0;
            }
            y += speedY;
            isGrounded = false;
        }
    }
}