package com.lifesensegroup.carin.view;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.IntentFilter;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatImageButton;
import androidx.appcompat.widget.AppCompatImageView;
import android.text.style.LineBackgroundSpan;
import android.util.Log;
import android.view.View;

import com.google.android.gms.tasks.OnCompleteListener;
import com.lifesensegroup.carin.enumeration.ProfileInfo;
import com.lifesensegroup.carin.manager.ProfileManager;
import com.lifesensegroup.carin.model.App;
import com.lifesensegroup.carin.enumeration.Setting;
import com.mongodb.DBObject;
import com.mongodb.lang.NonNull;
import com.mongodb.stitch.android.core.auth.StitchUser;
import com.mongodb.stitch.core.auth.providers.anonymous.AnonymousCredential;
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
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.HashSet;
import java.util.List;

import io.realm.Sort;


import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;


import com.google.android.gms.tasks.Task;
import com.mongodb.stitch.android.core.Stitch;
import com.mongodb.stitch.android.core.StitchAppClient;
import com.mongodb.stitch.android.services.mongodb.remote.RemoteMongoClient;
import com.mongodb.stitch.android.services.mongodb.remote.RemoteMongoCollection;
import com.mongodb.stitch.core.internal.common.BsonUtils;
import java.util.ArrayList;
import java.util.List;
import org.bson.BsonObjectId;
import org.bson.BsonValue;
import org.bson.Document;
import org.bson.codecs.configuration.CodecRegistries;
import org.bson.types.ObjectId;
import org.json.JSONException;
import org.json.JSONObject;
import org.bson.Document;

import java.util.ArrayList;
import java.util.List;


import org.bson.Document;


