package com.connectra.userservice.Repository;

import com.connectra.userservice.entity.Connection;
import com.connectra.userservice.entity.ConnectionStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ConnectionRepository extends JpaRepository<Connection, String> {
    boolean existsByRequesterIdAndReceiverId(String requesterId, String receiverId);

    List<Connection> findByRequesterIdAndStatus(String requesterId, ConnectionStatus connectionStatus);


}
