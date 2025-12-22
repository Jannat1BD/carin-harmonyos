package com.lifesensegroup.carin.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.style.LineBackgroundSpan;
import android.text.style.RelativeSizeSpan;
import android.text.style.StyleSpan;
import android.util.Log;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatImageButton;

import com.lifesensegroup.carin.R;
import com.lifesensegroup.carin.enumeration.Setting;
import com.lifesensegroup.carin.manager.CycleManager;
import com.lifesensegroup.carin.manager.SettingsManager;
import com.lifesensegroup.carin.model.Appl;
import com.lifesensegroup.carin.model.Cycle;
import com.lifesensegroup.carin.util.ObjectBoxManager;
import com.prolificinteractive.materialcalendarview.CalendarDay;
import com.prolificinteractive.materialcalendarview.DayViewDecorator;
import com.prolificinteractive.materialcalendarview.DayViewFacade;
import com.prolificinteractive.materialcalendarview.MaterialCalendarView;
import com.prolificinteractive.materialcalendarview.format.TitleFormatter;
import com.prolificinteractive.materialcalendarview.spans.DotSpan;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashSet;
import java.util.List;

public class CycleCalendar extends AppCompatActivity {

    private AppCompatImageButton btnClose;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_calendar);

        btnClose = findViewById(R.id.btnClose);
        btnClose.setOnClickListener((view) -> finish());

        MaterialCalendarView cal = findViewById(R.id.calendarView);
        cal.setShowOtherDates(MaterialCalendarView.SHOW_ALL);
        cal.setSelectionMode(MaterialCalendarView.SELECTION_MODE_NONE);
        cal.setTitleFormatter(new MonthFormatter(getApplicationContext()));

        // Match old code exactly - use Calendar objects for setMinimumDate/setMaximumDate
        if(SettingsManager.getInstance().get(Setting.IntType.LastCycleNumber) > 0) {
            // Get cycle 1 from ObjectBox (matches old DBManager.instance.getCycle(1))
            Cycle cycle = ObjectBoxManager.getCycleByNumber(1);
            if (cycle != null && cycle.getStartDate() != null) {
                Calendar date = Calendar.getInstance();
                date.setTime(cycle.getStartDate());

                // Version 1.2.0 uses Calendar objects, not CalendarDay
                cal.setMinimumDate(date);

                date.add(Calendar.DAY_OF_MONTH, 200);
                cal.setMaximumDate(date);

                createDecorators(cal, Appl.context());

                Log.d("CycleCalendar", "Set calendar range: start=" + cycle.getStartDate() +
                        ", end=" + date.getTime());
            } else {
                Log.e("CycleCalendar", "Cycle 1 not found or has no start date!");
                // Fallback to current date if no start date
                Calendar now = Calendar.getInstance();
                cal.setMinimumDate(now);
                now.add(Calendar.DAY_OF_MONTH, 200);
                cal.setMaximumDate(now);
                createDecorators(cal, Appl.context());
            }
        } else {
            // If no cycles exist, create a default range
            Log.d("CycleCalendar", "No cycles found, using default date range");
            Calendar now = Calendar.getInstance();
            cal.setMinimumDate(now);
            now.add(Calendar.DAY_OF_MONTH, 200);
            cal.setMaximumDate(now);
            createDecorators(cal, Appl.context());
        }
    }

    // FIXED: Correct date classification logic - each day is evaluated individually
    public void createDecorators(MaterialCalendarView cal, Context applicationContext) {
        Calendar now = Calendar.getInstance();
        ArrayList<CalendarDay> past = new ArrayList<>();
        ArrayList<CalendarDay> present = new ArrayList<>();
        ArrayList<CalendarDay> future = new ArrayList<>();
        float density = this.getResources().getDisplayMetrics().density;

        // Get cycles from ObjectBox
        List<Cycle> cycles = ObjectBoxManager.getCyclesSortedByNumber(true);
        Log.d("CycleCalendar", "createDecorators: Processing " + cycles.size() + " cycles");
        int middleCycleDay = CycleManager.DAYS_PER_CYCLE / 2;

        // Get today's date components for comparison
        int currentYear = now.get(Calendar.YEAR);
        int currentMonth = now.get(Calendar.MONTH);
        int currentDay = now.get(Calendar.DAY_OF_MONTH);

        for (Cycle cycle : cycles) {
            if (cycle.getStartDate() == null) {
                Log.w("CycleCalendar", "Skipping cycle #" + cycle.getNumber() + " (no start date)");
                continue;
            }

            Calendar cycleDate = Calendar.getInstance();
            cycleDate.setTime(cycle.getStartDate());

            for (int day = 0; day <= CycleManager.DAYS_PER_CYCLE; day++) {
                CalendarDay calendarDay = CalendarDay.from(cycleDate);

                // Log for debugging
                Log.d("CycleCalendar", "Processing: " + cycleDate.getTime() +
                        " vs Today: " + now.getTime());

                // Add label for middle day of each cycle
                if (day == middleCycleDay) {
                    ArrayList<CalendarDay> labelDay = new ArrayList<>();
                    labelDay.add(calendarDay);
                    Long cycleNum = cycle.getNumber();
                    int cycleNumberInt = (cycleNum != null) ? cycleNum.intValue() : 0;
                    cal.addDecorator(new CycleDayDecorator(CycleDayDecorator.LABEL, labelDay,
                            cycleNumberInt, density, Appl.context()));
                }

                // FIXED: Proper date comparison - each day is evaluated independently
                int year = cycleDate.get(Calendar.YEAR);
                int month = cycleDate.get(Calendar.MONTH);
                int dayOfMonth = cycleDate.get(Calendar.DAY_OF_MONTH);

                if (year == currentYear && month == currentMonth && dayOfMonth == currentDay) {
                    // This is today
                    present.add(calendarDay);
                    Log.d("CycleCalendar", "Marked as PRESENT: " + cycleDate.getTime());
                } else if (cycleDate.before(now)) {
                    // This is in the past (before today)
                    past.add(calendarDay);
                    Log.d("CycleCalendar", "Marked as PAST: " + cycleDate.getTime());
                } else {
                    // This is in the future (after today)
                    future.add(calendarDay);
                    Log.d("CycleCalendar", "Marked as FUTURE: " + cycleDate.getTime());
                }

                // Move to next day
                cycleDate.add(Calendar.DAY_OF_MONTH, 1);
            }
        }

        Log.d("CycleCalendar", "Classification results - Past: " + past.size() +
                ", Present: " + present.size() + ", Future: " + future.size());

        ArrayList<CycleDayDecorator> decorators = new ArrayList<>();
        decorators.add(new CycleDayDecorator(CycleDayDecorator.PAST, past, density, applicationContext));
        if (!present.isEmpty()) {
            decorators.add(new CycleDayDecorator(CycleDayDecorator.PRESENT, present, density, applicationContext));
        }
        decorators.add(new CycleDayDecorator(CycleDayDecorator.FUTURE, future, density, applicationContext));

        // Highlight current day with OneDayDecorator
        OneDayDecorator oneDayDecorator = new OneDayDecorator();
        oneDayDecorator.setDate(new Date());
        cal.addDecorator(oneDayDecorator);

        // Add all decorators to calendar
        cal.addDecorators(decorators);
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
    private final int type;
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
                this.color = applicationContext.getResources().getColor(R.color.lifesense_dark_purple);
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
    private final float density;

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
    private final int color = Color.LTGRAY;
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

        canvas.drawText(String.format(context.getResources().getString(R.string.day), cycleNumber),
                (left + 8 * density), (top - 8 * density), paint);
        paint.setColor(oldColor);
    }
}

class MonthFormatter implements TitleFormatter{

    private final Context applicationContext;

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

// Highlight the desired day (bold and slightly bigger)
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
        // For version 1.2.0, CalendarDay.from() accepts Date
        this.date = CalendarDay.from(date);
    }
}