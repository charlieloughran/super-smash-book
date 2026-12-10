package com.makersacademy.acebook.repository;

import com.makersacademy.acebook.model.Friendship;
import org.springframework.data.repository.CrudRepository;

import java.util.List;
import java.util.Optional;

public interface FriendshipRepository extends CrudRepository <Friendship, Long>{
    // All accepted friendships where the user is either requester or addressee
    // and orders them by the order they are created
    List<Friendship> findByAcceptedTrueAndUserIdOrAcceptedTrueAndFriendIdOrderByCreatedAtDesc(
            Long userId,
            Long friendId
    );

    // Where friendship requests are set to false and are pending approval
    // and orders them by the order they are created
    List<Friendship> findByAcceptedFalseAndFriendIdOrderByCreatedAtDesc(Long friendId);

    // Outgoing pending requests sent by this user
    List<Friendship> findByAcceptedFalseAndUserIdOrderByCreatedAtDesc(Long userId);


    Optional<Object> findByUserIdAndFriendIdOrUserIdAndFriendId(Long requesterId, Long addresseeId, Long addresseeId1, Long requesterId1);

    boolean existsByAcceptedTrueAndUser_IdAndFriend_IdOrAcceptedTrueAndUser_IdAndFriend_Id(
            Long userId1,
            Long friendId1,
            Long userId2,
            Long friendId2
    );

}
