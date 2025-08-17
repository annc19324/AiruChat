package com.airuchat.repository;

import com.airuchat.model.Message;
import com.airuchat.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Set;

public interface MessageRepository extends JpaRepository<Message, Long> {
    @Query("SELECT m FROM Message m WHERE (m.sender = :sender AND m.recipient = :recipient) OR " +
            "(m.sender = :recipient AND m.recipient = :sender) ORDER BY m.timestamp ASC")
    List<Message> findBySenderAndRecipientOrRecipientAndSenderOrderByTimestampAsc(
            @Param("sender") User sender, @Param("recipient") User recipient);

    @Query("SELECT DISTINCT m.recipient FROM Message m WHERE m.sender = :user UNION SELECT DISTINCT m.sender FROM Message m WHERE m.recipient = :user")
    Set<User> findConversationUsers(@Param("user") User user);
}