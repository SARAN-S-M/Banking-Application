package com.banking.endpoint;

import com.banking.api.PasswordService;
import com.banking.auth.Authentication;
import com.banking.pojo.PasswordHistory;
import com.banking.pojo.RestMessage;
import com.banking.util.Utility;

import javax.servlet.http.HttpServletRequest;
import javax.ws.rs.PUT;
import javax.ws.rs.Path;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.Response;

@Path("/password")
public class PasswordEndpoint {

    @PUT
    @Path("/update")
    public Response updatePassword(PasswordHistory passwordHistory, @Context HttpServletRequest request) {
        try {
            int customerId = Authentication.getCustomerId(request);

            PasswordService passwordService = new PasswordService();
            passwordService.updateNewPassword(customerId, passwordHistory.getPassword());

            RestMessage restMessage = Utility.createRestMessage("Password update successful");
            return Response.ok(restMessage).build();
        } catch (Exception ex) {
            RestMessage restMessage = Utility.createRestMessage(ex.getMessage());
            return Response.status(500).entity(restMessage).build();
        }
    }
}
