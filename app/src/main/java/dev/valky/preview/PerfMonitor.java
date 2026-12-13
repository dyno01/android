package dev.valky.preview;

import android.app.Activity;
import android.os.*;
import android.view.*;
import java.util.Arrays;
import java.util.Locale;

/** Actual Window FrameMetrics; frame rate is render throughput, not refresh rate or SystemUI FPS. */
final class PerfMonitor {
    private final Activity activity;private HandlerThread worker;private final long[] times=new long[180];private int n=0,pos=0,frames=0,dropped=0;private long last=SystemClock.elapsedRealtime();
    private final Window.OnFrameMetricsAvailableListener listener=(window,m,drop)->{long ns=m.getMetric(FrameMetrics.TOTAL_DURATION);if(ns<=0)return;synchronized(this){times[pos]=ns;pos=(pos+1)%times.length;n=Math.min(n+1,times.length);frames++;dropped+=drop;}};
    PerfMonitor(Activity a){activity=a;}
    void start(){if(worker!=null)return;worker=new HandlerThread("Valky-FrameMetrics");worker.start();activity.getWindow().addOnFrameMetricsAvailableListener(listener,new Handler(worker.getLooper()));}
    void stop(){if(worker==null)return;activity.getWindow().removeOnFrameMetricsAvailableListener(listener);worker.quitSafely();worker=null;}
    String summary(){long now=SystemClock.elapsedRealtime();long[] values;int count,loss;float hz=activity.getWindowManager().getDefaultDisplay().getRefreshRate();synchronized(this){values=Arrays.copyOf(times,n);count=frames;frames=0;loss=dropped;dropped=0;}float seconds=Math.max(.1f,(now-last)/1000f);last=now;Arrays.sort(values);float p50=values.length==0?0:values[values.length/2]/1e6f,p95=values.length==0?0:values[Math.min(values.length-1,(int)(values.length*.95f))]/1e6f;long budget=(long)(1e9/Math.max(1,hz));int late=0;for(long x:values)if(x>budget)late++;float pct=values.length==0?0:late*100f/values.length;return String.format(Locale.US,"%.0f Hz display  ·  %.1f frames/s\nP50 %.1f ms  ·  P95 %.1f ms\nOver budget %.0f%%  ·  PSS %.1f MB%s",hz,count/seconds,p50,p95,pct,Debug.getPss()/1024f,loss>0?"\nMetrics dropped: "+loss:"");}
}
