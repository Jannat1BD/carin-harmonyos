package com.lifesensegroup.carin.util;
import com.lifesensegroup.carin.manager.DBManager;
import com.lifesensegroup.carin.util.Utils;


import java.util.Date;

public class SensorEventOLD {


        public  String  EventType;
        public  long    epochTime;
        public  int     quantity = -1;
        public  int     activity = -1;
        public  Date    date;

//        private Long getEventDate(String sensorDateString){
//                return DBManager.instance.getLastCycle().getStartDate().getTime() + Utils.INSTANCE.getMillisFromDateStringHMS(sensorDateString);
 //       }
 //       private Date getStartDate() {
//                return DBManager.instance.getLastCycle().getStartDate();
//        }

        public void SensorEvent()  // constructor
        {
                //jsonObject = new JSONObject();  // TODO: input text from sensor is JSON, just make a json object from it ??
        }

        public boolean Add(String sensorInputString)
        {
                boolean ret = false;

                try {
                        String key = sensorInputString.split(":")[0];
                        String value = sensorInputString.split(":")[1];
                        value = value.replace("\"", "");
                        value = value.replace("}","");

                        if (key.contains("EVENT")) {

                            EventType = value;
                        }

                        if (key.contains("TMR")) {
                                //String timerString = value.split("\"")[3];

                                try {
                                        epochTime = Long.parseLong(value, 10);
                                        if (epochTime < 1535708025) // before aug 2018
                                        {
                                                // probably the set timer was not send to the sensor
                                                // so get current time and add the second
                                                long epoch2 = SensorManagerExternals.getStartDate().getTime() / 1000;
                                                epochTime = epochTime + epoch2;
                                        }

                                        date = new Date(epochTime * 1000L);
                                } catch (Exception e) {
                                        date = new Date(SensorManagerExternals.getEventDate(value));
                                }
                        }

                        if (key.contains("QTY")) {
                                quantity = Integer.parseInt(value);
                        }

                        if (key.contains("ACT")) {
                                activity = Integer.parseInt(value);
                        }

                        ret = true;
                }catch(Exception e)
                {
                        e.printStackTrace();
                }

                return ret;
        }


}
