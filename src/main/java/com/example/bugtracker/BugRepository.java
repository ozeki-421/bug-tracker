package com.example.bugtracker;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BugRepository extends JpaRepository<Bug, Long> {

    // statusがnullなら全ステータス、keywordが空文字なら全件が対象
    // locateは部分一致。%や_も普通の文字として扱い、lowerで大文字小文字を区別しない
    // descriptionはCLOB型でlowerを使えないため、castで文字列に変換する
    @Query("""
            select b from Bug b
            where (:status is null or b.status = :status)
              and (locate(lower(:keyword), lower(b.title)) > 0
                   or locate(lower(:keyword), lower(cast(b.description as String))) > 0)
            """)
    List<Bug> search(@Param("status") BugStatus status, @Param("keyword") String keyword, Sort sort);

    // 指定したステータスの件数を数える
    long countByStatus(BugStatus status);
}
