package stream.api;

import common.test.tool.annotation.Difficult;
import common.test.tool.dataset.ClassicOnlineStore;
import common.test.tool.entity.Customer;
import common.test.tool.entity.Item;
import common.test.tool.entity.Shop;

import org.junit.Test;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.hamcrest.Matchers.hasItems;
import static org.hamcrest.Matchers.hasSize;
import static org.junit.Assert.*;

public class Exercise8Test extends ClassicOnlineStore {

    @Difficult
    @Test
    public void itemsNotOnSale() {
        List<Customer> customers = this.mall.getCustomerList();
        List<Shop> shops = this.mall.getShopList();

        // Step 1: collect all items on sale (names only)
        List<String> itemListOnSale = shops.stream()
                .flatMap(shop -> shop.getItemList().stream()) // Stream<Item>
                .map(Item::getName) // Stream<String>
                .distinct()
                .collect(Collectors.toList());

        // Step 2: collect all wanted items that are not on sale
        Set<String> itemSetNotOnSale = customers.stream()
                .flatMap(customer -> customer.getWantToBuy().stream()) // Stream<Item>
                .map(Item::getName) // convert Stream<Item> to Stream<String>
                .filter(itemName -> !itemListOnSale.contains(itemName))
                .collect(Collectors.toSet());

        // Step 3: assertions
        assertThat(itemSetNotOnSale, hasSize(3));
        assertThat(itemSetNotOnSale, hasItems("bag", "pants", "coat"));
    }




    @Difficult
    @Test
    public void havingEnoughMoney() {
        Stream<Customer> customerStream = this.mall.getCustomerList().stream();
        List<Shop> shopList = this.mall.getShopList();

        // ✅ 1. Build a map of item name -> cheapest price
        Map<String, Integer> itemCheapestPrice = shopList.stream()
                .flatMap(shop -> shop.getItemList().stream()) // Stream<Item>
                .collect(Collectors.toMap(
                        Item::getName,
                        Item::getPrice,
                        Math::min // if same item exists in multiple shops
                ));

        // ✅ 2. Filter customers who can afford all the items they want
        List<String> customerNameList = customerStream
                .filter(customer -> {
                    int totalCost = customer.getWantToBuy().stream()
                            .mapToInt(item -> itemCheapestPrice.getOrDefault(item.getName(), 0)) // <-- FIXED
                            .sum();
                    return customer.getBudget() >= totalCost;
                })
                .map(Customer::getName)
                .collect(Collectors.toList());


        assertThat(customerNameList, hasSize(7));
        assertThat(customerNameList, hasItems("Joe", "Patrick", "Chris", "Kathy", "Alice", "Andrew", "Amy"));
    }
}
