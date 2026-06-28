package com.example.demo.repository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Transactional;
import java.util.Optional;
import com.example.demo.entity.SubAccount;
import com.example.demo.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface SubAccountRepository extends JpaRepository<SubAccount, Long> {
     
    List<SubAccount> findByParent(User parent);
    
    @Query("SELECT sa FROM SubAccount sa JOIN FETCH sa.user WHERE sa.parent.id = :parentId")
    List<SubAccount> findByParentIdWithUser(@Param("parentId") Long parentId);
    
    Optional<SubAccount> findByUser(User user);
    
    boolean existsByUser(User user);
    List<SubAccount> findByParentId(Long parentId);

    @Modifying
    @Transactional
    void deleteByIdAndParentId(Long id, Long parentId);
    }