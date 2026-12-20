package com.connectra.userservice.Repository;

import com.connectra.userservice.entity.Connection;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ConnectionRepository extends JpaRepository<Connection, String> {
}
