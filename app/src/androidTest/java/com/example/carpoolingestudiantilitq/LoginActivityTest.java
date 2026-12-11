package com.example.carpoolingestudiantilitq;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.carpoolingestudiantilitq.ui.LoginActivity;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class LoginActivityTest {

    @Rule
    public ActivityScenarioRule<LoginActivity> activityRule =
            new ActivityScenarioRule<>(LoginActivity.class);

    @Test
    public void testElementosVisiblesEnLogin() {
        onView(withId(R.id.tvFormTitle)).check(matches(isDisplayed()));
        onView(withId(R.id.btnSubmit)).check(matches(isDisplayed()));
        onView(withId(R.id.btnDemoConductor)).check(matches(isDisplayed()));
        onView(withId(R.id.btnDemoPasajero)).check(matches(isDisplayed()));
    }

    @Test
    public void testConmutarModoRegistro() {
        onView(withId(R.id.tvToggleMode)).perform(click());
        onView(withId(R.id.tvFormTitle)).check(matches(withText("Registro de Usuario ITQ")));
    }
}
