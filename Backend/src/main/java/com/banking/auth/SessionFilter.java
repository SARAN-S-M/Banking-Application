package com.banking.auth;

import com.banking.enums.UserRole;
import com.banking.pojo.RestMessage;
import com.banking.util.Utility;

import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.container.ContainerRequestFilter;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.Provider;
import javax.servlet.http.HttpServletRequest;

@Provider
public class SessionFilter implements ContainerRequestFilter {

    @Context
    private HttpServletRequest request;

    @Override
    public void filter(ContainerRequestContext requestContext) {
        String path = requestContext.getUriInfo().getPath();

        try {
            if (customerPath(path)) {
                Authentication.validateUserSession(request, UserRole.CUSTOMER.getRoleId());

            } else if (path.startsWith("admin")) {
                Authentication.validateUserSession(request, UserRole.ADMIN.getRoleId());
            }

        } catch (RuntimeException e) {
            RestMessage restMessage = Utility.createRestMessage(e.getMessage());
            requestContext.abortWith(Response.status(Response.Status.UNAUTHORIZED).entity(restMessage).build());
        }
    }

    public boolean customerPath(String path) {
        return (path.startsWith("account") ||
                path.startsWith("kyc") ||
                path.startsWith("transaction") ||
                path.startsWith("user/status"));
    }
}
