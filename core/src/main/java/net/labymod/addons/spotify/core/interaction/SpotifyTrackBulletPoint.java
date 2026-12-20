/*
 * This library is free software; you can redistribute it and/or
 * modify it under the terms of the GNU Lesser General Public
 * License as published by the Free Software Foundation; either
 * version 2.1 of the License, or (at your option) any later version.
 *
 * This library is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
 * Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public
 * License along with this library; if not, write to the Free Software
 * Foundation, Inc., 51 Franklin Street, Fifth Floor, Boston, MA  02110-1301  USA
 */

package net.labymod.addons.spotify.core.interaction;

import java.util.UUID;
import net.labymod.addons.spotify.core.SpotifyAddon;
import net.labymod.addons.spotify.core.SpotifyConfiguration;
import net.labymod.addons.spotify.core.misc.BroadcastController;
import net.labymod.addons.spotify.core.misc.BroadcastController.ReceivedBroadcast;
import net.labymod.api.client.component.Component;
import net.labymod.api.client.entity.player.Player;
import net.labymod.api.client.entity.player.interaction.AbstractBulletPoint;
import net.labymod.api.models.OperatingSystem;

public class SpotifyTrackBulletPoint extends AbstractBulletPoint {

  private static final String URL = "https://open.spotify.com/track/%s?si=labymod_spotify";

  private final BulletPointType type;
  private final SpotifyAddon spotifyAddon;
  private final BroadcastController broadcastController;

  private UUID lastPlayer;
  private ReceivedBroadcast lastBroadcast;

  public SpotifyTrackBulletPoint(
      BulletPointType type,
      SpotifyAddon spotifyAddon,
      BroadcastController broadcastController
  ) {
    super(Component.translatable(type == BulletPointType.OPEN ? "spotify.bulletPoint.open.name"
        : "spotify.bulletPoint.play.name"));

    this.type = type;
    this.spotifyAddon = spotifyAddon;
    this.broadcastController = broadcastController;
  }

  @Override
  public void execute(Player player) {
    ReceivedBroadcast receivedBroadcast = this.broadcastController.get(player.getUniqueId());
    if (receivedBroadcast == null) {
      return;
    }

    String trackId = receivedBroadcast.getTrackId();
    if (trackId == null) {
      return;
    }

    if (this.type == BulletPointType.OPEN) {
      OperatingSystem.getPlatform().openUri(String.format(URL, trackId));
    } else if (this.type == BulletPointType.PLAY) {
      if (this.broadcastController.getTrackedUser() != null) {
        this.broadcastController.trackUser(null, null);
      } else {
        this.broadcastController.trackUser(player.getUniqueId(), trackId);
      }
    }
  }

  @Override
  public boolean isVisible(Player player) {
    SpotifyConfiguration configuration = this.spotifyAddon.configuration();
    if (!configuration.enabled().get() || !configuration.displayTracks().get()) {
      return false;
    }

    if (player.getUniqueId().equals(this.lastPlayer)) {
      return true;
    }

    return this.broadcastController.get(player.getUniqueId()) != null;
  }

  @Override
  public Component getTitle() {
    if (this.type == BulletPointType.PLAY) {
      if (this.broadcastController.getTrackedUser() != null) {
        return Component.translatable("spotify.bulletPoint.play.stop");
      } else {
        return Component.translatable("spotify.bulletPoint.play.name");
      }
    }

    return super.getTitle();
  }

  public enum BulletPointType {
    OPEN,
    PLAY
  }
}
