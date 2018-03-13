package com.lifesensegroup.carin.view;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.os.Bundle;
import android.support.v4.content.LocalBroadcastManager;
import android.support.v7.app.AppCompatActivity;
import android.support.v7.widget.AppCompatImageView;
import android.text.style.LineBackgroundSpan;
import android.util.Log;
import android.util.Pair;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.lifesensegroup.carin.manager.SensorManagerNew;
import com.lifesensegroup.carin.util.Broadcast;
import com.prolificinteractive.materialcalendarview.CalendarDay;
import com.prolificinteractive.materialcalendarview.DayViewDecorator;
import com.prolificinteractive.materialcalendarview.DayViewFacade;
import com.prolificinteractive.materialcalendarview.MaterialCalendarView;
import com.prolificinteractive.materialcalendarview.format.TitleFormatter;
import com.prolificinteractive.materialcalendarview.spans.DotSpan;
import com.lifesensegroup.carin.R;
import com.lifesensegroup.carin.manager.CycleManager;
import com.lifesensegroup.carin.manager.DBManager;
import com.lifesensegroup.carin.manager.SettingsManager;
import com.lifesensegroup.carin.model.Cycle;
import android.text.style.StyleSpan;
import android.text.style.RelativeSizeSpan;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashSet;

import io.realm.Realm;
import io.realm.RealmResults;

public class CycleCalendar extends AppCompatActivity {

    private BroadcastReceiver broadcastReceiver;
    private IntentFilter intentFilter;

    private AppCompatImageView imgConnected;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_calendar);

        imgConnected = findViewById(R.id.imgConnected);

        MaterialCalendarView cal = findViewById(R.id.calendarView);
        cal.setShowOtherDates(MaterialCalendarView.SHOW_ALL);
        cal.setSelectionMode(MaterialCalendarView.SELECTION_MODE_NONE);
        cal.setArrowColor(R.color.lightViolet);
        cal.setTitleFormatter(new MonthFormatter(getApplicationContext()));
        cal.setHeaderTextAppearance(R.style.CalendarHeader);
        if(SettingsManager.getInstance().getLastCycleNumber() > 0) {
            Pair<Cycle, Realm> res = DBManager.getInstance().getCycle(getApplicationContext(), 1);
            Calendar calendar = CycleManager.getInstance().getCycleDate(getApplicationContext(), res.first, false);
            cal.setMinimumDate(calendar);
            res.second.close();
            calendar.add(Calendar.DAY_OF_MONTH, 86);
            cal.setMaximumDate(calendar);
            createDecorators(cal, getApplicationContext());
        }
        overrideFonts(this, findViewById(android.R.id.content));
    }

    @Override
    protected void onResume() {
        super.onResume();
        setConnectionStatusBroadcastReceiver();
        checkSensorConnectivity();
    }

    @Override
    protected void onPause() {
        super.onPause();
        LocalBroadcastManager.getInstance(this).unregisterReceiver(broadcastReceiver);
    }

    private void overrideFonts(final Context context, final View v) {
        try {
            if (v instanceof ViewGroup) {
                ViewGroup vg = (ViewGroup) v;
                for (int i = 0; i < vg.getChildCount(); i++) {
                    View child = vg.getChildAt(i);
                    overrideFonts(context, child);
                }
            } else if (v instanceof TextView ) {
                ((TextView) v).setTypeface(Typeface.createFromAsset(context.getAssets(), "fonts/FuturaStd-Bold.otf"));
            }
        } catch (Exception e) {
        }
    }

    // ToDo FRA: To test well, it crashes if I change date
    public void createDecorators(MaterialCalendarView cal, Context applicationContext){
        Calendar now = Calendar.getInstance();
        ArrayList<CalendarDay> past = new ArrayList<>();
        ArrayList<CalendarDay> present = new ArrayList<>();
        ArrayList<CalendarDay> future = new ArrayList<>();
        float density = this.getResources().getDisplayMetrics().density;
        boolean isPast = true;

        Pair<RealmResults<Cycle>, Realm> allCycles = DBManager.getInstance().getCycles(true, getApplicationContext());
        int cyclesStarted = allCycles.first.size();
        int middleCycleDay = CycleManager.getInstance().getDaysPerCycle() / 2;
        Pair<Cycle, Realm> res;
        Calendar cycleDate;

        // FRA: I cycle for every started cycle
        for(int cycle = 1; cycle <= cyclesStarted; cycle++){
            res = DBManager.getInstance().getCycle(getApplicationContext(), cycle);
            cycleDate = CycleManager.getInstance().getCycleDate(getApplicationContext(), res.first, false);
            res.second.close();
            // FRA: I cycle for every day of the cycle
            for(int day = 0; day <= CycleManager.getInstance().getDaysPerCycle(); day++) {
                if(day == middleCycleDay){
                    ArrayList<CalendarDay> labelDay = new ArrayList<>();
                    labelDay.add(new CalendarDay(cycleDate));
                    cal.addDecorator(new CycleDayDecorator(CycleDayDecorator.LABEL, labelDay, cycle, density, applicationContext));
                }
                if(isPast){
                    int dayCycle = cycleDate.get(Calendar.DAY_OF_MONTH);
                    int dayNow = now.get(Calendar.DAY_OF_MONTH);
                    if(dayCycle == dayNow){
                        int monthCycle = cycleDate.get(Calendar.MONTH);
                        int monthNow = now.get(Calendar.MONTH);
                        if(monthCycle == monthNow)
                            present.add(new CalendarDay(cycleDate));
                        isPast = false;
                    }
                    else
                        past.add(new CalendarDay(cycleDate));
                }else{
                    future.add(new CalendarDay(cycleDate));
                }
                cycleDate.add(Calendar.DAY_OF_MONTH, 1);
            }
        }
        ArrayList<CycleDayDecorator> decorators = new ArrayList<>();
        decorators.add(new CycleDayDecorator(CycleDayDecorator.PAST, past, density, applicationContext));
        if(!present.isEmpty()){
            decorators.add(new CycleDayDecorator(CycleDayDecorator.PRESENT, present, density, applicationContext));
        }
        decorators.add(new CycleDayDecorator(CycleDayDecorator.FUTURE, future, density, applicationContext));

        // FRA: Prepare the decorator for the current day
        OneDayDecorator oneDayDecorator = new OneDayDecorator();
        oneDayDecorator.setDate(new Date());
        cal.addDecorator(oneDayDecorator);

        // FRA: Prepare the decorator for the cycles
        cal.addDecorators(decorators);
    }


    public void settingsTapped(View view) {
        Intent i = new Intent(getBaseContext(), Settings.class);
        startActivity(i);
    }

    public void exitTapped(View view) {
        finish();
    }

    private void setConnectionStatusBroadcastReceiver(){
        broadcastReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                checkSensorConnectivity();
            }
        };
        intentFilter = new IntentFilter();
        intentFilter.addAction(Broadcast.CONNECTION_STATUS_CHANGED.name());
        LocalBroadcastManager.getInstance(this).registerReceiver(broadcastReceiver, intentFilter);
    }

    private void checkSensorConnectivity(){
        if(SensorManagerNew.getInstance().isConnected()){
            imgConnected.setVisibility(View.VISIBLE);
        } else {
            imgConnected.setVisibility(View.INVISIBLE);
        }
    }
}

