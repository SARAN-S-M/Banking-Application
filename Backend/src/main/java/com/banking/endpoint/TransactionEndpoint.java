package com.banking.endpoint;

import com.banking.api.TransactionService;
import com.banking.auth.Authentication;
import com.banking.pojo.RestMessage;
import com.banking.pojo.Transaction;
import com.banking.util.Utility;

import javax.servlet.http.HttpServletRequest;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.Response;
import java.util.List;

@Path("/transaction")
public class TransactionEndpoint {

    @GET
    @Path("/history")
    public Response getTransactionHistory(@QueryParam("fromDate") Long fromDate,
                                          @QueryParam("toDate") Long toDate,
                                          @Context HttpServletRequest request) {
        try {
            int customerId = Authentication.getCustomerId(request);

            TransactionService transactionService = new TransactionService();
            List<Transaction> transactions = transactionService.viewTransactionHistory(customerId, fromDate, toDate);

            return Response.ok(transactions).build();

        } catch (Exception ex) {
            RestMessage restMessage = Utility.createRestMessage(ex.getMessage());
            return Response.status(500).entity(restMessage).build();
        }
    }

}
