package com.farzampur.supermario;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.MotionEvent;
import android.view.View;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.Random;

public class GameView extends View {
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Random random = new Random();
    private final ArrayList<Coin> coins = new ArrayList<>();
    private float heroX, heroY, heroW, heroH;
    private float leftLimit, rightLimit, groundY;
    private float lastFrame;
    private float spawnTimer;
    private int score = 0;
    private int level = 1;
    private boolean movingLeft, movingRight;
    private boolean started = false;
    private float animationTime = 0f;

    private static class Coin {
        float x, y, radius, speed, phase;
        Coin(float x, float y, float radius, float speed, float phase) {
            this.x=x; this.y=y; this.radius=radius; this.speed=speed; this.phase=phase;
        }
    }

    public GameView(Context context) {
        super(context);
        setLayerType(View.LAYER_TYPE_SOFTWARE, null);
        setFocusable(true);
    }

    private void initializeIfNeeded() {
        if (getWidth() == 0 || heroW != 0) return;
        float w=getWidth(), h=getHeight();
        heroW=w*0.105f; heroH=h*0.135f;
        leftLimit=heroW*0.55f; rightLimit=w-heroW*0.55f;
        groundY=h*0.88f;
        heroX=w*0.5f; heroY=groundY-heroH*0.5f;
        lastFrame=System.nanoTime()/1_000_000_000f;
    }

    @Override protected void onDraw(Canvas c) {
        super.onDraw(c);
        initializeIfNeeded();
        if (heroW == 0) return;
        float now=System.nanoTime()/1_000_000_000f;
        float dt=Math.min(0.04f, Math.max(0f, now-lastFrame));
        lastFrame=now;
        update(dt);
        drawBackground(c);
        drawCoins(c);
        drawHero(c);
        drawHud(c);
        if (!started) drawIntro(c);
        postInvalidateDelayed(16);
    }

    private void update(float dt) {
        if (!started) return;
        animationTime += dt;
        float moveSpeed=getWidth()*0.72f;
        if (movingLeft) heroX-=moveSpeed*dt;
        if (movingRight) heroX+=moveSpeed*dt;
        heroX=Math.max(leftLimit, Math.min(rightLimit, heroX));

        level=score/10+1;
        spawnTimer-=dt;
        float interval=Math.max(0.34f, 0.95f-(level-1)*0.055f);
        if (spawnTimer<=0) {
            float radius=Math.max(13f, getWidth()*0.025f);
            float x=radius+random.nextFloat()*(getWidth()-2*radius);
            float speed=getHeight()*(0.34f+(level-1)*0.045f);
            coins.add(new Coin(x, -radius, radius, speed, random.nextFloat()*6.28f));
            spawnTimer=interval*(0.72f+random.nextFloat()*0.55f);
        }

        RectF hero=heroBounds();
        Iterator<Coin> it=coins.iterator();
        while(it.hasNext()) {
            Coin coin=it.next();
            coin.y+=coin.speed*dt;
            coin.phase+=dt*5f;
            float closestX=Math.max(hero.left, Math.min(coin.x, hero.right));
            float closestY=Math.max(hero.top, Math.min(coin.y, hero.bottom));
            float dx=coin.x-closestX, dy=coin.y-closestY;
            if(dx*dx+dy*dy<coin.radius*coin.radius) {
                score++;
                level=score/10+1;
                it.remove();
            } else if(coin.y-coin.radius>getHeight()) it.remove();
        }
    }

    private RectF heroBounds() {
        return new RectF(heroX-heroW*0.34f, heroY-heroH*0.43f,
                heroX+heroW*0.34f, heroY+heroH*0.48f);
    }

    private void drawBackground(Canvas c) {
        float w=getWidth(), h=getHeight();
        c.drawColor(Color.rgb(104,202,250));
        p.setColor(Color.rgb(255,235,140)); c.drawCircle(w*0.82f,h*0.13f,w*0.075f,p);
        p.setColor(Color.WHITE);
        cloud(c,w*0.18f,h*0.17f,1f); cloud(c,w*0.56f,h*0.25f,0.72f);
        p.setColor(Color.rgb(105,190,115));
        c.drawOval(-w*0.2f,h*0.56f,w*0.55f,h*0.91f,p);
        c.drawOval(w*0.28f,h*0.52f,w*1.12f,h*0.91f,p);
        p.setColor(Color.rgb(74,176,91));
        c.drawRect(0,groundY,w,h,p);
        p.setColor(Color.rgb(48,137,69));
        c.drawRect(0,groundY,w,groundY+h*0.018f,p);
        p.setColor(Color.rgb(238,207,137));
        c.drawRect(0,groundY+h*0.018f,w,h,p);
        p.setColor(Color.rgb(220,185,116));
        for(int i=0;i<18;i++) c.drawCircle((i*97)%Math.max(1,(int)w),groundY+h*0.1f+(i%3)*h*0.035f,3,p);
    }

    private void cloud(Canvas c,float x,float y,float s) {
        c.drawCircle(x,y,22*s,p); c.drawCircle(x+22*s,y-9*s,27*s,p);
        c.drawCircle(x+49*s,y,20*s,p); c.drawRoundRect(x-2*s,y, x+66*s,y+18*s,10*s,10*s,p);
    }

