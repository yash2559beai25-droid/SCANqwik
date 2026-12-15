package utility;

import model.CartItem;
import model.Order;
import model.User;

import java.text.SimpleDateFormat;
import java.util.List;

/**
 * Builds a formatted receipt.
 * Uses a 2D String array for line items, then StringBuilder (strings are immutable;
 * appending in a loop with + would create many temporary String objects).
 */
public class BillGenerator {

    public String generate(Order order, User customer, double subtotal, double discount, double total) {
        List<CartItem> items = order.getItems();
        // rows: [name, qty, unit price, line total]
        String[][] table = new String[items.size()][4];
        for (int i = 0; i < items.size(); i++) {
            CartItem item = items.get(i);
            table[i][0] = item.getProduct().getName();
            table[i][1] = String.valueOf(item.getQuantity());
            table[i][2] = String.format("%.2f", item.getProduct().getPrice());
            table[i][3] = String.format("%.2f", item.getLineTotal());
        }

        StringBuilder bill = new StringBuilder();
        bill.append("\n");
        bill.append("========================================\n");
        bill.append("              SCANqwik BILL\n");
        bill.append("========================================\n");
        bill.append("Order ID : ").append(order.getOrderId()).append("\n");
        bill.append("Customer : ").append(customer.getFullName()).append("\n");
        if (order.getOrderDate() != null) {
            String when = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss").format(order.getOrderDate());
            bill.append("Date     : ").append(when).append("\n");
        }
        bill.append("----------------------------------------\n");
        bill.append(String.format("%-18s %4s %8s %8s%n", "ITEM", "QTY", "PRICE", "AMOUNT"));
        bill.append("----------------------------------------\n");
        for (int i = 0; i < table.length; i++) {
            bill.append(String.format("%-18s %4s %8s %8s%n",
                    trim(table[i][0], 18), table[i][1], table[i][2], table[i][3]));
        }
        bill.append("----------------------------------------\n");
        bill.append(String.format("Subtotal          : %18.2f%n", subtotal));
        bill.append(String.format("Loyalty discount  : %18.2f%n", discount));
        bill.append(String.format("TOTAL             : %18.2f%n", total));
        bill.append("========================================\n");
        bill.append("     Thank you for shopping with us\n");
        bill.append("========================================\n");
        return bill.toString();
    }

    private String trim(String text, int max) {
        if (text == null) {
            return "";
        }
        if (text.length() <= max) {
            return text;
        }
        return text.substring(0, max - 1) + ".";
    }
}