class CycleDayDecorator implements DayViewDecorator {

    public static final int PAST = 0;
    public static final int PRESENT = 1;
    public static final int FUTURE = 2;
    public static final int LABEL = 3;
    private final int color;
    private final HashSet<CalendarDay> dates;
    private final Context applicationContext;
    private int type;
    private int cycleNumber = 0;
    private float density = 0;


    public CycleDayDecorator(int type, ArrayList<CalendarDay> dates, float density, Context applicationContext) {
        this.applicationContext = applicationContext;
        this.type = type;
        switch(type){
            case PAST:
                this.color = applicationContext.getResources().getColor(R.color.lifesense_light_purple);
                break;
            case PRESENT:
                this.color = applicationContext.getResources().getColor(R.color.lifesense_dark_purple);//Color.parseColor("#947D8F");
                break;
            case FUTURE:
                this.color = Color.LTGRAY;
                break;
            default:
                this.color = Color.BLACK;
                break;
        }
        this.density = density;
        this.dates = new HashSet<>(dates);
    }

    public CycleDayDecorator(int type, ArrayList<CalendarDay> dates, int cycleNumber, float density, Context applicationContext) {
        this.applicationContext = applicationContext;
        this.type = type;
        this.color = Color.BLACK;
        this.dates = new HashSet<>(dates);
        this.cycleNumber = cycleNumber;
        this.density = density;
    }

    @Override
    public boolean shouldDecorate(CalendarDay day) {
        return dates.contains(day);
    }

