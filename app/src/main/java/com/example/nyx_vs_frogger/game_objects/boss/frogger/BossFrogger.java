package com.example.nyx_vs_frogger.game_objects.boss.frogger;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;

import com.example.nyx_vs_frogger.GameObjectType;
import com.example.nyx_vs_frogger.game_engine.objects.GameObject;
import com.example.nyx_vs_frogger.game_engine.objects.ObjectAction;
import com.example.nyx_vs_frogger.game_engine.objects.ObjectAnimation;
import com.example.nyx_vs_frogger.game_engine.utility.Helpers;
import com.example.nyx_vs_frogger.game_engine.utility.Joystick;
import com.example.nyx_vs_frogger.game_engine.world.TileSet;
import com.example.nyx_vs_frogger.game_engine.world.WorldMap;
import com.example.nyx_vs_frogger.game_objects.player.PlayerAnimation;
import com.example.nyx_vs_frogger.game_objects.player.PlayerCombat;
import com.example.nyx_vs_frogger.game_objects.player.PlayerMovement;
import com.example.nyx_vs_frogger.game_objects.player.PlayerRenderer;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BossFrogger extends GameObject {
    private BossRenderer renderer;
    public Bitmap sprite;
    private BossMovement movement;
    private BossState state;
    private WorldMap world;
    private TileSet tileSet;
    private int tileSize;
    private BossAnimation animation;
    private final Map<ObjectAction, ObjectAnimation> animRight = new HashMap<>();
    private final Map<ObjectAction, ObjectAnimation> animLeft = new HashMap<>();
    private Helpers helpers = new Helpers();

    public BossFrogger (Context ctx, float x, float y,
                        int spriteWidth, int spriteHeight,
                        int hitboxWidth, int hitboxHeight,
                        WorldMap world, TileSet tileSet,
                        int tileSize) {

        super(x, y);
        type = GameObjectType.BOSS;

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

        state = new BossState();
        movement = new BossMovement(this, state);
        /*
        combat = new PlayeCombat(state, animRight, animLeft);
        */
        animation = new BossAnimation(this, state, movement, animRight, animLeft);

        renderer = new BossRenderer(this);
    }

    private void loadAnimations(Context ctx) {

        addAnimation(ctx, ObjectAction.IDLE, "frogger_idle.png", 5, 0, 5, 4);

        // Add default animation before actions
        sprite = animRight.get(ObjectAction.IDLE).GetFrame();
    }

    private void addAnimation(Context ctx, ObjectAction action,
                              String file, int totalFrames,
                              int startFrame, int usedFrames,
                              int framesPerAnim) {

        Bitmap[] full = helpers.loadFrames(ctx, file, totalFrames, spriteWidth, spriteHeight);
        Bitmap[] sliced = helpers.sliceBitmaps(full, startFrame, usedFrames);
        Bitmap[] flipped = helpers.flipBitmaps(sliced);

        animRight.put(action, new ObjectAnimation(sliced, usedFrames, framesPerAnim));
        animLeft.put(action, new ObjectAnimation(flipped, usedFrames, framesPerAnim));
    }

    @Override
    public void update() {
        movement.update();

        animation.updateAction();
        animation.updateAnimation();

        movement.move(world, tileSet, tileSize);
    }

    @Override
    public void draw(Canvas canvas, int camX, int camY) {
        renderer.draw(canvas, camX, camY);
    }
}
