package com.example.nyx_vs_frogger;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.view.MotionEvent;
import android.view.SurfaceHolder;
import android.view.SurfaceView;

import com.example.nyx_vs_frogger.game_engine.GameLoop;
import com.example.nyx_vs_frogger.game_engine.objects.GameObject;
import com.example.nyx_vs_frogger.game_engine.objects.GameObjectManager;
import com.example.nyx_vs_frogger.game_engine.objects.LightObject;
import com.example.nyx_vs_frogger.game_engine.objects.LightingEngine;
import com.example.nyx_vs_frogger.game_engine.objects.ObjectEventListener;
import com.example.nyx_vs_frogger.game_engine.utility.Helpers;
import com.example.nyx_vs_frogger.game_engine.utility.Joystick;
import com.example.nyx_vs_frogger.game_engine.utility.RoundButton;
import com.example.nyx_vs_frogger.game_engine.world.Tile;
import com.example.nyx_vs_frogger.game_engine.world.TileSet;
import com.example.nyx_vs_frogger.game_engine.world.WorldMap;
import com.example.nyx_vs_frogger.game_objects.boss.frogger.BossFrogger;
import com.example.nyx_vs_frogger.game_objects.player.Player;

import org.json.JSONObject;

public class GameView extends SurfaceView implements SurfaceHolder.Callback, ObjectEventListener {

    private GameLoop gameLoop;

    private WorldMap world;
    private TileSet tileSet;

    private int cameraX = 0;
    private int cameraY = 0;
    private GameObjectManager objectManager = new GameObjectManager();
    private LightingEngine lighting = new LightingEngine();
    private Player player;
    private BossFrogger frogger;
    private Helpers helpers = new Helpers();
    private final int TILE_SIZE = 256;
    private Joystick joystick;
    private RoundButton buttonA;
    private RoundButton buttonB;

    public GameView(Context context) {
        super(context);

        setFocusable(true);
        setFocusableInTouchMode(true);
        setClickable(true);
        setLongClickable(true);
        setOnTouchListener(null); // ensure no single-touch listener overrides

        // 1. Load JSON FIRST (blocking, safe)
        try {
            JSONObject worldJson = new JSONObject(helpers.loadJSON(context, "world.json"));
            JSONObject tilesJson = new JSONObject(helpers.loadJSON(context, "tileset.json"));


            joystick = new Joystick(0, 0, 150, 60, false);
            world = new WorldMap(worldJson);
            tileSet = new TileSet(context, tilesJson, TILE_SIZE, TILE_SIZE);

            int spawnPointX = world.spawnPoint.getInt(0) * TILE_SIZE + (TILE_SIZE / 2);
            int spawnPointY = world.spawnPoint.getInt(1) * TILE_SIZE + (TILE_SIZE / 2);

            player = new Player(context,spawnPointX, spawnPointY, 720, 720, 60, 60, world, tileSet, TILE_SIZE, joystick);
            player.setGravityOn();

            /* Template BOSS*/

            frogger = new BossFrogger(context, spawnPointX, spawnPointY, 612, 612, 96, 96, world, tileSet, TILE_SIZE);
            frogger.setGravityOn();

            /* End BOSS template*/

            objectManager.initSpatialGrid(world.width * TILE_SIZE
                    , world.height * TILE_SIZE
                    , TILE_SIZE);
            objectManager.add(frogger);
            objectManager.add(player);

            objectManager.setEventListener(this);

            /* Set tile helper
            world.setTile(32, 32, 1);
            /* */
        } catch (Exception e) {
            e.printStackTrace();
        }

        // 2. Create loop AFTER world is guaranteed to exist
        gameLoop = new GameLoop(this);

        // 3. Register callback LAST
        getHolder().addCallback(this);
    }

    @Override
    public void surfaceCreated(SurfaceHolder holder) {
        // Safety check
        if (world == null) {
            throw new RuntimeException("World failed to load before loop start");
        }

        gameLoop.start();
    }

    @Override
    public void surfaceChanged(SurfaceHolder holder, int format, int width, int height) {
        // Bottom-left position
        float margin = 150f; // distance from edges
        int joystickX = (int)margin;
        int joystickY = height - (int)margin;

        joystick.setPosition(joystickX, joystickY);

        float radius = 120f;

        float bx = getWidth() - margin - radius;
        float by = getHeight() - margin;

        buttonA = new RoundButton(
                bx - radius * 1.4f,  // left button
                by,
                radius,
                "A",
                () -> player.triggerAttack()
        );

        buttonB = new RoundButton(
                bx + radius * 1.4f,  // right button
                by,
                radius,
                "B",
                () -> player.triggerDash()
        );


        objectManager.add(new LightObject((int)(getWidth()/2), (int)(getHeight()/2), 500,
                Color.argb(255, 255, 200, 150), true));

    }

    @Override
    public void surfaceDestroyed(SurfaceHolder holder) {
        gameLoop.stop();
    }

    //@Override
    public void update() {
        objectManager.updateAll();

        // Camera moves with player
         cameraX = (int)(player.getX() - getWidth() / 2);
         cameraY = (int)(player.getY() - getHeight() / 2);
    }

    public void render() {
        if (!getHolder().getSurface().isValid()) return;

        Canvas canvas = getHolder().lockCanvas();
        drawWorld(canvas);
        objectManager.drawAll(canvas, cameraX, cameraY);

        lighting.draw(canvas, objectManager.GetObjects(), cameraX, cameraY);

        joystick.draw(canvas);
        buttonA.draw(canvas);
        buttonB.draw(canvas);

        getHolder().unlockCanvasAndPost(canvas);
    }

    private void drawWorld(Canvas canvas) {
        canvas.drawColor(Color.BLACK);

        int screenW = canvas.getWidth();
        int screenH = canvas.getHeight();

        int startX = cameraX / TILE_SIZE;
        int startY = cameraY / TILE_SIZE;

        int endX = (cameraX + screenW) / TILE_SIZE + 1;
        int endY = (cameraY + screenH) / TILE_SIZE + 1;

        for (int y = startY; y < endY; y++) {
            for (int x = startX; x < endX; x++) {

                if (x < 0 || y < 0 || x >= world.width - 1 || y >= world.height - 1)
                    continue;
                int tileId = world.tiles[y][x];
                Tile tile = tileSet.get(tileId);

                if (tile == null || tile.bitmap == null) {
                    continue;
                }

                int drawX = x * TILE_SIZE - cameraX;
                int drawY = y * TILE_SIZE - cameraY;

                canvas.drawBitmap(tile.bitmap, drawX, drawY, null);
            }
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {

        int action = event.getActionMasked();
        int index = event.getActionIndex();

        switch (action) {

            case MotionEvent.ACTION_DOWN:
            case MotionEvent.ACTION_POINTER_DOWN:
            case MotionEvent.ACTION_MOVE:
                joystick.onTouch(event);
                if (buttonA != null) buttonA.onTouch(event);
                if (buttonB != null) buttonB.onTouch(event);
                break;

            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_POINTER_UP:
            case MotionEvent.ACTION_CANCEL:
                joystick.onTouch(event);
                if (buttonA != null) buttonA.onTouch(event);
                if (buttonB != null) buttonB.onTouch(event);
                break;
        }

        return true;
    }

    @Override
    public void onObjectDestroyed(GameObject obj) {
    }
}