package autosell.pm;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Pm implements ModInitializer {

	public static final Logger LOGGER = LoggerFactory.getLogger("autosell");
	private static KeyBinding sellKey;

	@Override
	public void onInitialize() {
		LOGGER.info("Dukun Gunung kidul Ready Mazehh..");

		sellKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
				"key.autosell.sell",
				InputUtil.Type.KEYSYM,
				GLFW.GLFW_KEY_O,
				"category.autosell"
		));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (sellKey.wasPressed()) {
				autoSellAll(client);
			}
		});
	}

	private void autoSellAll(MinecraftClient client) {
		if (client.player == null) return;

		PlayerInventory inv = client.player.getInventory();
		int soldCount = 0;

		// Jual semua item di inventory (kecuali armor)
		for (int i = 0; i < inv.main.size(); i++) {
			ItemStack stack = inv.main.get(i);
			if (!stack.isEmpty()) {
				soldCount += stack.getCount();
				inv.main.set(i, ItemStack.EMPTY);   // Hapus item (jual)
			}
		}

		// Jual item di offhand
		if (!inv.offHand.get(0).isEmpty()) {
			soldCount += inv.offHand.get(0).getCount();
			inv.offHand.set(0, ItemStack.EMPTY);
		}

		if (soldCount > 0) {
			client.player.sendMessage(
					Text.literal("§6[Autosell] §aBerhasil menjual " + soldCount + " item!"),
					false
			);
			LOGGER.info("AutoSell: {} item terjual", soldCount);
		} else {
			client.player.sendMessage(
					Text.literal("§c[Autosell] Inventory kosong!"),
					false
			);
		}
	}
}