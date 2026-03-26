package com.example.nyx_vs_frogger.game_engine.objects;

import android.graphics.Bitmap;

public class ObjectAnimation {
    private Bitmap[] frames;   // 4 animation frames
    private int currentFrame = 0;
    private final int frameCnt;
    private final int framesPerAnim;
    private final int startingFrame;
    private int frameWait = 0;
    public boolean isFinished = false;

    public ObjectAnimation (Bitmap[] frames, int frameCnt, int framesPerAnim) {
        this.frames = frames;
        this.frameCnt = frameCnt;
        this.framesPerAnim = framesPerAnim;
        this.startingFrame = 0;
    };
    public ObjectAnimation (Bitmap[] frames, int frameCnt, int framesPerAnim, int startingFrame) {
        this.frames = frames;
        this.frameCnt = frameCnt;
        this.framesPerAnim = framesPerAnim;
        this.startingFrame = startingFrame;
        this.currentFrame = this.startingFrame;
    };

    public Bitmap GetFrame () {
        Bitmap sprite = frames[currentFrame];
        ReadyNextSprite();
        return sprite;
    }

    private void ReadyNextSprite () {
        frameWait += 1;
        if (frameWait >= framesPerAnim) {
            frameWait = 0;
            currentFrame += 1;
            if (currentFrame >= frameCnt) {
                currentFrame = 0;
                isFinished = true;
            }
        }
    }

    public void reset() {
        currentFrame = startingFrame;
        frameWait = 0;
        isFinished = false;
    }

}
