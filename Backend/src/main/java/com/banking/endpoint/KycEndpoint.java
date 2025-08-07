package com.banking.endpoint;

import com.banking.api.KycService;
import com.banking.auth.Authentication;
import com.banking.pojo.Kyc;
import com.banking.pojo.RestMessage;
import com.banking.util.Utility;

import javax.servlet.http.HttpServletRequest;
import javax.ws.rs.*;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

@Path("/kyc")
public class KycEndpoint {

    @POST
    @Path("/verify")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response addKycDetails(Kyc kyc, @Context HttpServletRequest request) {
        try {
            int customerId = Authentication.getCustomerId(request);

            KycService kycService = new KycService();
            boolean isAlreadyVerified = kycService.checkKycStatus(customerId);

            if (isAlreadyVerified) {
                RestMessage restMessage = Utility.createRestMessage("Kyc already verified");
                return Response.ok(restMessage).build();
            }

            kycService.addKycDetails(customerId, kyc);

            RestMessage restMessage = Utility.createRestMessage("Kyc Verification successful");
            return Response.ok(restMessage).build();

        } catch (Exception ex) {
            RestMessage restMessage = Utility.createRestMessage(ex.getMessage());
            return Response.status(500).entity(restMessage).build();
        }
    }

    @GET
    @Path("/status")
    @Produces(MediaType.APPLICATION_JSON)
    public Response checkKycStatus(@Context HttpServletRequest request) {
        try {
            int customerId = Authentication.getCustomerId(request);

            KycService kycService = new KycService();
            boolean isVerified =  kycService.checkKycStatus(customerId);

            if (!isVerified) {
                RestMessage restMessage = Utility.createRestMessage("Kyc Verification Pending");
                return Response.ok(restMessage).build();
            }

            RestMessage restMessage = Utility.createRestMessage("Kyc Already Verified");
            return Response.ok(restMessage).build();

        } catch (Exception ex) {
            RestMessage restMessage = Utility.createRestMessage(ex.getMessage());
            return Response.status(500).entity(restMessage).build();
        }
    }


}
