package autosell.pm;

import net.fabricmc.api.ModInitializer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

			case SEND_COMMAND:
				// 6. Jalankan command khusus (/sell all)
				if (client.player != null && client.player.networkHandler != null) {
					client.player.networkHandler.sendCommand("sell all");
				}
				// Berikan jeda cooldown sebelum melakukan looping ulang
				cooldownTicks = 15; // Jeda 15 tick (~0.7 detik) agar server tidak mendeteksi spam berlebih
				currentState = MacroState.COOLDOWN;
				break;

			case COOLDOWN:
				// 7. Looping sampai menekan keybind pemicu baru berhenti
				cooldownTicks--;
				if (cooldownTicks <= 0) {
					currentState = MacroState.INTERACT_BLOCK; // Reset kembali ke langkah awal
				}
				break;
		}
	}
}
public class Pm implements ModInitializer {
	public static final String MOD_ID = "pm";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {

	}
}