package org.zuzukov.soapauthorization.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.zuzukov.soapauthorization.entity.Users;

@Repository
public interface UserRepository extends JpaRepository<Users, Long> {

}
