package com.banking.endpoint;

import com.banking.api.BankService;
import com.banking.api.CustomerService;
import com.banking.auth.Authentication;
import com.banking.pojo.CustomerSummary;
import com.banking.pojo.RestMessage;
import com.banking.util.Utility;

import javax.servlet.http.HttpServletRequest;
import javax.ws.rs.*;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.List;

@Path("/admin")
public class AdminEndpoint {

    @GET
    @Path("/customers")
    @Produces(MediaType.APPLICATION_JSON)
    public Response viewTopNCustomer(@QueryParam("limit") int limit,
                                     @QueryParam("order") String order,
                                     @QueryParam("sortBy") String sortBy,
                                     @QueryParam("offset") int offset,
                                     @Context HttpServletRequest request) {
        try {
            BankService bankService = new BankService();

            List<CustomerSummary> customers = bankService.getCustomers(limit, order, sortBy, offset);

            return Response.ok(customers).build();

        } catch (Exception ex) {
            RestMessage restMessage = Utility.createRestMessage(ex.getMessage());
            return Response.status(500).entity(restMessage).build();
        }
    }

    @DELETE
    @Path("/user/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response deleteUser(@PathParam("id") int delCustomerId, @Context HttpServletRequest request) {
        try {
            int customerId = Authentication.getCustomerId(request);

            if (customerId == delCustomerId) {
                throw new RuntimeException("You are trying to delete your own account");
            }

            CustomerService customerService = new CustomerService();
            customerService.deleteUser(delCustomerId);

            RestMessage restMessage = Utility.createRestMessage("User Deletion successful");
            return Response.ok(restMessage).build();

        } catch (Exception ex) {
            RestMessage restMessage = Utility.createRestMessage(ex.getMessage());
            return Response.status(500).entity(restMessage).build();
        }
    }


}