import com.mongodb.client.FindIterable;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoCursor;
import com.mongodb.client.MongoDatabase;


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
        cal.setArrowColor(R.color.lightViolet);
        cal.setTitleFormatter(new MonthFormatter(getApplicationContext()));
        if(SettingsManager.getInstance().get(Setting.IntType.LastCycleNumber) > 0) {
            Cycle cycle = DBManager.instance.getCycle(1);
            Calendar date = Calendar.getInstance();
            date.setTime(cycle.getStartDate());
            cal.setMinimumDate(date);
            date.add(Calendar.DAY_OF_MONTH, 200);
            cal.setMaximumDate(date);
            createDecorators(cal, App.context());
        }





        StitchAppClient client = Stitch.getDefaultAppClient();
        client.getAuth().loginWithCredential(new AnonymousCredential()).addOnCompleteListener(new OnCompleteListener<StitchUser>() {
            @Override
            public void onComplete(@NonNull Task<StitchUser> task)
            {
                if (!task.isSuccessful()) {
                    Log.e("stitch", "Failed to log in!", task.getException());
                    return;
                }

                JSONObject jsonObject = new JSONObject();
                try {

                        jsonObject.put("email", SettingsManager.instance.get(Setting.StringType.Email));
                    jsonObject.put("name", null);
                    jsonObject.put("surname", null);
                    jsonObject.put("country", ProfileManager.instance.get(ProfileInfo.StringType.Country));
                    jsonObject.put("age", ProfileManager.instance.get(ProfileInfo.IntType.Age));
                    jsonObject.put("weight", ProfileManager.instance.get(ProfileInfo.IntType.Weight));
                    jsonObject.put("length", null);
                    jsonObject.put("children", null);
    //                jsonObject.put("urine_loss_period", ProfileManager.instance.get(ProfileInfo.HashMapStringBooleanType.UrineLossPeriod)?.let {
     //                       ProfileManager.UrineLossPeriod(it).toString() })
                    jsonObject.put("life_impact", null);
                    jsonObject.put("targetFibers", ProfileManager.instance.get(ProfileInfo.StringType.TargetFibers));
                } catch (JSONException e){
                e.printStackTrace();
            }

                Document emp1 = new Document();

                emp1.put("user_code", "BBF67A2E-7B89-46BB-8824-3814CC272E79");
                emp1.put("email", SettingsManager.instance.get(Setting.StringType.Email));
                emp1.put("name", "marc");
                emp1.put("surname", null);
                emp1.put("country", ProfileManager.instance.get(ProfileInfo.StringType.Country));
                emp1.put("age", ProfileManager.instance.get(ProfileInfo.IntType.Age));
                emp1.put("weight", ProfileManager.instance.get(ProfileInfo.IntType.Weight));
                emp1.put("length", null);
                emp1.put("children", null);

                emp1.put("life_impact", null);
                emp1.put("targetFibers", ProfileManager.instance.get(ProfileInfo.StringType.TargetFibers));




 //               DBObject jsonObject = new DBObject();
 //               try {
 //                   jsonObject.put("email", "email");
 //                   jsonObject.put("name", "name");
 //                   jsonObject.put("surname", "surname");
 //                   jsonObject.put("country", "nl");
 //                   jsonObject.put("age", 15);
 //                   jsonObject.put("weight",100);
 //                   jsonObject.put("length", null);
 //                   jsonObject.put("children", null);
 //                   jsonObject.put("urine_loss_period", 2);
 //                   jsonObject.put("life_impact", null);
 //                   jsonObject.put("targetFibers", "fibers");
 //               } catch (JSONException e) {
 //                   e.printStackTrace();
 //               }

   //             DBObject bson;
   //             bson.putAll(jsonObject)//;

   //             = (DBObject) JSON.parse( jsonObject );
   //             final Document doc = new Document(jsonObject);

              //  client.callFunction("sum", Arrays.asList(3, 4), BsonValue.class)

                  client.callFunction("AddData",Arrays.asList("",emp1),BsonValue.class)
                        .addOnCompleteListener(new OnCompleteListener<BsonValue>()
                        {
                            @Override
                            public void onComplete(@NonNull final Task<BsonValue> task) {
                                if (task.isSuccessful()) {
                                    Log.d("stitch", String.format("%s", task.getResult())); // Output: 7
                                } else {
                                    Log.e("stitch", "Error calling function:", task.getException());
                                }
                            }
                        }                    );
            }
        }                                                                                 );
    }

    // ToDo FRA: To test well, it crashes if I change date
    public void createDecorators(MaterialCalendarView cal, Context applicationContext){
        Calendar now = Calendar.getInstance();
        ArrayList<CalendarDay> past = new ArrayList<>();
        ArrayList<CalendarDay> present = new ArrayList<>();
        ArrayList<CalendarDay> future = new ArrayList<>();
        float density = this.getResources().getDisplayMetrics().density;
        boolean isPast = true;

        List<Cycle> cycles = DBManager.instance.getCycles(Sort.ASCENDING);
        int middleCycleDay = CycleManager.DAYS_PER_CYCLE / 2;

        Calendar cycleDate = Calendar.getInstance();

        for (Cycle cycle : cycles){
            cycleDate.setTime(cycle.getStartDate());
            for (int day = 0; day <= CycleManager.DAYS_PER_CYCLE; day++){
                if (day == middleCycleDay){
                    ArrayList<CalendarDay> labelDay = new ArrayList<>();
                    labelDay.add(new CalendarDay(cycleDate));
                    cal.addDecorator(new CycleDayDecorator(CycleDayDecorator.LABEL, labelDay, cycle.getNumber(), density, App.context()));
                }
                if (isPast){
                    int dayCycle = cycleDate.get(Calendar.DAY_OF_MONTH);
                    int dayNow = now.get(Calendar.DAY_OF_MONTH);
                    if(dayCycle == dayNow){
                        int monthCycle = cycleDate.get(Calendar.MONTH);
                        int monthNow = now.get(Calendar.MONTH);
                        if(monthCycle == monthNow)
                            present.add(new CalendarDay(cycleDate));
                        isPast = false;
                    } else
                        past.add(new CalendarDay(cycleDate));
                } else {
                    future.add(new CalendarDay(cycleDate));
                }
                //cycleDate.add(Calendar.DAY_OF_MONTH, 1);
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

        canvas.drawText(String.format(context.getResources().getString(R.string.day), cycleNumber), (left + 8 * density), (top - 8 * density), paint);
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
