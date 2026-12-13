package com.packwise;

import com.packwise.model.BatteryItem;
import com.packwise.model.CarryOn;
import com.packwise.model.ItemSize;
import com.packwise.model.ItemTag;
import com.packwise.model.LiquidItem;
import com.packwise.model.Luggage;
import com.packwise.model.PackableItem;
import org.junit.jupiter.api.Test;

import java.util.EnumSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Liskov substitution and Prototype checks for the item and bag hierarchies.
 */
class ItemTest {

    private final PackableItem shirt = new PackableItem("Shirt", "Clothing", 0.25, 1.0, EnumSet.noneOf(ItemTag.class));
    private final LiquidItem shampoo = new LiquidItem("Shampoo", "Toiletries", 0.3, 0.3, 150, EnumSet.noneOf(ItemTag.class));
    private final BatteryItem powerBank = new BatteryItem("Power Bank", "Tech", 0.4, 0.5, 20000, EnumSet.noneOf(ItemTag.class));

    @Test
    void everyKindOfItemCanBeResizedThroughTheBaseType() {
        ItemSize size = new ItemSize(1.0, 2.0, 80, 10000);
        for (PackableItem item : List.<PackableItem>of(shirt, shampoo, powerBank)) {
            item.resize(size);   // never throws, whatever the subtype
            assertEquals(1.0, item.getWeightKg());
            assertEquals(2.0, item.getVolumeL());
        }
        assertEquals(80, shampoo.getLiquidMl(), "Liquids apply the ml value.");
        assertEquals(10000, powerBank.getBatteryMah(), "Batteries apply the mAh value.");
        assertEquals(0, shirt.getLiquidMl(), "A plain item contains no liquid.");
        assertEquals(0, shirt.getBatteryMah(), "A plain item has no battery.");
        assertEquals(0, shampoo.getBatteryMah());
        assertEquals(0, powerBank.getLiquidMl());
    }

    @Test
    void optionalMeasurementsKeepTheirValueWhenNotGiven() {
        shampoo.resize(ItemSize.of(0.5, 0.5));
        powerBank.resize(ItemSize.of(0.5, 0.5));
        assertEquals(150, shampoo.getLiquidMl());
        assertEquals(20000, powerBank.getBatteryMah());
    }

    @Test
    void negativeSizesAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> new ItemSize(-1, 1, null, null));
        assertThrows(IllegalArgumentException.class, () -> new ItemSize(1, 1, -5, null));
        assertThrows(IllegalArgumentException.class, () -> new ItemSize(1, 1, null, -5));
    }

    @Test
    void subclassesKeepTheirRegulatoryTag() {
        assertTrue(shampoo.hasTag(ItemTag.LIQUID));
        assertTrue(powerBank.hasTag(ItemTag.LITHIUM_BATTERY));
        assertFalse(shirt.hasTag(ItemTag.LIQUID));
    }

    @Test
    void copyKeepsTheSubtypeAndStateButIsIndependent() {
        LiquidItem copy = shampoo.copy();
        assertNotSame(shampoo, copy);
        assertEquals(shampoo.getId(), copy.getId());
        assertEquals(150, copy.getLiquidMl());

        copy.resize(new ItemSize(9, 9, 10, null));
        assertEquals(150, shampoo.getLiquidMl(), "Changing the copy leaves the original alone.");
        assertInstanceOf(BatteryItem.class, ((PackableItem) powerBank).copy());
    }

    @Test
    void bagCopyHoldsCopiesOfItsItems() {
        Luggage bag = CarryOn.createDefault(1);
        bag.addItem(shirt);

        Luggage copy = bag.copy();

        assertInstanceOf(CarryOn.class, copy);
        assertEquals(bag.getId(), copy.getId());
        assertEquals(1, copy.getItems().size());
        assertNotSame(shirt, copy.getItems().get(0));
        shirt.resize(ItemSize.of(5, 5));
        assertEquals(0.25, copy.getItems().get(0).getWeightKg());
    }
}
