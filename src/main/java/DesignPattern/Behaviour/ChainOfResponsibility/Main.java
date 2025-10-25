package DesignPattern.Behaviour.ChainOfResponsibility;

// Authentication – Is the user properly authenticated (e.g., via token or session)?
// Authorization – Is the authenticated user allowed to perform this action?
// Rate Limiting – Has the user exceeded their allowed number of requests?
// Data Validation – Is the request payload well-formed and valid?


// Want to skip authorization for public APIs? Want to make validation optional in dev mode? You’ll have to write more if conditions and bloat the handler.
class Request {
    int userId = 0;
    String role = "Admin";
    int rateLimitCount = 8;
    String accessToken = "12";
}

interface HandleRequest {
    boolean isValidRequest(Request request);
    void setNext(HandleRequest handleRequest);
}

abstract class BaseAuth implements HandleRequest {

    HandleRequest next;

    @Override
    public void setNext(HandleRequest handleRequest) {
        this.next = handleRequest;
    }

    public boolean forward(Request request) {
        if (next == null) {
            System.out.println("Request is valid");
            return true;
        }
        return next.isValidRequest(request);
    }

}


class Authentication extends BaseAuth {

    @Override
    public boolean isValidRequest(Request request) {
        if (request.accessToken.isEmpty()) {
            System.out.println("Empty Token");
            return false;
        }
        return forward(request);
    }
}

class Authorization extends BaseAuth {

    @Override
    public boolean isValidRequest(Request request) {
        if (!request.role.equals("Admin")) {
            System.out.println("Not a Admin");
            return false;
        }
        return forward(request);
    }
}

class RateLimit extends BaseAuth {

    @Override
    public boolean isValidRequest(Request request) {
        if (request.rateLimitCount > 10) {
            System.out.println("User Rate Limited");
            return false;
        }
        return forward(request);
    }
}

class ValidRequest extends BaseAuth {

    @Override
    public boolean isValidRequest(Request request) {
        if (request.userId == 0) {
            System.out.println("Invalid User");
            return false;
        }
        return forward(request);
    }
}


public class Main {

    public static void main(String[] args) {
        HandleRequest authentication = new Authentication();
        HandleRequest authorization = new Authorization();
        HandleRequest rateLimit = new RateLimit();
        HandleRequest validRequest = new ValidRequest();

        authentication.setNext(authorization);
        authorization.setNext(rateLimit);
        rateLimit.setNext(validRequest);

        Request user = new Request();
        System.out.println(authentication.isValidRequest(user));
    }
}
