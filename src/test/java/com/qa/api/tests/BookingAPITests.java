package com.qa.api.tests;


import static org.hamcrest.Matchers.*;

import com.qa.api.client.AuthClient;
import com.qa.api.client.BookingClient;

import com.qa.api.models.BookingData;
import com.qa.api.models.BookingDates;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.logging.Logger;
import io.restassured.response.Response;

public class BookingAPITests {
    private final BookingClient bookingClient=new BookingClient();

    @Test
    public void getAllBookings() {
        Response response=bookingClient.getAllBookings();


            response
            .then()
                //.log().body()
                .statusCode(200)
                .body("$", not(empty()))
                .body("bookingid", everyItem(instanceOf(Integer.class)))

        ;
        List<Integer> bookingIds =
                response
                        .jsonPath()
                        .getList("bookingid", Integer.class);

    //System.out.println("Booking IDs: " + bookingIds);

    int random= ThreadLocalRandom.current().nextInt(bookingIds.size());
    Integer bookingId = bookingIds.get(random);

    Response bookingResponse= bookingClient.getBookingById(bookingId);
    bookingResponse
            .then()
            .statusCode(200)
            .log().body()
            .body("$",not(empty()))
            .body("firstname",instanceOf(String.class))
            .body("lastname",instanceOf(String.class))
            .body("totalprice",instanceOf(Integer.class))
            .body("depositpaid",instanceOf(Boolean.class))
            .body("firstname",not(isEmptyOrNullString()))
            .body("lastname",not(isEmptyOrNullString()))
            .body("totalprice",greaterThanOrEqualTo(0))
            ;
    }

    @Test
    public void verifyAuthentication()
    {
        AuthClient authClient=new AuthClient();
        String token= authClient.getToken();
        System.out.println("Token received: "+!token.isEmpty());

        Assert.assertNotNull(token,"Token should not be null.");
        Assert.assertFalse(token.isBlank(),"Token should not be blank");

    }

    @Test
    public void bookingCrudWorkflow()
    {
        int bookingId=0;

        try {


        BookingDates bookingDates=new BookingDates(
                "2026-12-20",
                "2026-12-25"
        );
        BookingData booking = new BookingData(
                "David",
                "Smith",
                250,
                true,
                bookingDates,
                "Breakfast"
        );
        // 1. CREATE
        Response createResponse = bookingClient.createBooking(booking);

        createResponse
                .then()
                .statusCode(200)
                .body("bookingid",notNullValue());

         bookingId = createResponse
                .jsonPath()
                .getInt("bookingid");

        // 2. GET
        Response getBooking = bookingClient.getBookingById(bookingId);

        getBooking
                .then()
                .statusCode(200)
                .body("firstname",equalTo("David"));

        // 3. UPDATE

        BookingData updatedBooking = new BookingData(
                "John",
                "Smith",
                350,
                false,
                bookingDates,
                "Lunch"
        );

        Response putResponse = bookingClient.updateBooking(bookingId,updatedBooking);

        putResponse
                .then()
                .statusCode(200)
                .body("firstname",equalTo("John"));

        // 4. Partial Update
        Map<String,Object> updates=new HashMap<>();
        updates.put("firstname","Michael");

        Response patchResponse = bookingClient.partialUpdateBooking(bookingId,updates);

        patchResponse
                .then()
                .statusCode(200)
                .body("firstname",equalTo("Michael"));

        }
        finally {
            if(bookingId > 0) {

                // 5. Delete

                Response deleteResponse = bookingClient.deleteBooking(bookingId);

                deleteResponse
                        .then()
                        .statusCode(201);

                // 6. Verify Deletion
                Response deletedBookingResponse = bookingClient.getBookingById(bookingId);

                deletedBookingResponse
                        .then()
                        .statusCode(404);
            }
        }


    }
}
