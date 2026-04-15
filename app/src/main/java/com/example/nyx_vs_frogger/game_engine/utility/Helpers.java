package com.example.nyx_vs_frogger.game_engine.utility;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;

import com.example.nyx_vs_frogger.game_engine.world.Tile;
import com.example.nyx_vs_frogger.game_engine.world.TileSet;
import com.example.nyx_vs_frogger.game_engine.world.WorldMap;

import java.io.InputStream;

public class Helpers {

    public Helpers () {};

    public static String loadJSON(Context context, String filename) {
        try (InputStream is = context.getAssets().open(filename)) {
            int size = is.available();
            byte[] buffer = new byte[size];
            is.read(buffer);
            return new String(buffer, "UTF-8");
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public boolean isTileSolid(WorldMap world, TileSet tileSet, float px, float py, int tileSize) {
        int tileX = (int)(px / tileSize);
        int tileY = (int)(py / tileSize);

        if (tileX < 0 || tileY < 0 || tileX >= world.width || tileY >= world.height)
            return true; // treat out-of-bounds as solid

        int tileId = world.tiles[tileY][tileX];
        Tile tile = tileSet.get(tileId);

        return tile != null && tile.solid;
    }

    public Bitmap[] loadFrames(Context ctx, String file, int count, int spriteWidth, int spriteHeight) {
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

    public Bitmap[] sliceBitmaps(Bitmap[] src, int start, int count) {
        Bitmap[] out = new Bitmap[count];
        for (int i = 0; i < count; i++)
            out[i] = src[start + i];
        return out;
    }

    public Bitmap[] flipBitmaps(Bitmap[] src) {
        Bitmap[] out = new Bitmap[src.length];
        Matrix m = new Matrix();
        m.preScale(-1, 1);

        for (int i = 0; i < src.length; i++)
            out[i] = Bitmap.createBitmap(src[i], 0, 0,
                    src[i].getWidth(), src[i].getHeight(), m, true);

        return out;
    }
}
