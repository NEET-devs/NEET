package net.redtoast.neet.registry;

import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.inventory.MenuType;
import net.redtoast.neet.game.screens.ComputerMenu;

public class MenuRegistry {
    public static MenuType<ComputerMenu> COMPUTER_MENU_TYPE = new MenuType<ComputerMenu>(ComputerMenu::new, FeatureFlagSet.of()); //Registry.register(BuiltInRegistries.MENU, neetNamespace("computer"), );
}
