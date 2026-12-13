package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProjectRepository extends JpaRepository<Project, Long> {

    @Query("""
            select distinct p from Project p
            left join p.members m
            where p.owner.developerId = :id or m.developer.developerId = :id
            """)
    List<Project> findByDeveloper(@Param("id") Long id);

    @Query("""
            select distinct p from Project p
            left join p.members m
            where p.owner in (select d from Developer d join d.skills s where lower(s.name) = lower(:skill))
               or m.developer in (select d from Developer d join d.skills s where lower(s.name) = lower(:skill))
            """)
    List<Project> findBySkill(@Param("skill") String skill);
}
