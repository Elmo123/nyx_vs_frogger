package com.example.nyx_vs_frogger.game_objects.player;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;

import com.example.nyx_vs_frogger.GameObjectType;
import com.example.nyx_vs_frogger.game_engine.objects.GameObject;
import com.example.nyx_vs_frogger.game_engine.objects.ObjectAction;
import com.example.nyx_vs_frogger.game_engine.objects.ObjectAnimation;
import com.example.nyx_vs_frogger.game_engine.utility.Joystick;
import com.example.nyx_vs_frogger.game_engine.world.TileSet;
import com.example.nyx_vs_frogger.game_engine.world.WorldMap;

import android.graphics.Matrix;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

public class Player extends GameObject {

    public Bitmap sprite;

    private final PlayerState state = new PlayerState();
    private PlayerMovement movement;
    private PlayerCombat combat;
    private PlayerAnimation animation;
    private PlayerRenderer renderer;

    private final Map<ObjectAction, ObjectAnimation> animRight = new HashMap<>();
    private final Map<ObjectAction, ObjectAnimation> animLeft = new HashMap<>();

    private final WorldMap world;
    private final TileSet tileSet;
    private final int tileSize;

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

        movement = new PlayerMovement(this, state, joystick);
        combat = new PlayerCombat(state, animRight, animLeft);
        animation = new PlayerAnimation(this, state, movement, animRight, animLeft);
        renderer = new PlayerRenderer(this);
    }

    // -----------------------------
    // Animation loading
    // -----------------------------
    private void loadAnimations(Context ctx) {

        addAnimation(ctx, ObjectAction.IDLE, "ln_idle.png", 7, 0, 7, 4);
        addAnimation(ctx, ObjectAction.RUN, "ln_run.png", 8, 0, 8, 4);
        addAnimation(ctx, ObjectAction.ATTACK, "ln_attack2.png", 15, 8, 7, 4);
        addAnimation(ctx, ObjectAction.ATTACK2, "ln_attack2.png", 15, 0, 8, 4);
        addAnimation(ctx, ObjectAction.FALL, "ln_fall.png", 4, 0, 4, 4);
        addAnimation(ctx, ObjectAction.DASH, "ln_dash.png", 12, 0, 12, 1);

        sprite = animRight.get(ObjectAction.IDLE).GetFrame();
    }

    private void addAnimation(Context ctx, ObjectAction action,
                              String file, int totalFrames,
                              int startFrame, int usedFrames,
                              int framesPerAnim) {

        Bitmap[] full = loadFrames(ctx, file, totalFrames);
        Bitmap[] sliced = slice(full, startFrame, usedFrames);
        Bitmap[] flipped = flip(sliced);

        animRight.put(action, new ObjectAnimation(sliced, usedFrames, framesPerAnim));
        animLeft.put(action, new ObjectAnimation(flipped, usedFrames, framesPerAnim));
    }

    private Bitmap[] loadFrames(Context ctx, String file, int count) {
        try (InputStream is = ctx.getAssets().open(file)) {
            Bitmap sheet = BitmapFactory.decodeStream(is);

            int fw = sheet.getWidth() / count;
            int fh = sheet.getHeight();

            Bitmap[] frames = new Bitmap[count];

            for (int i = 0; i < count; i++) {
                Bitmap f = Bitmap.createBitmap(sheet, i * fw, 0, fw, fh);
                frames[i] = Bitmap.createScaledBitmap(f, spriteWidth, spriteHeight, true);
            }

            return frames;

        } catch (Exception e) {
            return null;
        }
    }

    private Bitmap[] slice(Bitmap[] src, int start, int count) {
        Bitmap[] out = new Bitmap[count];
        for (int i = 0; i < count; i++)
            out[i] = src[start + i];
        return out;
    }

    private Bitmap[] flip(Bitmap[] src) {
        Bitmap[] out = new Bitmap[src.length];
        Matrix m = new Matrix();
        m.preScale(-1, 1);

        for (int i = 0; i < src.length; i++)
            out[i] = Bitmap.createBitmap(src[i], 0, 0,
                    src[i].getWidth(), src[i].getHeight(), m, true);

        return out;
    }

    // -----------------------------
    // Public API
    // -----------------------------
    public void triggerAttack() { combat.triggerAttack(); }
    public void triggerDash() { combat.triggerDash(); }

    @Override
    public void update() {
        movement.update();
        animation.updateAction();
        movement.move(world, tileSet, tileSize);
        animation.updateAnimation();
    }

    @Override
    public void draw(Canvas canvas, int camX, int camY) {
        renderer.draw(canvas, camX, camY);
    }
}