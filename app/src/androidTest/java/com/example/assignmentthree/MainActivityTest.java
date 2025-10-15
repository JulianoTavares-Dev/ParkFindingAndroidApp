package com.example.assignmentthree;

import androidx.test.espresso.Espresso;
import androidx.test.espresso.action.ViewActions;
import androidx.test.espresso.assertion.ViewAssertions;
import androidx.test.espresso.matcher.ViewMatchers;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Instrumented test for the MainActivity.
 * This test verifies UI interactions and navigation.
 */
@RunWith(AndroidJUnit4.class)
public class MainActivityTest {

    // This rule launches the MainActivity before each test.
    @Rule
    public ActivityScenarioRule<MainActivity> activityRule =
            new ActivityScenarioRule<>(MainActivity.class);

    /**
     * Tests that clicking the 'Start' button successfully navigates
     * the user to the MapActivity.
     */
    @Test
    public void startButton_navigatesToMapActivity() {
        // Find the button with the ID "startButton" and perform a click on it.
        Espresso.onView(ViewMatchers.withId(R.id.startButton))
                .perform(ViewActions.click());

        // After the click, check if a view with the ID "map" is now displayed.
        // The "map" ID is unique to our MapActivity layout, so if it's visible,
        // we know the navigation was successful.
        Espresso.onView(ViewMatchers.withId(R.id.map))
                .check(ViewAssertions.matches(ViewMatchers.isDisplayed()));
    }
}