    private void drawCoins(Canvas c) {
        for(Coin coin:coins) {
            float pulse=1f+0.07f*(float)Math.sin(coin.phase);
            p.setColor(Color.rgb(190,119,15));
            c.drawCircle(coin.x,coin.y,coin.radius*pulse,p);
            p.setColor(Color.rgb(255,202,35));
            c.drawCircle(coin.x,coin.y,coin.radius*0.82f*pulse,p);
            p.setColor(Color.rgb(255,238,133));
            c.drawOval(coin.x-coin.radius*0.23f,coin.y-coin.radius*0.62f,
                    coin.x+coin.radius*0.05f,coin.y+coin.radius*0.62f,p);
        }
    }

    // Original, simple pixel-art plumber hero drawn with canvas shapes (no external assets).
    private void drawHero(Canvas c) {
        float x=heroX, y=heroY, w=heroW, h=heroH;
        float bob=started && (movingLeft||movingRight) ? (float)Math.sin(animationTime*15f)*h*0.025f : 0;
        c.save(); c.translate(x,y+bob);
        p.setColor(Color.rgb(112,54,30));
        c.drawRoundRect(-w*.32f,h*.31f,-w*.04f,h*.47f,5,5,p);
        c.drawRoundRect(w*.04f,h*.31f,w*.32f,h*.47f,5,5,p);
        p.setColor(Color.rgb(35,91,205));
        c.drawRect(-w*.29f,-h*.02f,w*.29f,h*.34f,p);
        c.drawRect(-w*.33f,h*.02f,-w*.20f,h*.23f,p);
        c.drawRect(w*.20f,h*.02f,w*.33f,h*.23f,p);
        p.setColor(Color.rgb(255,211,45));
        c.drawCircle(-w*.17f,h*.10f,w*.035f,p); c.drawCircle(w*.17f,h*.10f,w*.035f,p);
        p.setColor(Color.rgb(244,181,125));
        c.drawRoundRect(-w*.25f,-h*.43f,w*.25f,h*.02f,8,8,p);
        c.drawCircle(0,-h*.29f,w*.27f,p);
        p.setColor(Color.rgb(255,255,255));
        c.drawCircle(w*.10f,-h*.31f,w*.045f,p);
        p.setColor(Color.rgb(35,35,35));
        c.drawCircle(w*.115f,-h*.31f,w*.022f,p);
        p.setColor(Color.rgb(105,49,26));
        c.drawRoundRect(-w*.08f,-h*.20f,w*.24f,-h*.11f,5,5,p);
        p.setColor(Color.rgb(213,35,43));
        c.drawRect(-w*.27f,-h*.57f,w*.27f,-h*.43f,p);
        c.drawRoundRect(-w*.34f,-h*.47f,w*.34f,-h*.40f,5,5,p);
        p.setColor(Color.rgb(255,255,255));
        c.drawCircle(w*.10f,-h*.50f,w*.035f,p);
        c.restore();
    }

    private void drawHud(Canvas c) {
        float w=getWidth(), h=getHeight();
        p.setColor(0xCC16345B);
        c.drawRoundRect(w*.045f,h*.025f,w*.955f,h*.105f,22,22,p);
        p.setColor(Color.WHITE); p.setTextAlign(Paint.Align.LEFT);
        p.setTypeface(android.graphics.Typeface.create("sans-serif-black",1));
        p.setTextSize(h*.032f);
        c.drawText("COINS  "+score,w*.085f,h*.078f,p);
        p.setTextAlign(Paint.Align.RIGHT);
        c.drawText("LEVEL  "+level,w*.915f,h*.078f,p);
        float progress=(score%10)/10f;
        p.setColor(0xFF294B69); c.drawRoundRect(w*.30f,h*.125f,w*.70f,h*.143f,8,8,p);
        p.setColor(0xFFFFD43B); c.drawRoundRect(w*.30f,h*.125f,w*(.30f+.40f*progress),h*.143f,8,8,p);
        p.setTypeface(android.graphics.Typeface.DEFAULT);
    }

    private void drawIntro(Canvas c) {
        float w=getWidth(), h=getHeight();
        p.setColor(0xB9001830); c.drawRoundRect(w*.09f,h*.34f,w*.91f,h*.60f,28,28,p);
        p.setColor(Color.WHITE); p.setTextAlign(Paint.Align.CENTER);
        p.setTypeface(android.graphics.Typeface.create("sans-serif-black",1));
        p.setTextSize(h*.045f); c.drawText("COIN CATCHER",w*.5f,h*.415f,p);
        p.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        p.setTextSize(h*.026f); c.drawText("Tap to start",w*.5f,h*.475f,p);
        p.setTypeface(android.graphics.Typeface.DEFAULT);
        p.setTextSize(h*.021f); c.drawText("Hold LEFT or RIGHT to move",w*.5f,h*.525f,p);
    }

    @Override public boolean onTouchEvent(MotionEvent e) {
        int action=e.getActionMasked();
        if(action==MotionEvent.ACTION_DOWN || action==MotionEvent.ACTION_POINTER_DOWN) {
            started=true;
        }
        if(action==MotionEvent.ACTION_UP || action==MotionEvent.ACTION_CANCEL) {
            movingLeft=false; movingRight=false;
            return true;
        }
        movingLeft=false; movingRight=false;
        for(int i=0;i<e.getPointerCount();i++) {
            if(action==MotionEvent.ACTION_POINTER_UP && i==e.getActionIndex()) continue;
            float x=e.getX(i);
            if(x<getWidth()*0.5f) movingLeft=true; else movingRight=true;
        }
        invalidate();
        return true;
    }
}
