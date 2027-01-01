package com.example.bugtracker;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BugRepository extends JpaRepository<Bug, Long> {

    // 指定したステータスの不具合を、指定した順で取得する
    List<Bug> findByStatus(BugStatus status, Sort sort);

    // 指定したステータスの件数を数える
    long countByStatus(BugStatus status);
}
