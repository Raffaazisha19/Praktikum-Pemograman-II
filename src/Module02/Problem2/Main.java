package Module02.Problem2;

public class Main {
    public static void main(String[] args) {
        Coffee coffee = new Coffee();
        coffee.setName("Espresso");
        coffee.setSize("Medium");
        coffee.setPrice(25000);

        coffee.printInfo();
        coffee.setCustomer("Alice");
        System.out.println("Pembeli Kopi: " + coffee.getCustomer());
        System.out.println("Pajak Kopi: " + coffee.getTax());
    }
}