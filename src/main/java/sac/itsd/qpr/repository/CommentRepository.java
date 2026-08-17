package sac.itsd.qpr.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import sac.itsd.qpr.entity.Comment;

public interface CommentRepository extends JpaRepository<Comment, Long> {
   
}

