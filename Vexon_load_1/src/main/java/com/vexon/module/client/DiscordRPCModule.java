package com.vexon.module.client;

import com.jagrosh.discordipc.IPCClient;
import com.jagrosh.discordipc.IPCListener;
import com.jagrosh.discordipc.entities.DiscordBuild;
import com.jagrosh.discordipc.entities.RichPresence;
import com.jagrosh.discordipc.entities.pipe.PipeStatus;
import com.vexon.module.Category;
import com.vexon.module.Module;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import net.minecraft.class_310;

public class DiscordRPCModule extends Module {
   private static final long APP_ID = 1524073483250827345L;
   private IPCClient client;
   private boolean running = false;
   private Thread rpcThread;
   private OffsetDateTime startTimestamp;

   public DiscordRPCModule() {
      super("DiscordRPC", Category.CLIENT);
   }

   public void onEnable() {
      super.onEnable();
      if (!this.running) {
         this.running = true;
         this.startTimestamp = OffsetDateTime.ofInstant(Instant.now(), ZoneId.systemDefault());
         this.client = new IPCClient(1524073483250827345L);
         this.client.setListener(new IPCListener() {
            public void onReady(IPCClient client) {
               System.out.println("Discord IPC Ready");
            }
         });

         try {
            this.client.connect(new DiscordBuild[0]);
            System.out.println("[VexonClient] IPCClient connected to Discord.");
         } catch (Exception e) {
            System.out.println("[VexonClient] IPCClient failed to connect: " + e.getMessage());
            e.printStackTrace();
         }

         this.updatePresence();
         this.rpcThread = new Thread(() -> {
            while(true) {
               if (!Thread.currentThread().isInterrupted() && this.running) {
                  this.updatePresence();

                  try {
                     Thread.sleep(2000L);
                     continue;
                  } catch (InterruptedException var2) {
                  }
               }

               return;
            }
         }, "Discord-RPC-Callback-Handler");
         this.rpcThread.start();
      }
   }

   private void updatePresence() {
      if (this.client != null && this.client.getStatus() == PipeStatus.CONNECTED) {
         class_310 mc = class_310.method_1551();
         String detailsText = "Idle";
         String stateText = "VexonClient";
         if (mc != null) {
            if (mc.method_1558() != null) {
               detailsText = "Playing Multiplayer";
               stateText = mc.method_1558().field_3761;
            } else if (mc.method_1542()) {
               detailsText = "Playing Singleplayer";
               stateText = "In a local world";
            } else {
               detailsText = "In Main Menu";
               stateText = "Idle";
            }
         }

         RichPresence.Builder builder = (new RichPresence.Builder()).setState(stateText).setDetails(detailsText).setStartTimestamp(this.startTimestamp);

         try {
            this.client.sendRichPresence(builder.build());
         } catch (Exception e) {
            System.out.println("[VexonClient] Failed to send Discord RPC: " + e.getMessage());
         }

      }
   }

   public void onDisable() {
      super.onDisable();
      this.running = false;
      if (this.rpcThread != null) {
         this.rpcThread.interrupt();
         this.rpcThread = null;
      }

      if (this.client != null) {
         try {
            this.client.close();
         } catch (Exception var2) {
         }

         this.client = null;
      }

   }
}
