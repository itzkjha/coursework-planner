package com.example.courseworkplanner.util;

import android.content.*;
import android.os.Handler;
import android.os.Looper;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.*;

/** One UI-bound callback, no service or polling. Application context owns the receiver. */
public final class DateRefreshController implements DefaultLifecycleObserver {
    public interface Scheduler {
        void post(Runnable callback,long delayMillis);
        void cancel(Runnable callback);
    }
    private final Context context;
    private final DateProvider clock;
    private final Runnable refresh;
    private final Scheduler scheduler;
    private boolean active;
    private final Runnable midnight=this::refreshAndSchedule;
    private final BroadcastReceiver receiver=new BroadcastReceiver() {
        @Override public void onReceive(Context context,Intent intent) {refreshAndSchedule();}
    };
    public DateRefreshController(Context context,DateProvider clock,Runnable refresh) {
        this(context,clock,refresh,new Scheduler() {
            private final Handler handler=new Handler(Looper.getMainLooper());
            public void post(Runnable callback,long delay) {handler.postDelayed(callback,delay);}
            public void cancel(Runnable callback) {handler.removeCallbacks(callback);}
        });
    }
    public DateRefreshController(Context context,DateProvider clock,Runnable refresh,Scheduler scheduler) {
        this.context=context.getApplicationContext();this.clock=clock;this.refresh=refresh;this.scheduler=scheduler;
    }
    @Override public void onStart(@NonNull LifecycleOwner owner) {
        if(active)return;
        active=true;
        IntentFilter filter=new IntentFilter();
        filter.addAction(Intent.ACTION_DATE_CHANGED);filter.addAction(Intent.ACTION_TIME_CHANGED);
        filter.addAction(Intent.ACTION_TIMEZONE_CHANGED);
        ContextCompat.registerReceiver(context,receiver,filter,ContextCompat.RECEIVER_EXPORTED);
        refreshAndSchedule();
    }
    /** Also testable with a controllable clock; real broadcasts use this same path. */
    public void refreshAndSchedule() {
        if(!active)return;
        scheduler.cancel(midnight);refresh.run();
        scheduler.post(midnight,DateUtils.millisUntilNextMidnight(clock));
    }
    @Override public void onStop(@NonNull LifecycleOwner owner) {
        if(!active)return;
        active=false;scheduler.cancel(midnight);context.unregisterReceiver(receiver);
    }
    @Override public void onDestroy(@NonNull LifecycleOwner owner) {onStop(owner);}
}
