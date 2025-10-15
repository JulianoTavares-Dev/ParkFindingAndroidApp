package com.example.assignmentthree;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for the Park data class.
 */
public class ParkTest {

    /**
     * Test #2: Verifies that the constructor correctly initializes a Park object
     * and that the getter methods return the correct values.
     */
    @Test
    public void constructor_and_getters_workCorrectly() {
        // Arrange: Create a Park object using the constructor.
        Park park = new Park("Hamilton Gardens", "Hamilton, NZ", -37.79, 175.30);

        // Assert: Check that each getter returns the value set in the constructor.
        assertEquals("Hamilton Gardens", park.getName());
        assertEquals("Hamilton, NZ", park.getAddress());
        assertEquals(-37.79, park.getLatitude(), 0.001); // The third parameter is a tolerance for comparing doubles.
        assertEquals(175.30, park.getLongitude(), 0.001);
    }

    /**
     * Test #3: Verifies that the setter methods correctly update the fields
     * of a Park object after it has been created.
     */
    @Test
    public void setters_updateFieldsCorrectly() {
        // Arrange: Create a Park object.
        Park park = new Park("Initial Name", "Initial Address", 0.0, 0.0);

        // Act: Use the setter methods to change the object's data.
        park.setName("Updated Name");
        park.setOpeningHours("9am - 5pm");
        park.setRating(4.5);
        park.setReviewCount(150);
        park.setPlaceId("ChIJ12345");

        // Assert: Check that the getters now return the new, updated values.
        assertEquals("Updated Name", park.getName());
        assertEquals("9am - 5pm", park.getOpeningHours());
        assertEquals(4.5, park.getRating(), 0.001);
        assertEquals(150, park.getReviewCount());
        assertEquals("ChIJ12345", park.getPlaceId());
    }
}


