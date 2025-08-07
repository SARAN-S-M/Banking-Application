package com.banking.endpoint;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import javax.ws.rs.*;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

import com.banking.api.BankService;
import com.banking.api.CustomerService;
import com.banking.auth.Authentication;
import com.banking.enums.AccountStatus;
import com.banking.pojo.Customer;
import com.banking.pojo.CustomerSummary;
import com.banking.pojo.RestMessage;
import com.banking.util.Utility;

@Path("/user")
public class CustomerEndpoint {

    @POST
    @Path("/create")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response addCustomer(Customer customer, @Context HttpServletRequest request) {
        try {
            CustomerService customerService = new CustomerService();
            CustomerSummary customerSummary = customerService.addCustomer(customer);

            return Response.ok(customerSummary).build();
        } catch (Exception ex) {
            RestMessage restMessage = Utility.createRestMessage(ex.getMessage());
            return Response.status(500).entity(restMessage).build();
        }
    }

    @POST
    @Path("/login")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response login(Customer customer, @Context HttpServletRequest request) {
        try {
            CustomerService customerService = new CustomerService();
            customerService.authenticateUser(customer);

            int role = customerService.getUserRole(customer.getCustomerId());

            CustomerSummary customerSummary = new CustomerSummary();
            customerSummary.setCustomerId(customer.getCustomerId());
            customerSummary.setRole(role);

            HttpSession session = request.getSession(true);
            session.setAttribute("user", customerSummary);

            return Response.ok(customerSummary).build();
        } catch (Exception ex) {
            RestMessage restMessage = Utility.createRestMessage(ex.getMessage());
            return Response.status(500).entity(restMessage).build();
        }
    }

    @GET
    @Path("/status")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getAccountStatus(@Context HttpServletRequest request) {
        try {
            int customerId = Authentication.getCustomerId(request);

            CustomerService customerService = new CustomerService();
            System.out.println(customerId);
            int accountStatus = customerService.getAccountStatus(customerId);

            CustomerSummary customerSummary = new CustomerSummary();
            customerSummary.setStatus(AccountStatus.getAccountStatus(accountStatus));

            return Response.ok(customerSummary).build();
        } catch (Exception ex) {
            RestMessage restMessage = Utility.createRestMessage(ex.getMessage());
            return Response.status(500).entity(restMessage).build();
        }
    }
}