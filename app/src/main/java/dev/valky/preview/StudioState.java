package dev.valky.preview;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Platform-independent preview state; no privileged system settings. */
public final class StudioState {
    public static final String[] FACES={"Apex Split","Starlight Glass","Canyon Puff","Moto 101 · Interleave","Moto 102 · Line Pill","Moto 103 · Date Crown","XMorph Fluid","XMorph Layered","Vogue Masthead","Glass Quad","Prism Contrast","Horizon Chrono","Monolith","Ink & Ember","Slender","Editorial Offset","Column"};
    public static final int[] FACE_WALL={0,1,2,3,0,3,5,4,4,1,0,3,0,4,3,2,3};
    public static final String[] WIDGETS={"Weather","Battery","Buds Pro","Alarm","Schedule","Activity"};
    public static final String[] VALUES={"24°","59%","84%","08:00","11:00","6.4k"};
    public static final String[] SHORTCUTS={"Flashlight","Camera","Do Not Disturb","Wallet","QR scanner","Device controls","Mute","Notes","None"};
    public int mode=0, face=1, wall=1, material=0, depth=0, opacity=100, widgetStyle=0, notification=0, left=0, right=1, aodStyle=0,activity=0,anchor=88,colorPreset=0;
    public boolean mediaPlaying=true; public float mediaProgress=.64f;
    public boolean aodClock=true,aodDate=true,aodWidgets=false,aodFingerprint=true,aodNotifications=true,aodWallpaper=false,liveBar=true,liveExpanded=false,expanded=false,editing=true,liveTime=false;
    public final List<Integer> widgets=new ArrayList<>(Arrays.asList(0,1));
    public final float[] x={180,180,180},y={250,148,250},size={1.06f,1f,1.06f},stretch={1,1,1};
    public void addWidget(int i){if(i>=0&&i<WIDGETS.length&&!widgets.contains(i)&&widgets.size()<4)widgets.add(i);}
    public void moveWidget(int from,int to){if(from>=0&&from<widgets.size()&&to>=0&&to<widgets.size()){Integer v=widgets.remove(from);widgets.add(to,v);}}
    public void removeWidget(int i){widgets.remove(Integer.valueOf(i));}
    public void move(float nx,float ny){x[mode]=clamp(nx,75,285);y[mode]=clamp(ny,115,420);}
    public void resize(float v){size[mode]=clamp(v,.45f,1.35f);}
    public void resetClock(){x[mode]=180;y[mode]=mode==1?148:250;size[mode]=mode==1?1f:1.06f;stretch[mode]=1;}
    public static float clamp(float v,float a,float b){return Math.min(b,Math.max(a,v));}
}
