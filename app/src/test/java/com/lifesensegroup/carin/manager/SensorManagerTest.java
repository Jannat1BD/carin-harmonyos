package com.lifesensegroup.carin.manager;


import com.lifesensegroup.carin.enumeration.DBEntryType;
import com.lifesensegroup.carin.util.SensorManagerExternals;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

import java.util.Date;

import static com.google.common.truth.Truth.assertThat;
import static com.google.common.truth.Truth.assertWithMessage;


// for assertions on Java 8 types
//import static com.google.common.truth.Truth8.assertThat;


//doAnswer(new Answer() {
//public Object answer(InvocationOnMock invocation) {
//        // make the changes you need here
//        }})
//        .when(mock).someMethod();

public class SensorManagerTest {

    @Before
    public void setUp() throws Exception {
        SensorManager.getInstance().setTestMode();
        SensorManager.getInstance().sensorEvent = null;
        SensorManagerExternals.resetTestVars();
    }

    @After
    public void tearDown() throws Exception {
    }

    @Test
    public void SensorManager_processSensorInput_detect_leaks() {

        // event 1 is there so start reading this out

        SensorManager.getInstance().processSensorInput("{\"CUR_EVT\":1}");
        int i = SensorManagerExternals.getExpectedEvent();
        assertThat(i).isEqualTo(1);
        assertThat(SensorManager.getInstance().sensorEvent).isNotEqualTo(null);          // empty event should be created by now

        // suddenly event 2 is there but we are still busy with event 1
        SensorManager.getInstance().processSensorInput("{\"CUR_EVT\":2}");                            // we didn't read out event 1 so Expected evt should not change
        i = SensorManagerExternals.getExpectedEvent();
        assertThat(i).isEqualTo(1);                                                        // readout event should still be  1
        assertThat(SensorManager.getInstance().sensorEvent.EventType).isEqualTo(null);     // event should still be empty

        // normal readout of event 1
        SensorManager.getInstance().processSensorInput("{\"EVENT\":\"LEAK\"}");                       // we asked for event1 so here comes the leak
        i = SensorManagerExternals.getExpectedEvent();
        assertThat(i).isEqualTo(1);                                                        // readout event should still be  1
        assertThat(SensorManager.getInstance().sensorEvent.EventType).isEqualTo("LEAK");   // event type should be leak

        SensorManager.getInstance().processSensorInput("{\"TMR\":60}");                                // timer value of 0 should be translated to current date/time + 1 minute
        i = SensorManagerExternals.getExpectedEvent();
        assertThat(i).isEqualTo(1);                                                        // readout event should still be  1
        long epoch = System.currentTimeMillis()/1000;                                               // check date and time
        epoch += 60;
        Date date = new Date(epoch * 1000L);
        assertThat(SensorManager.getInstance().sensorEvent.date).isEqualTo(date);                   // check date

        SensorManager.getInstance().processSensorInput("{\"QTY\":10}");                               // Qty of 10 should result in a drop (trickle is 1 !?)  TODO: change this
        assertThat(SensorManager.getInstance().sensorEvent.quantity).isEqualTo(10);

        SensorManager.getInstance().processSensorInput("{\"ACT\":24}");
        assertThat(SensorManager.getInstance().sensorEvent.activity).isEqualTo(24);

        SensorManager.getInstance().processSensorInput("{\"TEST\":112}");                              // Maybe in the future there is extra data in an event for now just ignore it.
        assertThat(SensorManager.getInstance().sensorEvent.activity).isEqualTo(24);

        // everything is readout, so now the data is saved
        SensorManager.getInstance().processSensorInput("{\"CUR_EVT\":2}");                            // readout finished because we get cur_evt again
        i = SensorManagerExternals.getExpectedEvent();
        assertThat(i).isEqualTo(2);                                                        // readout event should be 2 now
        assertThat(SensorManager.getInstance().sensorEvent.EventType).isEqualTo(null);     // event type is empty again
        assertThat(SensorManagerExternals.currentDate).isEqualTo(date);                             // check what was going to the database
        assertThat(SensorManagerExternals.currentEventType).isEqualTo(DBEntryType.Leak);
        assertThat(SensorManagerExternals.currentLeakAmount).isEqualTo(1);                 // should be 10 but they are mixed up so for compatible reason leaved it for now TODO: change
        assertThat(SensorManagerExternals.currentActivity).isEqualTo(24);

        SensorManager.getInstance().processSensorInput("{\"EVENT\":\"DRY\"}");                        // we asked for event1 so here comes the leak
        i = SensorManagerExternals.getExpectedEvent();
        assertThat(i).isEqualTo(2);                                                        // readout event should still be  2
        assertThat(SensorManager.getInstance().sensorEvent.EventType).isEqualTo("DRY");    // event type should be leak

        SensorManager.getInstance().processSensorInput("{\"TMR\":1541517107}");                       // Tuesday, November 6, 2018 3:10:37 PM
        date = new Date(1541517107* 1000L);
        assertThat(SensorManager.getInstance().sensorEvent.date).isEqualTo(date);

        SensorManager.getInstance().processSensorInput("{\"CUR_EVT\":2}");                            // readout finished because we get cur_evt again
        assertThat(SensorManagerExternals.currentDate).isEqualTo(date);                             // check what was going to the database
        assertThat(SensorManagerExternals.currentEventType).isEqualTo(DBEntryType.Dry);

    }

    @Test
    public void SensorManager_processSensorInput_check_FW() {
        assertThat(SensorManagerExternals.fwVersion).isEqualTo(0);
        SensorManager.getInstance().processSensorInput("0x106");
        assertThat(SensorManagerExternals.fwVersion).isEqualTo(262);
    }


}