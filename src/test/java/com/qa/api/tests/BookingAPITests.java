package com.qa.api.tests;


import static org.hamcrest.Matchers.*;

import com.qa.api.client.AuthClient;
import com.qa.api.client.BookingClient;
import com.qa.api.config.APIConfig;
import com.qa.api.models.BookingData;
import com.qa.api.models.BookingDates;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.logging.Logger;

import io.restassured.response.Response;
import io.restassured.http.ContentType;
import org.testng.annotations.DataProvider;
import org.testng.annotations.AfterMethod;

public class BookingAPITests {
    private final BookingClient bookingClient = new BookingClient();
    private static final int NON_EXISTENT_BOOKING_ID = 999999999;
    private final List<Integer> createdBookingIds = new ArrayList<>();
    private final AuthClient authClient = new AuthClient();
    public void registerBookingIdforCleanup(int bookingId)
    {
        createdBookingIds.add(bookingId);
    }

    @DataProvider(name="bookingData")
    public Object[][] bookingData()
    {
        return new Object[][]{
                {
                    new BookingData(
                            "John", "Smith", 250, true,
                        new BookingDates("2026-12-20", "2026-12-25"),
                        "Breakfast"
                    )
                },
                {
                    new BookingData(
                            "David", "Brown", 350, false,
                            new BookingDates("2026-12-21", "2026-12-26"),
                            "Lunch"
                    )
                },
                {
                    new BookingData(
                            "Martin", "Scott", 450, true,
                            new BookingDates("2026-12-22", "2026-12-27"),
                            "Dinner"
                    )
                }

        };
    }

    @DataProvider(name="invalidCredentials")
    public Object[][] invalidCredentials(){
        return new Object[][]{
                {"wronguser","password123"},
                {"admin","wrongpassword"},
                {"wronguser","wrongpassword"}
        };
    }

    // CREATE MULTIPLE BOOKING USING DATA PROVIDER
    @Test(dataProvider ="bookingData")
    public void createBookingWithMultipleDatasets(BookingData bookingData)
    {
        Response createResponse = bookingClient.createBooking(bookingData);

        createResponse
                .then()
                .statusCode(200)
                .body("bookingid",notNullValue())
                .body("bookingid",greaterThan(0))
                .body("booking.firstname",equalTo(bookingData.getFirstname()))
                .body("booking.lastname",equalTo(bookingData.getLastname()))
                .body("booking.totalprice",equalTo(bookingData.getTotalprice()))
                .body("booking.depositpaid",equalTo(bookingData.isDepositpaid()))
                .body("booking.bookingdates.checkin",equalTo(bookingData.getBookingdates().getCheckin()))
                .body("booking.bookingdates.checkout",equalTo(bookingData.getBookingdates().getCheckout()))
                .body("booking.additionalneeds",equalTo(bookingData.getAdditionalneeds()))
                ;
        int bookingId = createResponse.jsonPath().getInt("bookingid");
        registerBookingIdforCleanup(bookingId);
    }

    @AfterMethod
    public void cleanUpTestData()
    {
        for(Integer id:createdBookingIds)
        {
            Response deleteResponse = bookingClient.deleteBooking(id);
            deleteResponse
                    .then()
                    .statusCode(201);
        }
        createdBookingIds.clear();
    }
    @Test
    public void getAllBookings() {
        Response response = bookingClient.getAllBookings();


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

        int random = ThreadLocalRandom.current().nextInt(bookingIds.size());
        Integer bookingId = bookingIds.get(random);

        Response bookingResponse = bookingClient.getBookingById(bookingId);
        bookingResponse
                .then()
                .statusCode(200)
                .log().body()
                .body("$", not(empty()))
                .body("firstname", instanceOf(String.class))
                .body("lastname", instanceOf(String.class))
                .body("totalprice", instanceOf(Integer.class))
                .body("depositpaid", instanceOf(Boolean.class))
                .body("firstname", not(isEmptyOrNullString()))
                .body("lastname", not(isEmptyOrNullString()))
                .body("totalprice", greaterThanOrEqualTo(0))
        ;
    }

    @Test(groups = {"smoke"})
    public void verifyAuthentication() {
        AuthClient authClient = new AuthClient();
        Response response = authClient.authenticate(APIConfig.getProperty("api.username"), APIConfig.getProperty("api.password"));
        response
                .then()
                .statusCode(200);
        String token = response.jsonPath().getString("token");
        //System.out.println("Token received: "+!token.isEmpty());

        Assert.assertNotNull(token, "Token should not be null.");
        Assert.assertFalse(token.isBlank(), "Token should not be blank");

    }

