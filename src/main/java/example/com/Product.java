package example.com;

public class Product {

    private String code;
    private String title;
    private int quantity;
    private String unit_of_measure;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public String getUnit_of_measure() {
        return unit_of_measure;
    }

    public void setUnits_of_measure(String unit_of_measure) {
        this.unit_of_measure = unit_of_measure;
    }
}
