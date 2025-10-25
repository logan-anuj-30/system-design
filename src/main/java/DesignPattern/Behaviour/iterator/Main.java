package DesignPattern.Behaviour.iterator;


import java.util.List;

interface Iterator<T> {
    boolean hasNext();
    T next();
}

class UserData {
    List<String> data = List.of("Anuj", "Ravi", "Deepak", "Shailesh");

    public Iterator<String> getIterator() {
        return new UserIterator<String>();
    }

    class UserIterator<S> implements Iterator<String> {
        int index = 0;

        @Override
        public boolean hasNext() {
            return index < data.size();
        }

        @Override
        public String next() {
            if (hasNext()) {
                return data.get(index++);
            }
            return null;
        }
    }
}


public class Main {
    // You need to traverse a collection (like a list, tree, or graph) in a consistent and flexible way.
    // You want to support multiple ways to iterate (e.g., forward, backward, filtering, or skipping elements).
    // You want to decouple traversal logic from collection structure, so the client doesn't depend on the internal representation.
}
