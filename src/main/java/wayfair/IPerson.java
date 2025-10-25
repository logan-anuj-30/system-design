package wayfair;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public interface IPerson {
    String getFirstName();

    String getLastName();
}

class Person implements IPerson {
    String firstName;
    String lastName;

    public Person(String firstName, String lastName) {
        this.firstName = firstName;
        this.lastName = lastName;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }
}

interface IEventInfo {
    public String getEventName();

    public LocalDate getEventDate();

    public int getCapacity();

    public boolean isCanceled();

    public List<IPerson> getAttendees();

    public List<IPerson> getRegistrations();

    public boolean attend(IPerson person);

    public boolean register(IPerson person);
}

class EventInfo implements IEventInfo {
    String eventName;
    LocalDate eventDate;
    int capacity;
    boolean canceled;
    List<IPerson> attendees;
    List<IPerson> registrations;

    public EventInfo(String eventName, LocalDate eventDate, int capacity, boolean canceled) {
        this.eventName = eventName;
        this.eventDate = eventDate;
        this.capacity = capacity;
        this.canceled = canceled;
        attendees = new ArrayList<>();
        registrations = new ArrayList<>();
    }

    public String getEventName() {
        return eventName;
    }

    public LocalDate getEventDate() {
        return eventDate;
    }

    public int getCapacity() {
        return capacity;
    }

    public boolean isCanceled() {
        return canceled;
    }

    public List<IPerson> getAttendees() {
        return attendees;
    }

    public List<IPerson> getRegistrations() {
        return registrations;
    }

    public boolean register(IPerson person) {
        if (this.canceled) {
            return false;
        }
        if (registrations.size() == capacity) {
            return false;
        }
        if (isPersonRegistered(person)) {
            return false;
        }
        this.registrations.add(person);
        return true;
    }

    private boolean isPersonRegistered(IPerson person) {
        return !this.registrations.stream().filter(p -> p.getFirstName().equals(person.getFirstName()) && p.getLastName().equals(person.getLastName())).findAny().isPresent();
    }

    private boolean isPersonAttendee(IPerson person) {
        return !this.attendees.stream().filter(p -> p.getFirstName().equals(person.getFirstName()) && p.getLastName().equals(person.getLastName())).findAny().isPresent();
    }

    public boolean attend(IPerson person) {
        if (this.canceled) {
            return false;
        }
        if (isPersonRegistered(person) && !isPersonAttendee(person)) {
            attendees.add(person);
            return true;
        }
        return false;
    }
}

class EventManager {
    List<IEventInfo> eventInfoList;

    public EventManager(List<IEventInfo> eventInfoList) {
        this.eventInfoList = eventInfoList;
    }

    private Optional<IEventInfo> isEventExist(String eventName) {
        return this.eventInfoList.stream().filter(p -> p.getEventName().equals(eventName)).findAny();
    }

    boolean addEvent(IEventInfo eventInfo) {
        Optional<IEventInfo> eventInfoOptional = isEventExist(eventInfo.getEventName());
        if (eventInfoOptional.isPresent()) {
            return false;
        }
        eventInfoList.add(eventInfo);
        return true;
    }

    boolean register(String eventName, IPerson person) {
        Optional<IEventInfo> eventInfoOptional = isEventExist(eventName);
        if (eventInfoOptional.isEmpty()) {
            return false;
        }
        return eventInfoOptional.get().register(person);
    }

    boolean attend(String eventName, IPerson person) {
        Optional<IEventInfo> eventInfoOptional = isEventExist(eventName);
        if (eventInfoOptional.isEmpty()) {
            return false;
        }
        return eventInfoOptional.get().attend(person);
    }

    public List<String> getEventCountByYears() {

        return eventInfoList.stream()
                .collect(Collectors.groupingBy(e -> e.getEventDate().getYear(), TreeMap::new, Collectors.counting()))
                .entrySet().stream()
                .map(e -> e.getKey() + " " + e.getValue())
                .collect(Collectors.toList());


//        Map<Integer, Integer> map = new TreeMap<>();
//        this.eventInfoList.stream().forEach(eventInfo -> {
//            map.put(eventInfo.getEventDate().getYear(), map.getOrDefault(eventInfo.getEventDate().getYear(),0)+1);
//        });
//        return map.keySet().stream().map(key -> key + " " + map.get(key)).collect(Collectors.toList());
    }

    public List<String> getEventRegistrationCountByYears() {

    }

    public List<String> getEventAttendeeCountByYears() {

    }


}