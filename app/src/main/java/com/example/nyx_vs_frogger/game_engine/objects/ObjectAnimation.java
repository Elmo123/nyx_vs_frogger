package com.example.nyx_vs_frogger.game_engine.objects;

import android.graphics.Bitmap;

public class ObjectAnimation {
    private Bitmap[] frames;   // animation frames
    private int currentFrame = 0;
    private final int frameCnt;        // how many frames this animation uses
    private final int framesPerAnim;   // how many updates per frame
    private final int startingFrame;   // first frame index in the sheet
    private int frameWait = 0;
    public boolean isFinished = false;

    public ObjectAnimation(Bitmap[] frames, int frameCnt, int framesPerAnim) {
        this.frames = frames;
        this.frameCnt = frameCnt;
        this.framesPerAnim = framesPerAnim;
        this.startingFrame = 0;
        this.currentFrame = this.startingFrame;
    }

    public ObjectAnimation(Bitmap[] frames, int frameCnt, int framesPerAnim, int startingFrame) {
        this.frames = frames;
        this.frameCnt = frameCnt;
        this.framesPerAnim = framesPerAnim;
        this.startingFrame = startingFrame;
        this.currentFrame = this.startingFrame;
    }

    public Bitmap GetFrame() {
        Bitmap sprite = frames[currentFrame];
        ReadyNextSprite();
        return sprite;
    }

    private void ReadyNextSprite() {
        frameWait += 1;
        if (frameWait >= framesPerAnim) {
            frameWait = 0;
            currentFrame += 1;

            // endFrame = last frame index used by this animation
            int endFrame = startingFrame + frameCnt - 1;

            if (currentFrame > endFrame) {
                currentFrame = startingFrame;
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