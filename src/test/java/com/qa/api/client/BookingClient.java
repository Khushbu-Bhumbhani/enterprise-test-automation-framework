package com.qa.api.client;

import com.qa.api.config.APIConfig;
import com.qa.api.config.RequestSpecFactory;
import com.qa.api.endpoints.BookingEndpoints;
import com.qa.api.models.BookingData;
import io.restassured.response.Response;

import java.util.Map;

import static io.restassured.RestAssured.given;

public class BookingClient {

    private final AuthClient authClient=new AuthClient();

    //GET: Retrieve all bookings
    public Response getAllBookings(){
        return given()
                .spec(RequestSpecFactory.getRequestSpec())
                .when()
                .get(BookingEndpoints.GET_ALL_BOOKINGS);
    }

    //GET: Retrieve booking bi ID
    public Response getBookingById(int bookingId)
    {
        return given()
                .spec(RequestSpecFactory.getRequestSpec())
                .pathParam("id",bookingId)
                .when()
                .get(BookingEndpoints.GET_BOOKING_BY_ID);

    }

    //CREATE: create a booking
    public Response createBooking(BookingData bookingData)
    {
        return given()
                .spec(RequestSpecFactory.getRequestSpec())
                .body(bookingData)
                .when()
                .post(BookingEndpoints.GET_ALL_BOOKINGS);
    }

    //UPDATE: replace booking data
    public Response updateBooking(int bookingId,BookingData bookingData)
    {
        return given()
                .spec(RequestSpecFactory.getRequestSpec())
                .cookie("token",getAuthToken())
                .pathParam("id",bookingId)
                .body(bookingData)
                .when()
                .put(BookingEndpoints.GET_BOOKING_BY_ID);

    }

    //Partial Update: replace booking fields
    public Response partialUpdateBooking(int bookingId, Map<String, Object> updates)
    {
        return given()
                .spec(RequestSpecFactory.getRequestSpec())
                .cookie("token", getAuthToken())
                .pathParam("id",bookingId)
                .body(updates)
                .when()
                .patch(BookingEndpoints.GET_BOOKING_BY_ID);
    }

    //Delete: delete booking data
    public Response deleteBooking(int bookingId)
    {
        return given()
                .spec(RequestSpecFactory.getRequestSpec())
                .cookie("token",getAuthToken())
                .pathParam("id",bookingId)
                .when()
                .delete(BookingEndpoints.GET_BOOKING_BY_ID);
    }

    // UPDATE WITHOUT AUTHENTICATION
    public Response updateBookingWithoutAuth(int bookingId,BookingData bookingData)
    {
        return given()
                .spec(RequestSpecFactory.getRequestSpec())
                .body(bookingData)
                .pathParam("id",bookingId)
                .when()
                .put(BookingEndpoints.GET_BOOKING_BY_ID);
    }

    private String getAuthToken()
    {
        Response response=authClient.
                authenticate(APIConfig.getProperty("api.username"),APIConfig.getProperty("api.password"));
        response
                .then()
                .statusCode(200);

        String token = response.jsonPath().getString("token");
        if(token == null || token.isBlank())
        {
            throw new RuntimeException("Authentication Failed: token missing");
        }
        return token;
    }
}
