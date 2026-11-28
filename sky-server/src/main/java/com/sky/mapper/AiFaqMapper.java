package com.sky.mapper;

import com.sky.entity.AiFaq;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface AiFaqMapper {

    /** 关键词粗匹配：命中 keywords 或 question */
    @Select("select * from ai_faq where status = 1 and (" +
            " keywords like concat('%', #{kw}, '%') or question like concat('%', #{kw}, '%') ) " +
            " order by hit_count desc, id limit 1")
    AiFaq matchOne(@Param("kw") String kw);

    /** 只匹配 keywords 字段：问答句里出现「怎么办」这类泛词时不会误命中 */
    @Select("select * from ai_faq where status = 1 and keywords like concat('%', #{kw}, '%') " +
            " order by hit_count desc, id limit 1")
    AiFaq matchByKeyword(@Param("kw") String kw);

    @Select("select * from ai_faq where status = 1 order by hit_count desc, id")
    List<AiFaq> listEnabled();

    @Select("<script>select * from ai_faq " +
            "<where><if test='category != null and category != \"\"'> category = #{category} </if></where>" +
            " order by hit_count desc, id</script>")
    List<AiFaq> listByCategory(@Param("category") String category);

    @Update("update ai_faq set hit_count = hit_count + 1 where id = #{id}")
    void incrHit(@Param("id") Long id);

    @Insert("insert into ai_faq(question, answer, category, keywords, hit_count, status, create_time) " +
            "values(#{question}, #{answer}, #{category}, #{keywords}, 0, 1, now())")
    void insert(AiFaq faq);

    @Update("update ai_faq set question = #{question}, answer = #{answer}, category = #{category}, " +
            "keywords = #{keywords}, status = #{status} where id = #{id}")
    void update(AiFaq faq);

    @Delete("delete from ai_faq where id = #{id}")
    void deleteById(@Param("id") Long id);
}
