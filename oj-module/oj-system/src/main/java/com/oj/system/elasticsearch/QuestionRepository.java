package com.oj.system.elasticsearch;


import com.oj.system.domain.question.es.QuestionES;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

/**
 * 类似  Mapper
 */
@Repository
public interface QuestionRepository extends ElasticsearchRepository<QuestionES, Long> {



}