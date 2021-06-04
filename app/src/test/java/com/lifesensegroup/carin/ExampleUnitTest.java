//package com.lifesensegroup.carin;
//
////package io.realm.examples.unittesting;
//
//import org.junit.Before;
//import org.junit.Rule;
//import org.junit.Test;
//import org.junit.runner.RunWith;
//import org.mockito.Mockito;
//import org.powermock.api.mockito.PowerMockito;
//import org.powermock.core.classloader.annotations.PowerMockIgnore;
//import org.powermock.core.classloader.annotations.PrepareForTest;
//import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
//import org.powermock.modules.junit4.rule.PowerMockRule;
//import org.robolectric.RobolectricTestRunner;
//import org.robolectric.annotation.Config;
//
//import io.realm.Realm;
////import io.realm.examples.unittesting.model.Dog;
////import io.realm.examples.unittesting.repository.DogRepository;
////import io.realm.examples.unittesting.repository.DogRepositoryImpl;
//import io.realm.log.RealmLog;
//
//import static org.hamcrest.CoreMatchers.is;
//import static org.junit.Assert.assertThat;
//import static org.mockito.Mockito.mock;
//import static org.mockito.Mockito.verify;
//import static org.mockito.internal.verification.VerificationModeFactory.times;
//import static org.powermock.api.mockito.PowerMockito.doCallRealMethod;
//import static org.powermock.api.mockito.PowerMockito.mockStatic;
//import static org.powermock.api.mockito.PowerMockito.when;
//
//import static org.junit.Assert.*;
//
//import android.os.Build;
//
//import com.lifesensegroup.carin.model.Drink;
//import com.lifesensegroup.carin.model.Leak;
//
//
//@RunWith(RobolectricTestRunner.class)
//@PowerMockIgnore({"org.mockito.*", "org.robolectric.*", "android.*", "org.powermock.*", "androidx.*"})
//@SuppressStaticInitializationFor("io.realm.internal.Util")
//@PrepareForTest({Realm.class, RealmLog.class})
//@Config(manifest=Config.NONE)
//
//// TODO: this is using a mock of an actual system, so it cannot be considered a unit test. Either should be deleted or moved to androidTest part where the instrumented tests are performed
//public class ExampleUnitTest {
//    @Rule
//    public PowerMockRule rule = new PowerMockRule();
//    Realm mockRealm;
//
//    @Before
//    public void setup() {
//        mockStatic(RealmLog.class);
//        mockStatic(Realm.class);
//
//        Realm mockRealm = PowerMockito.mock(Realm.class);
//
//        when(Realm.getDefaultInstance()).thenReturn(mockRealm);
//        this.mockRealm = mockRealm;
//    }
//
//    @Test
//    public void shouldBeAbleToGetDefaultInstance() {
//        assertThat(Realm.getDefaultInstance(), is(mockRealm));
//    }
//
//    @Test
//    public void shouldBeAbleToMockRealmMethods() {
//        when(mockRealm.isAutoRefresh()).thenReturn(true);
//        assertThat(mockRealm.isAutoRefresh(), is(true));
//
//        when(mockRealm.isAutoRefresh()).thenReturn(false);
//        assertThat(mockRealm.isAutoRefresh(), is(false));
//    }
//
//    @Test
//    public void addition_isCorrect() throws Exception {
//        assertEquals(4, 2 + 2);
//    }
//
//    @Test
//    public void shouldBeAbleToCreateARealmObject() {
//        Leak leak = new Leak();
//        when(mockRealm.createObject(Leak.class)).thenReturn(leak);
//
//        Leak output = mockRealm.createObject(Leak.class);
//
//        assertThat(output, is(leak));
//    }
//
//    @Test
//    public void shouldVerifyThatLeakWasCreated() {
//        doCallRealMethod().when(mockRealm).executeTransaction(Mockito.any(Realm.Transaction.class));
//
//        Leak leak = mock(Leak.class);
//        when(mockRealm.createObject(Leak.class)).thenReturn(leak);
//
//        // WIP
//    }
//}