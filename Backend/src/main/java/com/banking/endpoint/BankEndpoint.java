package com.banking.endpoint;

import com.banking.api.BankService;
import com.banking.auth.Authentication;
import com.banking.pojo.CustomerSummary;
import com.banking.pojo.RestMessage;
import com.banking.pojo.TransactionRequest;
import com.banking.util.Utility;

import javax.servlet.http.HttpServletRequest;
import javax.ws.rs.*;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

@Path("/account")
public class BankEndpoint {

    @POST
    @Path("/atm_withdrawal")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response atmTransaction(TransactionRequest transactionRequest, @Context HttpServletRequest request) {
        try {
            int customerId = Authentication.getCustomerId(request);

            BankService bankService = new BankService();
            bankService.atmTransaction(
                    customerId,
                    transactionRequest.getAmount(),
                    transactionRequest.getTpin());

            RestMessage restMessage = Utility.createRestMessage("ATM Transaction successful");
            return Response.ok(restMessage).build();
        } catch (Exception ex) {
            RestMessage restMessage = Utility.createRestMessage(ex.getMessage());
            return Response.status(500).entity(restMessage).build();
        }
    }

    @POST
    @Path("/cash_deposit")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response cashDeposit(TransactionRequest transactionRequest, @Context HttpServletRequest request) {
        try {
            int customerId = Authentication.getCustomerId(request);

            BankService bankService = new BankService();
            bankService.cashDeposit(
                    customerId,
                    transactionRequest.getAmount(),
                    transactionRequest.getTpin()
            );

            RestMessage restMessage = Utility.createRestMessage("Cash Deposit successful");
            return Response.ok(restMessage).build();

        } catch (Exception ex) {
            RestMessage restMessage = Utility.createRestMessage(ex.getMessage());
            return Response.status(500).entity(restMessage).build();
        }
    }

    @POST
    @Path("/account_transfer")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response accountTransfer(TransactionRequest transactionRequest, @Context HttpServletRequest request) {
        try {
            int customerId = Authentication.getCustomerId(request);

            BankService bankService = new BankService();
            bankService.accountTransfer(
                    customerId,
                    transactionRequest.getAmount(),
                    transactionRequest.getToCustomerId(),
                    transactionRequest.getTpin()
            );

            RestMessage restMessage = Utility.createRestMessage("Account transafer successful");
            return Response.ok(restMessage).build();

        } catch (Exception ex) {
            RestMessage restMessage = Utility.createRestMessage(ex.getMessage());
            return Response.status(500).entity(restMessage).build();
        }
    }

    @GET
    @Path("/balance")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response checkBalance(@Context HttpServletRequest request) {
        try {
            int customerId = Authentication.getCustomerId(request);

            BankService bankService = new BankService();
            CustomerSummary customerSummary = bankService.getCustomerSummary(customerId);

            return Response.ok(customerSummary).build();
        } catch (Exception ex) {
            RestMessage restMessage = Utility.createRestMessage(ex.getMessage());
            return Response.status(500).entity(restMessage).build();
        }
    }
}
