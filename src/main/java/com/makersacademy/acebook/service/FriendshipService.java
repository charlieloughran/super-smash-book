package com.makersacademy.acebook.service;


import com.makersacademy.acebook.model.Friendship;
import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.repository.FriendshipRepository;
import com.makersacademy.acebook.repository.UserRepository;
import com.makersacademy.acebook.service.NotificationService;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class FriendshipService {
    private final FriendshipRepository friendshipRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public FriendshipService(FriendshipRepository friendshipRepository, UserRepository userRepository, NotificationService notificationService) {
        this.friendshipRepository = friendshipRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;

    }

    // transactional wraps the database transaction, if it fails for whatever reason it rolls back
    @Transactional
    public void sendFriendRequest(Long requesterId, Long addresseeId) {
        // check if the person sending the request is the same as the person recieving the request
        if (requesterId.equals(addresseeId)) {
            throw new IllegalArgumentException("Users cannot send a friend request to themselves");
        }
        // check if a friendship already exists between these two members
        if (friendshipRepository
                .findByUserIdAndFriendIdOrUserIdAndFriendId(requesterId, addresseeId, addresseeId, requesterId)
                .isPresent()) {
            throw new IllegalStateException("A friendship or request already exists between these users");
        }

        User requester = userRepository.getReferenceById(requesterId);
        User addressee = userRepository.getReferenceById(addresseeId);

        Friendship friendship = new Friendship();
        friendship.setUser(requester);
        friendship.setFriend(addressee);

        // this is binary at the moment and is set to false - this might change to either integer or string
        friendship.setAccepted(false);
        // save the friendship into the database
        friendshipRepository.save(friendship);
        notificationService.createRequestNotification(addressee,requester,friendship);

    }

    @Transactional
    public void acceptFriendRequest(Long friendshipId, Long currentUserId) {
        Friendship friendship = friendshipRepository.findById(friendshipId)
                .orElseThrow(() -> new IllegalArgumentException("Friend request not found"));

        if (!friendship.getFriend().getId().equals(currentUserId)) {
            throw new SecurityException("Only the recipient can accept this friend request");
        }

        User currentUser = userRepository.getReferenceById(currentUserId);
        friendship.setAccepted(true);
        notificationService.createAcceptedNotification(currentUser,friendship.getUser(),friendship);
    }

    @Transactional
    public List<User> getFriends(Long userId) {
        // create a new mutable list called friends
        List<Friendship> friendships = friendshipRepository
                // call all friendships where the user is the requester or the receiver and the bool is true
                .findByAcceptedTrueAndUserIdOrAcceptedTrueAndFriendIdOrderByCreatedAtDesc(userId, userId);
        List<User> friends = new ArrayList<>();
        for (Friendship friendship : friendships) {
            friends.add(getOtherUser(friendship, userId));
        }
        return friends;
    }

    // method that takes a friendship record and returns the other user in the friendship (returns the friends User)
    // takes in the friendship row and the id of the user
    private User getOtherUser(Friendship friendship, Long userId) {
        // check if the user id matches the user id of the requester, false means user is receiver
        boolean currentUserSentRequest = friendship.getUser().getId().equals(userId);
        // checks the bool to see which way round to return the Friendship record from the database.
        return currentUserSentRequest ? friendship.getFriend() : friendship.getUser();
    }

    @Transactional
    public List<Friendship> getIncomingPendingRequests(Long userId) {
        // create a new copy list of friendships called pendingRequests
        List<Friendship> pendingRequests = friendshipRepository.findByAcceptedFalseAndFriendIdOrderByCreatedAtDesc(userId);
        // return the copy of incoming pending requests
        return new ArrayList<>(pendingRequests);
    }

    @Transactional
    public List<Friendship> getOutgoingPendingRequests(Long userId) {
        List<Friendship> sentRequests = friendshipRepository.findByAcceptedFalseAndUserIdOrderByCreatedAtDesc(userId);
        //retrun the copy of sent requests
        return new ArrayList<>(sentRequests);

    }

    @Transactional
    public void cancelFriendRequest(Long friendshipId, Long currentUserId) {
        Friendship friendship = friendshipRepository.findById(friendshipId)
                .orElseThrow(() -> new IllegalArgumentException("Friend request not found"));

        boolean isRequester = friendship.getUser().getId().equals(currentUserId);
        if (!isRequester) {
            throw new SecurityException("Only the sender can cancel this friend request");
        }

        if (friendship.isAccepted()) {
            throw new IllegalStateException("Cannot cancel an already accepted friend request");
        }

        friendshipRepository.delete(friendship);
    }

    @Transactional
    public void declineFriendRequest(Long friendshipId, Long currentUserId) {
        Friendship friendship = friendshipRepository.findById(friendshipId)
                .orElseThrow(() -> new IllegalArgumentException("Friend request not found"));

        boolean isRecipient = friendship.getFriend().getId().equals(currentUserId);
        if (!isRecipient) {
            throw new SecurityException("Only the recipient can decline this friend request");
        }

        if (friendship.isAccepted()) {
            throw new IllegalStateException("Cannot decline an already accepted friend request");
        }

        friendshipRepository.delete(friendship);
    }

    @Transactional
    public void removeFriend(Long friendshipId, Long currentUserId){
        Friendship friendship = friendshipRepository.findById(friendshipId).orElseThrow(() -> new IllegalArgumentException("Friendship not found"));

        // only friends can remove eachother, below is a failsafe for if someone goes to the url manually
        boolean isPartOfFriendship = friendship.getUser().getId().equals(currentUserId) || friendship.getFriend().getId().equals(currentUserId);
        if (!isPartOfFriendship){
            throw new SecurityException("You can only remove your own friends");
        }

        //cancel/deny route for pending requests
        if (!friendship.isAccepted()){
            throw new IllegalStateException("Only accepted friendships can be removed");
        }

        friendshipRepository.delete(friendship);
    }

    @Transactional
    public Map<Long, Long> getFriendshipIdsByFriend(Long userId){
        Map<Long, Long> friendshipIds = new HashMap<>();
        List<Friendship> friendships = friendshipRepository.findByAcceptedTrueAndUserIdOrAcceptedTrueAndFriendIdOrderByCreatedAtDesc(userId, userId);
        for (Friendship friendship : friendships){
            friendshipIds.put(getOtherUser(friendship, userId).getId(), friendship.getId());
        }
        return friendshipIds;
    }
}