    @Test(
            dataProvider = "invalidCredentials",
            groups = {"negative","regression"}
    )
    public void verifyInvalidAuthentication(String username,String password) {

        Response response = authClient.authenticate(username, password);
        response
                .then()
                .statusCode(200)
                .body("reason", equalTo("Bad credentials"))
                .body("token", nullValue());

    }

    @Test
    public void bookingCrudWorkflow() {
        int bookingId = 0;

        try {


            BookingDates bookingDates = new BookingDates(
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
                    .body("bookingid", notNullValue())
                    .body("bookingid",greaterThan(0))
                    .body("booking.firstname",equalTo("David"))
                    .body("booking.lastname",equalTo("Smith"))
                    .body("booking.totalprice",equalTo(250))
                    .body("booking.depositpaid",equalTo(true))
                    .body("booking.bookingdates.checkin",equalTo("2026-12-20"))
                    .body("booking.bookingdates.checkout",equalTo("2026-12-25"))
                    .body("booking.additionalneeds",equalTo("Breakfast"))
            ;

            bookingId = createResponse
                    .jsonPath()
                    .getInt("bookingid");

            // 2. GET
            Response getBooking = bookingClient.getBookingById(bookingId);

            getBooking
                    .then()
                    .statusCode(200)
                    .body("firstname", equalTo("David"))
                    .body("lastname",equalTo("Smith"))
            ;

            // 3. UPDATE

            BookingData updatedBooking = new BookingData(
                    "John",
                    "Smith",
                    350,
                    false,
                    bookingDates,
                    "Lunch"
            );

            Response putResponse = bookingClient.updateBooking(bookingId, updatedBooking);

            putResponse
                    .then()
                    .statusCode(200)
                    .body("firstname", equalTo("John"));

            // 4. Partial Update
            Map<String, Object> updates = new HashMap<>();
            updates.put("firstname", "Michael");

            Response patchResponse = bookingClient.partialUpdateBooking(bookingId, updates);

            patchResponse
                    .then()
                    .statusCode(200)
                    .body("firstname", equalTo("Michael"));

        } finally {
            if (bookingId > 0) {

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

    @Test
    public void verifyUpdateWithoutAuthentication() {
        int bookingId = 0;
        try {


            BookingData bookingData = new BookingData(
                    "John",
                    "smith",
                    110,
                    false,
                    new BookingDates("2026-09-01", "2026-09-03"),
                    "Lunch"

            );

            Response createResponse = bookingClient.createBooking(bookingData);

            createResponse
                    .then()
                    .statusCode(200);
            bookingId = createResponse.jsonPath().getInt("bookingid");

            BookingData updatedBookingData = new BookingData(
                    "Martin",
                    "Scott",
                    10,
                    true,
                    new BookingDates("2026-09-11", "2026-09-13"),
                    "Breakfast"
            );

            Response updateResponse = bookingClient.updateBookingWithoutAuth(bookingId, updatedBookingData);

            updateResponse
                    .then()
                    .statusCode(403);

            Response verifyResponse = bookingClient.getBookingById(bookingId);

            verifyResponse
                    .then()
                    .statusCode(200)
                    .body("firstname", equalTo("John"));

        }
        finally {
            if(bookingId > 0)
            {
                Response deleteResponse = bookingClient.deleteBooking(bookingId);

                deleteResponse
                        .then()
                        .statusCode(201);

                Response verifyDeleteResponse = bookingClient.getBookingById(bookingId);

                verifyDeleteResponse
                        .then()
                        .statusCode(404)
                ;
            }
        }

    }

    @Test
    public void verifyGetBookingWithInvalidId()
    {
        Response getResponse = bookingClient.getBookingById(NON_EXISTENT_BOOKING_ID);

        getResponse
                .then()
                .statusCode(404)
        ;
    }

    @Test
    public void verifyResponseContentType()
    {
        Response response = bookingClient.getAllBookings();

        response
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON);
    }

    @Test
    public void verifyResponseHeader()
    {
        Response response = bookingClient.getAllBookings();

        response
                .then()
                .statusCode(200)
                .header("server",not(isEmptyOrNullString()));
    }
}
