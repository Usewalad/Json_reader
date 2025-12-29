package example.com;

import java.util.List;


public class OrderList {

    private List<Customer> customer;
    private List<Product> products;

    public List<Customer> getCustomer() {
        return customer;
    }

    public void setCustomer(List<Customer> customer) {
        this.customer = customer;
    }

    public List<Product> getProducts() {
        return products;
    }

    public void setProducts(List<Product> products) {
        this.products = products;
    }

    public boolean isValid() {
        if (customer == null || customer.isEmpty()) return false;
        Customer c = customer.get(0);
        if (isEmpty(c.getName()) || isEmpty(c.getLast_name())) return false;

        if (products == null || products.size() < 1 || products.size() > 9) return false;

        double totalWeightInKg = 0;

        for (Product p : products) {
            if (p.getQuantity() <= 0) return false;
            String unit = p.getUnit_of_measure().toLowerCase();
            double weight = p.getQuantity();

            switch (unit) {
                case "gram": totalWeightInKg += weight / 1000.0; break;
                case "kilogram": totalWeightInKg += weight; break;
                case "tona": totalWeightInKg += weight * 1000.0; break;
                default: return false; // Invalid unit
            }
        }
        return totalWeightInKg <= 2000.0;
    }

    private boolean isEmpty(String s) {
        return s == null || s.trim().isEmpty();
    }
}