    @Override
    public void decorate(DayViewFacade view) {
        if(type == LABEL){
//            TextView cycleLabel = new TextView(applicationContext);
//            cycleLabel.setText("Cycle " + 1);
//            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
//            params.setMargins(0,0,0,10);
//            params.gravity = Gravity.CENTER;
//            cycleLabel.setLayoutParams(params);
            view.addSpan(new TextSpan(cycleNumber, density, applicationContext));
            return;
        }
        if(type == FUTURE){
            view.addSpan(new CircleSpan(12, color, density, true));
        }else {
            view.addSpan(new CircleSpan(12, color, density, false));
        }
    }
}

class CircleSpan extends DotSpan{
    /**
     * Default radius used
     */
    public static final float DEFAULT_RADIUS = 3;

    private final float radius;
    private final int color;
    private final boolean empty;
    private float density;

    public CircleSpan(float radius, int color, float density, boolean empty) {
        this.radius = radius;
        this.color = color;
        this.empty = empty;
        this.density = density;
    }

    @Override
    public void drawBackground(
            Canvas canvas, Paint paint,
            int left, int right, int top, int baseline, int bottom,
            CharSequence charSequence,
            int start, int end, int lineNum
    ) {
        int oldColor = paint.getColor();
        if (color != 0) {
            paint.setColor(color);
        }
        if(empty){
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(6);
        }
        canvas.drawCircle(((left + right) / 2), ((top + bottom) / 2), radius * density , paint);
        if(empty){
            paint.setStyle(Paint.Style.FILL);
            paint.setStrokeWidth(0);
        }else{
            oldColor = Color.WHITE;
        }
        paint.setColor(oldColor);

    }
}

/**
 * Span to draw a dot centered under a section of text
 */
class TextSpan implements LineBackgroundSpan {

    private int cycleNumber = 0;
    private int color = Color.LTGRAY;
    private float density;
    private Context context;


    public TextSpan(int cycleNumber, float density, Context context) {
        this.cycleNumber = cycleNumber;
        this.density = density;
        this.context = context;
    }

    public TextSpan(){

    }

    @Override
    public void drawBackground(
            Canvas canvas, Paint paint,
            int left, int right, int top, int baseline, int bottom,
            CharSequence charSequence,
            int start, int end, int lineNum
    ) {
        int oldColor = paint.getColor();
        if (color != 0) {
            paint.setColor(color);
        }
        canvas.drawText(context.getResources().getString(R.string.day) + " " + String.valueOf(cycleNumber), (left + 8*density), (top - 8*density),  paint);//26
        paint.setColor(oldColor);
    }
}

class MonthFormatter implements TitleFormatter{

    private Context applicationContext;

    public MonthFormatter(Context applicationContext) {
        this.applicationContext = applicationContext;
    }

    @Override
    public CharSequence format(CalendarDay day) {
        switch(day.getMonth()){
            case 0:
                return applicationContext.getResources().getString(R.string.january) + " " + day.getYear();
            case 1:
                return applicationContext.getResources().getString(R.string.february) + " " + day.getYear();
            case 2:
                return applicationContext.getResources().getString(R.string.march) + " " + day.getYear();
            case 3:
                return applicationContext.getResources().getString(R.string.april) + " " + day.getYear();
            case 4:
                return applicationContext.getResources().getString(R.string.may) + " " + day.getYear();
            case 5:
                return applicationContext.getResources().getString(R.string.june) + " "  + day.getYear();
            case 6:
                return applicationContext.getResources().getString(R.string.july) + " " + day.getYear();
            case 7:
                return applicationContext.getResources().getString(R.string.august) + " " + day.getYear();
            case 8:
                return applicationContext.getResources().getString(R.string.september) + " " + day.getYear();
            case 9:
                return applicationContext.getResources().getString(R.string.october) + " " + day.getYear();
            case 10:
                return applicationContext.getResources().getString(R.string.november) + " " + day.getYear();
            case 11:
                return applicationContext.getResources().getString(R.string.december) + " " + day.getYear();
            default:
                Log.d("Calendar", "Unknown month!");
                return "";
        }
    }
}

// FRA: Highlight the desired day (bold and slightly bigger)
class OneDayDecorator implements DayViewDecorator {

    private CalendarDay date;

    public OneDayDecorator() {
        date = CalendarDay.today();
    }

    @Override
    public boolean shouldDecorate(CalendarDay day) {
        return date != null && day.equals(date);
    }

    @Override
    public void decorate(DayViewFacade view) {
        view.addSpan(new StyleSpan(Typeface.BOLD));
        view.addSpan(new RelativeSizeSpan(1.1f));
    }

    public void setDate(Date date) {
        this.date = CalendarDay.from(date);
    }
}
