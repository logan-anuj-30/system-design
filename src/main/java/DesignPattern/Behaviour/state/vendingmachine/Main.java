package DesignPattern.Behaviour.state.vendingmachine;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;


abstract class VendingMachineException extends RuntimeException {
    VendingMachineException(String exception) {
        super(exception);
    }
}

class InvalidActionException extends VendingMachineException {
    InvalidActionException(String msg) {
        super(msg);
    }
}

enum ProductType {
    DRINK,
    CHOCOLATE,
    NOODLES
}

enum Money {

    ONE(1),
    TWO(2),
    FIVE(5),
    TEN(10),
    TWENTY(20);

    int money;

    Money(int money) {
        this.money = money;
    }
}

class Item {
    int id;
    String name;
    ProductType productType;
    int price;

    public Item(int id, String name, ProductType productType, int price) {
        this.id = id;
        this.name = name;
        this.productType = productType;
        this.price = price;
    }
}

class Inventory {
    List<Item> itemsList;

    public Inventory(List<Item> itemsList) {
        this.itemsList = itemsList;
    }

    boolean addItem(Item item) {
        this.itemsList.add(item);
        return true;
    }

    Optional<Item> getItem(int itemId) {
        return itemsList.stream().filter(item -> item.id == itemId).findAny();
    }


}

class VendingMachine {
    List<Inventory> inventory;
    List<Money> moneyList;

    public VendingMachine(List<Inventory> inventory) {
        this.inventory = inventory;
        moneyList = new ArrayList<>();
    }

    public List<Inventory> getInventory() {
        return inventory;
    }

    public void setInventory(List<Inventory> inventory) {
        this.inventory = inventory;
    }

    public List<Money> getMoneyList() {
        return moneyList;
    }

    public void setMoneyList(List<Money> moneyList) {
        this.moneyList = moneyList;
    }
}


class VendingMachineContext {
    VendingMachine vendingMachine;
    VendingMachineAction state;


    VendingMachineContext(VendingMachineAction state, VendingMachine vendingMachine) {
        this.state = state;
        this.vendingMachine = vendingMachine;
    }

    public VendingMachine getVendingMachine() {
        return vendingMachine;
    }

    public void setVendingMachine(VendingMachine vendingMachine) {
        this.vendingMachine = vendingMachine;
    }

    public VendingMachineAction getState() {
        return state;
    }

    public void setState(VendingMachineAction state) {
        this.state = state;
    }
}

interface VendingMachineState {
    void processState(VendingMachineContext vmc);
}

interface VendingMachineAction {
    void insertCoinButton(VendingMachineContext vmc);

    void chooseProductButton(VendingMachineContext vmc, List<Money> moneyList);

    Optional<Item> submitProductButton(VendingMachineContext vmc, int productId);

    void clickCancelButton(VendingMachineContext vmc);
}

class IdealState implements VendingMachineAction {

    @Override
    public void insertCoinButton(VendingMachineContext vmc) {
        vmc.setState(new AcceptingMoneyState());
    }

    @Override
    public void chooseProductButton(VendingMachineContext vmc, List<Money> moneyList) {
        throw new InvalidActionException("Cannot click submit in ideal state");
    }

    @Override
    public Optional<Item> submitProductButton(VendingMachineContext vmc, int productId) {
        throw new InvalidActionException("Cannot submit product in ideal state");
    }

    @Override
    public void clickCancelButton(VendingMachineContext vmc) {
        System.out.println("Already in ideal state. No change");
    }
}

class AcceptingMoneyState implements VendingMachineAction {

    @Override
    public void insertCoinButton(VendingMachineContext vmc) {
        System.out.println("Already in accepting money state");
    }

    @Override
    public void chooseProductButton(VendingMachineContext vmc, List<Money> moneyList) {
        vmc.getVendingMachine().setMoneyList(moneyList);
        vmc.setState(new ChooseProductState());
    }

    @Override
    public Optional<Item> submitProductButton(VendingMachineContext vmc, int productId) {
        throw new InvalidActionException("Cannot submit product before inserting money");
    }

    @Override
    public void clickCancelButton(VendingMachineContext vmc) {
        vmc.setState(new IdealState());
    }
}

class ChooseProductState implements VendingMachineAction {

    @Override
    public void insertCoinButton(VendingMachineContext vmc) {
        throw new InvalidActionException("Cannot insert cash in choose product state");
    }

    @Override
    public void chooseProductButton(VendingMachineContext vmc, List<Money> moneyList) {
        throw new InvalidActionException("Cannot submit money in choose product state");
    }


    @Override
    public Optional<Item> submitProductButton(VendingMachineContext vmc, int productId) {
        vmc.setState(new IdealState());
        return Optional.empty();
    }

    @Override
    public void clickCancelButton(VendingMachineContext vmc) {
        vmc.setState(new IdealState());
    }
}



public class Main {

    public static void main(String[] args) {
        Item coke = new Item(1, "PEPSI", ProductType.DRINK, 20);
        Item coke2 = new Item(2, "PEPSI", ProductType.DRINK, 20);
        Item coke3 = new Item(3, "PEPSI", ProductType.DRINK, 20);
        Item coke4 = new Item(4, "PEPSI", ProductType.DRINK, 20);
        Item coke5 = new Item(5, "PEPSI", ProductType.DRINK, 20);
        Item coke6 = new Item(6, "PEPSI", ProductType.DRINK, 20);
        Item coke7 = new Item(7, "PEPSI", ProductType.DRINK, 20);

        List<Item> itemList = new ArrayList<>();
        itemList.add(coke);
        itemList.add(coke2);
        itemList.add(coke3);
        itemList.add(coke4);
        itemList.add(coke5);
        itemList.add(coke6);
        itemList.add(coke7);

        Inventory inventory = new Inventory(itemList);
        VendingMachine vendingMachine = new VendingMachine(List.of(inventory));
        VendingMachineContext vendingMachineContext = new VendingMachineContext(new IdealState(), vendingMachine);

    }
}
