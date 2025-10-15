package com.example.assignmentthree;

import android.content.Context;
import android.content.Intent;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.espresso.Espresso;
import androidx.test.espresso.assertion.ViewAssertions;
import androidx.test.espresso.matcher.ViewMatchers;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Instrumented test to verify that ParkDetailActivity correctly receives
 * and displays data passed to it via an Intent.
 */
@RunWith(AndroidJUnit4.class)
public class DetailActivityIntentTest {

    // This static method creates the intent we want to test.
    // It simulates what MapActivity would do when a marker is clicked.
    static Intent createTestIntent() {
        Context targetContext = ApplicationProvider.getApplicationContext();
        Intent intent = new Intent(targetContext, ParkDetailActivity.class);
        // Put some sample data into the intent.
        intent.putExtra("PLACE_ID", "TEST_PLACE_ID");
        intent.putExtra("PARK_NAME", "Test Park Name");
        return intent;
    }

    // Use the custom intent to launch the ParkDetailActivity.
    @Rule
    public ActivityScenarioRule<ParkDetailActivity> activityRule =
            new ActivityScenarioRule<>(createTestIntent());

    /**
     * Checks if the park name passed in the intent is correctly displayed
     * in the parkNameTextView on the detail screen.
     */
    @Test
    public void parkName_isDisplayedFromIntent() {
        // Find the TextView and check if it displays the name we passed in our intent.
        Espresso.onView(ViewMatchers.withId(R.id.parkNameTextView))
                .check(ViewAssertions.matches(ViewMatchers.withText("Test Park Name")));
    }
}

