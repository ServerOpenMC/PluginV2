package fr.openmc.core.features.friend;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import java.util.UUID;

@Getter
@RequiredArgsConstructor
public class FriendRequest {

    private final UUID senderUUID;
    private final UUID receiverUUID;

    public boolean containsUUID(UUID playerUUID) {
        return senderUUID.equals(playerUUID) || receiverUUID.equals(playerUUID);
    }
}
