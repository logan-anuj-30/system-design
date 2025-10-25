package DesignPattern.Structure.Decorator;

interface Authentication{
    boolean isUserAuthorized(int userId);
}

class JwtAuth implements Authentication{

    @Override
    public boolean isUserAuthorized(int userId) {
        return false;
    }
}

class OAuth implements Authentication {

    @Override
    public boolean isUserAuthorized(int userId) {
        return false;
    }
}

class Decorator implements Authentication{
    Authentication authentication;

    Decorator(Authentication authentication){
        this.authentication = authentication;
    }

    @Override
    public boolean isUserAuthorized(int userId) {
        // add Logging logic
        // add RateLimiting logic
        return authentication.isUserAuthorized(userId);
    }
}



public class Main {
    public static void main(String[] args) {

        Authentication oauth = new OAuth();
        Authentication jwt = new JwtAuth();

        Decorator authDecorator = new Decorator(oauth);
        Decorator jwdDecorator = new Decorator(jwt);

    }
}
