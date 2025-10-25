package DesignPattern.Creational.Prototype;


interface UserPrototype {
    User cloneUser();
}

class User implements UserPrototype {

    int id;
    String name;

    public User(int id, String name) {
        this.id = id;
        this.name = name;
    }

    @Override
    public User cloneUser() {
        return new User(id, name);
    }
}

class Main {
    public static void main(String[] args) {
        User user = new User(20, "Agrawal");
        User u1 = user.cloneUser();
    }
}


