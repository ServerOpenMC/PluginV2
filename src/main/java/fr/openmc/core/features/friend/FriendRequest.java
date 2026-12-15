package fr.openmc.core.features.friend;

import java.util.UUID;

/**
 * Représente une demande d'amitié entre deux joueurs.
 *
 * @param senderUUID UUID de l'expéditeur
 * @param receiverUUID UUID du destinataire
 */
public record FriendRequest(UUID senderUUID, UUID receiverUUID) { }
