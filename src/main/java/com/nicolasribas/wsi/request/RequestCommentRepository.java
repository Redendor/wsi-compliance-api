package com.nicolasribas.wsi.request;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RequestCommentRepository extends JpaRepository<RequestComment, Long> {

    List<RequestComment> findByRequestIdOrderByCreatedAtAsc(Long requestId);
}
