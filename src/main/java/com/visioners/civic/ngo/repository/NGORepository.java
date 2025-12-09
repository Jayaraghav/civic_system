package com.visioners.civic.ngo.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.visioners.civic.ngo.entity.NGO;
import com.visioners.civic.user.entity.Users;

@Repository
public interface NGORepository extends JpaRepository<NGO, Long> {
    Optional<NGO> findByUser(Users user);
    Optional<NGO> findByEmail(String email);
    Optional<NGO> findByPhone(String phone);
}
