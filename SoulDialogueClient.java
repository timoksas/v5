package dev.souldialogue;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class SoulDialogueClient implements ClientModInitializer {
    @Override public void onInitializeClient() {
        DialogueData.load();
        KeyBinding open = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.souldialogue.open", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_J, "category.souldialogue"));
        KeyBinding toggle = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.souldialogue.toggle", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_H, "category.souldialogue"));
        KeyBinding nextCharacter = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.souldialogue.next_character", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_K, "category.souldialogue"));
        KeyBinding reload = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.souldialogue.reload", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_O, "category.souldialogue"));
        KeyBinding editor = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.souldialogue.editor", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_I, "category.souldialogue"));
        net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while(open.wasPressed()) if(client.currentScreen==null && DialogueData.PROJECT.enabled)
                client.setScreen(new DialogueScreen());
            while(toggle.wasPressed()) { DialogueData.PROJECT.enabled=!DialogueData.PROJECT.enabled; DialogueData.save(); }
            while(nextCharacter.wasPressed()) { DialogueData.cycleCharacter(); if(client.currentScreen instanceof DialogueScreen) client.setScreen(new DialogueScreen()); }
            while(reload.wasPressed()) { DialogueData.load(); if(client.currentScreen instanceof DialogueScreen) client.setScreen(new DialogueScreen()); }
            while(editor.wasPressed()) if(client.player != null) client.setScreen(new DialogueEditorScreen());
        });
    }
}
