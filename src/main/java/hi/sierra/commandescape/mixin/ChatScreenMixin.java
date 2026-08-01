package hi.sierra.commandescape.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.widget.TextFieldWidget;
//? if <1.19.3 {
import net.minecraft.network.packet.c2s.play.ChatMessageC2SPacket;
import net.minecraft.network.message.MessageSignatureData;
import net.minecraft.network.message.LastSeenMessageList;
import java.time.Instant;
import java.util.Optional;
//?}
//? if >=1.21.9 {
import net.minecraft.client.input.KeyInput;
//?}
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ChatScreen.class)
public class ChatScreenMixin {

    @Shadow
    protected TextFieldWidget chatField;

    // 1.21.9+ 起 ChatScreen.keyPressed 方法签名由 (int, int, int) 改为 (KeyInput)，
    // 因此按版本分别注入对应签名的方法，公共逻辑下沉到 handleEscapeCommand。
    //? if >=1.21.9 {
    @Inject(
            method = "keyPressed",
            at = @At("HEAD"),
            cancellable = true
    )
    private void onKeyPressed(KeyInput keyInput, CallbackInfoReturnable<Boolean> cir) {
        if (keyInput.key() == 257 && this.chatField != null) { // Enter key
            this.handleEscapeCommand(cir);
        }
    }
    //?}

    //? if <1.21.9 {
    @Inject(
            method = "keyPressed",
            at = @At("HEAD"),
            cancellable = true
    )
    private void onKeyPressed(int keyCode, int scanCode, int modifiers, CallbackInfoReturnable<Boolean> cir) {
        if (keyCode == 257 && this.chatField != null) { // Enter key
            this.handleEscapeCommand(cir);
        }
    }
    //?}

    // 处理以反斜杠开头的聊天输入：去掉前缀反斜杠后作为普通消息发送，并关闭聊天界面。
    // 各版本差异（消息发送 API）通过 Stonecutter 条件注释在方法内处理。
    private void handleEscapeCommand(CallbackInfoReturnable<Boolean> cir) {
        String text = this.chatField.getText();
        if (text.startsWith("\\")) {
            // Remove backslash
            String message = text.substring(1);

            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player != null && client.getNetworkHandler() != null) {
                //? if >=1.19.3 {
                /*client.getNetworkHandler().sendChatMessage(message);
                *///?} else {

                // Create unsigned message packet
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

            // Close chat screen
            client.setScreen(null);

            cir.setReturnValue(true);
        }
    }
}
