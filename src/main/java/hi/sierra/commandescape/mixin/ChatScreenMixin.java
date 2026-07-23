package hi.sierra.commandescape.mixin;

//? if >=26.1 {
/*import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.input.KeyEvent;
*///?} else {
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.widget.TextFieldWidget;
//? if >=1.21.9 {
/*import net.minecraft.client.input.KeyInput;
*///?}
//?}

//? if <1.19.3 {
import net.minecraft.network.packet.c2s.play.ChatMessageC2SPacket;
import net.minecraft.network.message.MessageSignatureData;
import net.minecraft.network.message.LastSeenMessageList;
import java.time.Instant;
import java.util.Optional;
//?}

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

//? if >=26.1 {
/*@Mixin(value = ChatScreen.class, remap = false)
public class ChatScreenMixin {

    @Shadow
    protected EditBox input;

    @Shadow
    public void onClose() {}

    @Inject(
            method = "keyPressed",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private void onKeyPressed(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
        if (event.key() == 257 && this.input != null) { // Enter key
            String text = this.input.getValue();
            if (text.startsWith("\\")) {
                String message = text.substring(1);

                Minecraft client = Minecraft.getInstance();
                if (client.player != null && client.getConnection() != null) {
                    client.getConnection().sendChat(message);
                }

                this.onClose();
                cir.setReturnValue(true);
            }
        }
    }
}
*///?} else {
@Mixin(ChatScreen.class)
public class ChatScreenMixin {

    @Shadow
    protected TextFieldWidget chatField;

    @Inject(
            method = "keyPressed",
            at = @At("HEAD"),
            cancellable = true
    )
    //? if >=1.21.9 {
    /*private void onKeyPressed(KeyInput event, CallbackInfoReturnable<Boolean> cir) {
        if (event.key() == 257 && this.chatField != null) { // Enter key
    *///?} else {
    private void onKeyPressed(int keyCode, int scanCode, int modifiers, CallbackInfoReturnable<Boolean> cir) {
        if (keyCode == 257 && this.chatField != null) { // Enter key
    //?}
            String text = this.chatField.getText();
            if (text.startsWith("\\")) {
                String message = text.substring(1);

                MinecraftClient client = MinecraftClient.getInstance();
                if (client.player != null && client.getNetworkHandler() != null) {
                    //? if >=1.19.3 {
                    /*client.getNetworkHandler().sendChatMessage(message);
                    *///?} else {
                    ChatMessageC2SPacket packet = new ChatMessageC2SPacket(
                            message,
                            Instant.now(),
                            0L,
                            MessageSignatureData.EMPTY,
                            false,
                            new LastSeenMessageList.Acknowledgment(LastSeenMessageList.EMPTY, Optional.empty())
                    );
                    client.getNetworkHandler().sendPacket(packet);
                    //?}
                }

                client.setScreen(null);
                cir.setReturnValue(true);
            }
        }
    }
}
//?}
